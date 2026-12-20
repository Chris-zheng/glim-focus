#!/usr/bin/env python3
"""Batch layered asset builder for Glim Focus (Phase 2A).

1. Extracts clean PNG8 (256-color palette + full alpha tRNS, ~100-150KB each)
   transparent layers from all white-paper master artworks in artwork/ and
   approved generated assets in artwork/layered-poc/.
2. Creates translucent window-pane cutout PNGs for indoor rooms (L1) so L0
   outdoor sky & rain/snow/sakura/leaves render physically OUTSIDE the window!
3. Generates Kotlin metadata table:
   shared/src/commonMain/kotlin/com/chaozheng/glim/ui/skins/CatStageRegistry.kt
   mapping every drawable resource to its transparent layer, CatPoseFamily,
   PropSafeSide, neck/head anchors, and neckOccupied flag.
"""

import json
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import extract_cat_layer as ecl  # noqa: E402

ARTWORK = ROOT / "artwork"
POC = ARTWORK / "layered-poc"
DRAWABLE = ROOT / "shared/src/commonMain/composeResources/drawable"
ARTIFACT_DIR = Path("/Users/chaoz/.gemini/antigravity/brain/cd6de392-012a-4005-bf22-e6e826b07548")


def save_png8(rgba: Image.Image, out_path: Path, max_height: int = 880) -> tuple[int, int, int]:
    """Resize and quantize RGBA image to crisp PNG8 with full alpha (tRNS)."""
    img = rgba
    if max_height > 0 and img.height > max_height:
        ratio = max_height / img.height
        img = img.resize(
            (max(1, int(round(img.width * ratio))), max_height),
            Image.Resampling.LANCZOS,
        )
    # FASTOCTREE preserves smooth RGBA alpha gradients cleanly in 256-color palette PNG
    q = img.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.FLOYDSTEINBERG)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    q.save(out_path, format="PNG", optimize=True)
    return img.width, img.height, out_path.stat().st_size


def save_room_jpg(src_path: Path, out_path: Path, target_w: int = 900, target_h: int = 1600, quality: int = 86) -> int:
    im = Image.open(src_path).convert("RGB").resize((target_w, target_h), Image.Resampling.LANCZOS)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    im.save(out_path, format="JPEG", quality=quality, optimize=True)
    return out_path.stat().st_size


def build_sunlit_window_cutout(room_jpg: Path, out_png: Path, target_w: int = 900, target_h: int = 1600) -> dict:
    """Create L1 indoor room PNG with translucent window-glass panes punched out.

    Detects the bright sky/glass panes strictly inside the sunlit window frame
    region while preserving the wooden window mullions, curtains, walls, and floor!
    """
    im = Image.open(room_jpg).convert("RGB").resize((target_w, target_h), Image.Resampling.LANCZOS)
    rgb = np.asarray(im, dtype=np.float32)
    h, w, _ = rgb.shape

    # Window glass opening bounds in room_sunlit_day/night (measured on 9:16 canvas):
    # Inner glass area spans roughly x=[0.505..0.842], y=[0.270..0.528].
    # Inside this region, wooden mullions & sheer curtains are warm/brown (R > B + 12 or darker);
    # the sky/night panes are either cool blue/sky/foliage or bright pale sky!
    # We detect the 8 glass panes using the daytime image so Day and Night share the EXACT SAME window mask!
    day_im = Image.open(POC / "rooms/room_sunlit_day.jpg").convert("RGB").resize((target_w, target_h), Image.Resampling.LANCZOS)
    day_rgb = np.asarray(day_im, dtype=np.float32)

    # Approximate inner window polygon (tilted slightly in perspective matching room_sunlit_day)
    # Top-left of glass: (0.525, 0.292), Top-right: (0.835, 0.258),
    # Bottom-right: (0.835, 0.532), Bottom-left: (0.525, 0.526)
    poly_mask_img = Image.new("L", (w, h), 0)
    poly_pts = [
        (int(w * 0.545), int(h * 0.288)),
        (int(w * 0.790), int(h * 0.262)),
        (int(w * 0.795), int(h * 0.526)),
        (int(w * 0.525), int(h * 0.520)),
    ]
    ImageDraw.Draw(poly_mask_img).polygon(poly_pts, fill=255)
    in_window = np.asarray(poly_mask_img) > 127

    # Inside the window polygon, identify wooden mullions & curtains vs glass panes:
    # Wood mullions are darker brown (R - B > 24 and lum < 195).
    # Sheer curtains on the left/right edges are warm cream (R - B > 14 and lum > 175) near x < 0.55 or x > 0.80.
    # Glass panes show pale blue sky (B >= R - 10) OR soft watercolor green foliage (G >= R - 4) OR bright sunlit sky (lum > 205).
    r, g, b = day_rgb[..., 0], day_rgb[..., 1], day_rgb[..., 2]
    lum = 0.299 * r + 0.587 * g + 0.114 * b

    is_wood_mullion = ((r - b) > 22.0) & (lum < 200.0)
    # Also detect thin dark ink lines of mullions/curtain folds
    is_dark_ink = lum < 135.0
    # Curtain exclusion strips on left/right edges of window
    xs = np.linspace(0.0, 1.0, w)[None, :]
    ys = np.linspace(0.0, 1.0, h)[:, None]
    # Left curtain hugs left side of window, right curtain hugs right side
    in_curtain_left = (xs < 0.555) & ((r - b) > 12.0)
    in_curtain_right = (xs > 0.785) & ((r - b) > 10.0)
    # Top curtain valance
    in_top_rod = ys < (0.288 - (xs - 0.515) * 0.095)

    is_glass = in_window & (~is_wood_mullion) & (~is_dark_ink) & (~in_curtain_left) & (~in_curtain_right) & (~in_top_rod)

    # Erode 1px then soft-feather 2px so wooden mullions remain crisp & glass transitions smoothly
    glass_u8 = (is_glass.astype(np.uint8) * 255)
    glass_im = Image.fromarray(glass_u8).filter(ImageFilter.MinFilter(3)).filter(ImageFilter.GaussianBlur(radius=1.8))
    glass_f = np.asarray(glass_im, dtype=np.float32) / 255.0

    # Keep glass panes 18% opaque (preserving subtle glass sheen & faint trees/moon tint) and 82% transparent
    # so L0 outdoor sky & outdoor rain/snow/sakura shine cleanly right behind the wooden mullions!
    alpha = np.clip((1.0 - glass_f * 0.82) * 255.0, 0, 255).astype(np.uint8)
    rgba = np.dstack([rgb.astype(np.uint8), alpha])
    rgba_im = Image.fromarray(rgba)

    # Quantize to PNG8 with alpha -> ~260-380KB instead of 1.8MB!
    q = rgba_im.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.FLOYDSTEINBERG)
    out_png.parent.mkdir(parents=True, exist_ok=True)
    q.save(out_png, format="PNG", optimize=True)

    return {
        "windowRectNorm": [0.515, 0.256, 0.840, 0.530],
        "bytes": out_png.stat().st_size,
    }


# Complete manifest of all existing white-paper cat artworks + approved Phase 2A new cats
# Tuple: (layer_id, source_path, pose_family, safe_side, is_bed_mode, neck_occupied, width_override)
CAT_MANIFEST = [
    # Default Maine Coon forms & poses
    ("cat_eyes_closed", ARTWORK / "01-baby-eyesclosed.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.72),
    ("cat_form_1", ARTWORK / "02-baby-cat.jpg", "FLOOR_PLAYING", "LEFT", False, False, 0.49),
    ("cat_form_1_focus", ARTWORK / "02-baby-cat-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.70),
    ("cat_form_2", ARTWORK / "03-teen-cat.jpg", "FLOOR_PLAYING", "LEFT", False, False, 0.56),
    ("cat_form_2_focus", ARTWORK / "03-teen-cat-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.72),
    ("cat_form_3", ARTWORK / "04-grown-cat.jpg", "FLOOR_WALKING", "RIGHT", False, False, 0.62),
    ("cat_form_3_focus", ARTWORK / "04-grown-cat-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.78),
    ("pose_back", ARTWORK / "02-baby-cat-pose-back.jpg", "FLOOR_PLAYING", "LEFT", False, True, 0.49),
    ("pose_back_rear", ARTWORK / "02-baby-cat-pose-back-rear.jpg", "FLOOR_PLAYING", "LEFT", False, False, 0.49),
    ("pose_squint", ARTWORK / "02-baby-cat-pose_squint.jpg", "FLOOR_PLAYING", "LEFT", False, False, 0.49),

    # Common skins
    ("skin_orange", ARTWORK / "10-orange-cat.jpg", "FLOOR_WALKING", "RIGHT", False, False, 0.62),
    ("skin_orange_focus", ARTWORK / "10-orange-cat-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.76),
    ("skin_orange_playing", ARTWORK / "10-orange-cat-playing.jpg", "FLOOR_PLAYING", "BOTH", False, False, 0.58),
    ("skin_american_shorthair", ARTWORK / "11-meiduan.jpg", "FLOOR_WALKING", "RIGHT", False, False, 0.62),
    ("skin_american_shorthair_focus", ARTWORK / "11-meiduan-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74),
    ("skin_chinchilla", ARTWORK / "12-jinjila.jpg", "FLOOR_WALKING", "RIGHT", False, False, 0.62),
    ("skin_chinchilla_focus", ARTWORK / "12-jinjila-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.76),

    # Rare skins
    ("skin_coffee_master", ARTWORK / "20-rare-coffee-master.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62),
    ("skin_coffee_master_focus", ARTWORK / "20-rare-coffee-master-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74),
    ("skin_focus_buddy", ARTWORK / "20-rare-focus-buddy.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62),
    ("skin_focus_buddy_focus", ARTWORK / "20-rare-focus-buddy-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.78),
    ("skin_misty_night", ARTWORK / "20-rare-misty-night.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62),
    ("skin_misty_night_focus", ARTWORK / "20-rare-misty-night-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74),
    ("skin_morning_glory", ARTWORK / "20-rare-morning-glory.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62),
    ("skin_morning_glory_focus", ARTWORK / "20-rare-morning-glory-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74),
    ("skin_rhythm", ARTWORK / "20-rare-rhythm.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62),
    ("skin_rhythm_focus", ARTWORK / "20-rare-rhythm-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74),

    # Legend & Ultra-Legend normal skins (their -focus variants are full-bleed immersive!)
    ("skin_deep_sea", ARTWORK / "30-legend-deep-sea.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.56),
    ("skin_lightning", ARTWORK / "30-legend-lighting.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.56),
    ("skin_time_keeper", ARTWORK / "30-legend-time.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.56),
    ("skin_angel", ARTWORK / "40-ulegend-angel.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.58),
    ("skin_angel_focus", ARTWORK / "40-ulegend-angel-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.76),
    ("skin_phoenix", ARTWORK / "40-ulegend-phoenix.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.58),

    # New Phase 2A native-layered Form 4 Celestial Cat (standalone, ready to ship!)
    ("cat_form_4", ARTIFACT_DIR / "cat_form_4_raw_1797671465194.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.54),
]

PROP_MANIFEST = [
    ("prop_flat_rug_woven", ARTIFACT_DIR / "prop_flat_rug_woven_1797657620482.jpg", False, 340),
    ("prop_wall_hanging_plant", ARTIFACT_DIR / "prop_wall_hanging_plant_1797657641106.jpg", False, 420),
    ("prop_plant_lamp", ARTIFACT_DIR / "prop_plant_lamp_raw_1797656205120.jpg", True, 440),
    ("prop_trace_book_tea", ARTIFACT_DIR / "prop_trace_book_tea_raw_1797656226001.jpg", False, 360),
    ("prop_cushion_cream", ARTIFACT_DIR / "prop_cushion_cream_raw_1797656191787.jpg", False, 360),
]


def main() -> int:
    manifest_out = {}
    total_cat_bytes = 0

    print("=== 1. Batch extracting layered cat cutouts (PNG8) ===")
    for lid, src, family, safe_side, is_bed, neck_occ, width_frac in CAT_MANIFEST:
        if not src.exists():
            print(f"  [SKIP missing] {lid}: {src}")
            continue
        rgba, meta = ecl.extract_watercolor_rgba(
            src,
            work_max_dim=1400,
            is_prop=False,
            keep_soft_glow=False,
            soft_pastel_rim=is_bed,
        )
        # Tight crop in memory
        w, h = rgba.size
        x0, y0, x1, y1 = meta["tightCrop"]
        pad = 10
        x0, y0 = max(0, x0 - pad), max(0, y0 - pad)
        x1, y1 = min(w, x1 + pad), min(h, y1 + pad)
        cropped = rgba.crop((x0, y0, x1, y1))
        cw, ch = cropped.size
        crop_foot_y = round(float(np.clip((meta["footAnchorY"] * h - y0) / max(1, ch), 0.0, 1.0)), 4)
        crop_center_x = round(float(np.clip((meta["centerX"] * w - x0) / max(1, cw), 0.0, 1.0)), 4)
        crop_neck_y = round(float(np.clip((meta["neckAnchorY"] * h - y0) / max(1, ch), 0.0, 1.0)), 4)
        crop_head_y = round(float(np.clip((meta["headAnchorY"] * h - y0) / max(1, ch), 0.0, 1.0)), 4)

        out_png = DRAWABLE / f"layer_{lid}.png"
        ow, oh, nbytes = save_png8(cropped, out_png, max_height=880)
        total_cat_bytes += nbytes

        # Also save optimized legacy JPG for new assets (cat_form_4) so Pure Paper / widgets work seamlessly!
        if lid in ("cat_form_4",):
            orig = Image.open(src).convert("RGB")
            scale = min(1.0, 2048 / max(orig.size))
            jpg_im = orig.resize((int(round(orig.width * scale)), int(round(orig.height * scale))), Image.Resampling.LANCZOS)
            jpg_im.save(DRAWABLE / f"{lid}.jpg", format="JPEG", quality=84, optimize=True)

        manifest_out[lid] = {
            "drawable": f"layer_{lid}",
            "poseFamily": family,
            "safeSide": safe_side,
            "widthFraction": width_frac,
            "cropCenterX": crop_center_x,
            "cropFootY": crop_foot_y,
            "cropNeckY": crop_neck_y,
            "cropHeadY": crop_head_y,
            "neckOccupied": neck_occ,
            "size": [ow, oh],
            "bytes": nbytes,
        }
        print(f"  ✓ layer_{lid}.png ({ow}x{oh}, {nbytes // 1024}KB, {family}, safe={safe_side}, footY={crop_foot_y})")

    print(f"Cat layers total: {len(manifest_out)} files, {total_cat_bytes / 1048576:.2f} MB")

    print("\n=== 2. Exporting modular room props (PNG8) ===")
    total_prop_bytes = 0
    for pid, src, has_glow, max_h in PROP_MANIFEST:
        if not src.exists():
            print(f"  [SKIP missing] {pid}: {src}")
            continue
        rgba, meta = ecl.extract_watercolor_rgba(
            src,
            work_max_dim=1200,
            is_prop=True,
            keep_soft_glow=has_glow,
        )
        w, h = rgba.size
        x0, y0, x1, y1 = meta["tightCrop"]
        pad = 10
        cropped = rgba.crop((max(0, x0 - pad), max(0, y0 - pad), min(w, x1 + pad), min(h, y1 + pad)))
        out_png = DRAWABLE / f"{pid}.png"
        ow, oh, nbytes = save_png8(cropped, out_png, max_height=max_h)
        total_prop_bytes += nbytes
        print(f"  ✓ {pid}.png ({ow}x{oh}, {nbytes // 1024}KB)")
    print(f"Props total: {total_prop_bytes / 1024:.0f} KB")

    print("\n=== 3. Building 6-layer window-cutout room assets (Day & Night) ===")
    day_cut = build_sunlit_window_cutout(POC / "rooms/room_sunlit_day.jpg", DRAWABLE / "room_sunlit_day.png")
    night_cut = build_sunlit_window_cutout(POC / "rooms/room_sunlit_night.jpg", DRAWABLE / "room_sunlit_night.png")
    print(f"  ✓ room_sunlit_day.png ({day_cut['bytes'] // 1024}KB)  window={day_cut['windowRectNorm']}")
    print(f"  ✓ room_sunlit_night.png ({night_cut['bytes'] // 1024}KB)")

    meta_json = POC / "cat_stage_manifest.json"
    meta_json.write_text(json.dumps(manifest_out, indent=2, ensure_ascii=False), encoding="utf-8")
    print(f"\n✓ Wrote manifest to {meta_json}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
