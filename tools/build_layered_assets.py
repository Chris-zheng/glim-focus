#!/usr/bin/env python3
"""Unified reproducible layered asset builder for Glim Focus.

100% repo-local (zero external machine paths): reads all master artworks from
`artwork/` and produces runtime drawables in
`shared/src/commonMain/composeResources/drawable/` plus the anchor manifest
`artwork/layered-poc/cat_stage_manifest.json`.

Outputs:
  1. 47 transparent PNG8 cat layers (`layer_*.png`) + optimized legacy JPGs for new forms/skins
  2. 10 modular room & intent trace props (`prop_*.png`)
  3. 2 anniversary bowties (`bowtie_100.png`, `bowtie_365.png`)
  4. 6 native-resolution (756x1344) true-color RGBA WebP room backdrops (`room_*.webp`)
     with translucent window/sky cutouts (zero 256-color banding, zero upscaling!)

Usage:
  python3 tools/build_layered_assets.py              # rebuild everything
  python3 tools/build_layered_assets.py --rooms-only # rebuild 6 room backdrops only
  python3 tools/build_layered_assets.py --manifest-only # refresh cat_stage_manifest.json
"""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import extract_cat_layer as ecl  # noqa: E402

ARTWORK = ROOT / "artwork"
ROOMS_DIR = ARTWORK / "rooms"
PROPS_DIR = ARTWORK / "props"
WEARABLES_DIR = ARTWORK / "wearables"
MANIFEST_PATH = ARTWORK / "layered-poc" / "cat_stage_manifest.json"
DRAWABLE = ROOT / "shared/src/commonMain/composeResources/drawable"


def save_png8(rgba: Image.Image, out_path: Path, max_height: int = 880) -> tuple[int, int, int]:
    """Resize and quantize RGBA sprite to crisp PNG8 with smooth alpha (tRNS)."""
    img = rgba
    if max_height > 0 and img.height > max_height:
        ratio = max_height / img.height
        img = img.resize(
            (max(1, int(round(img.width * ratio))), max_height),
            Image.Resampling.LANCZOS,
        )
    q = img.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.FLOYDSTEINBERG)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    q.save(out_path, format="PNG", optimize=True)
    return img.width, img.height, out_path.stat().st_size


def save_room_webp(rgba: Image.Image, out_path: Path, quality: int = 92) -> tuple[int, int, int]:
    """Save native-resolution true-color RGBA WebP (zero 256-color watercolor banding)."""
    out_path.parent.mkdir(parents=True, exist_ok=True)
    rgba.save(out_path, format="WEBP", quality=quality, method=6)
    return rgba.width, rgba.height, out_path.stat().st_size


def build_sunlit_window_cutout(room_jpg: Path, day_ref_jpg: Path, out_webp: Path) -> tuple[int, int, int]:
    """Punch 82%-transparent glass panes in room_sunlit_day/night at native resolution."""
    im = Image.open(room_jpg).convert("RGB")
    w, h = im.size
    rgb = np.asarray(im, dtype=np.float32)

    day_im = Image.open(day_ref_jpg).convert("RGB")
    if day_im.size != (w, h):
        day_im = day_im.resize((w, h), Image.Resampling.LANCZOS)
    day_rgb = np.asarray(day_im, dtype=np.float32)

    poly_mask_img = Image.new("L", (w, h), 0)
    poly_pts = [
        (int(w * 0.545), int(h * 0.288)),
        (int(w * 0.790), int(h * 0.262)),
        (int(w * 0.795), int(h * 0.526)),
        (int(w * 0.525), int(h * 0.520)),
    ]
    ImageDraw.Draw(poly_mask_img).polygon(poly_pts, fill=255)
    in_window = np.asarray(poly_mask_img) > 127

    r, g, b = day_rgb[..., 0], day_rgb[..., 1], day_rgb[..., 2]
    lum = 0.299 * r + 0.587 * g + 0.114 * b

    is_wood_mullion = ((r - b) > 22.0) & (lum < 200.0)
    is_dark_ink = lum < 135.0
    xs = np.linspace(0.0, 1.0, w)[None, :]
    ys = np.linspace(0.0, 1.0, h)[:, None]
    in_curtain_left = (xs < 0.555) & ((r - b) > 12.0)
    in_curtain_right = (xs > 0.785) & ((r - b) > 10.0)
    in_top_rod = ys < (0.288 - (xs - 0.515) * 0.095)

    is_glass = in_window & (~is_wood_mullion) & (~is_dark_ink) & (~in_curtain_left) & (~in_curtain_right) & (~in_top_rod)

    glass_im = Image.fromarray(is_glass.astype(np.uint8) * 255).filter(ImageFilter.MinFilter(3)).filter(ImageFilter.GaussianBlur(radius=1.6))
    glass_f = np.asarray(glass_im, dtype=np.float32) / 255.0

    alpha = np.clip((1.0 - glass_f * 0.82) * 255.0, 0, 255).astype(np.uint8)
    rgba_im = Image.fromarray(np.dstack([rgb.astype(np.uint8), alpha]))
    return save_room_webp(rgba_im, out_webp)


def punch_indoor_window(
    src_path: Path,
    out_webp: Path,
    poly_norm: list[tuple[float, float]],
    left_curtain_x: float | None = None,
    right_curtain_x: float | None = None,
    top_valance_y_fn=None,
) -> tuple[int, int, int]:
    """Punch 84%-transparent glass panes strictly inside wooden window frame at native size."""
    im = Image.open(src_path).convert("RGB")
    w, h = im.size
    rgb = np.asarray(im, dtype=np.float32)

    poly_mask_img = Image.new("L", (w, h), 0)
    poly_pts = [(int(w * px), int(h * py)) for px, py in poly_norm]
    ImageDraw.Draw(poly_mask_img).polygon(poly_pts, fill=255)
    in_window = np.asarray(poly_mask_img) > 127

    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    lum = 0.299 * r + 0.587 * g + 0.114 * b

    is_wood_mullion = ((r - b) > 22.0) & (lum < 212.0)
    is_dark_ink = lum < 145.0

    xs = np.linspace(0.0, 1.0, w)[None, :]
    ys = np.linspace(0.0, 1.0, h)[:, None]

    in_curtain = np.zeros((h, w), dtype=bool)
    if left_curtain_x is not None:
        in_curtain |= (xs < left_curtain_x) & ((r - b) > 10.0)
    if right_curtain_x is not None:
        in_curtain |= (xs > right_curtain_x) & ((r - b) > 10.0)
    if top_valance_y_fn is not None:
        in_curtain |= (ys < top_valance_y_fn(xs)) & ((r - b) > 6.0)

    is_glass = in_window & (~is_wood_mullion) & (~is_dark_ink) & (~in_curtain)

    glass_im = Image.fromarray(is_glass.astype(np.uint8) * 255).filter(ImageFilter.MinFilter(3)).filter(ImageFilter.GaussianBlur(radius=1.6))
    glass_f = np.asarray(glass_im, dtype=np.float32) / 255.0

    alpha = np.clip((1.0 - glass_f * 0.84) * 255.0, 0, 255).astype(np.uint8)
    rgba_im = Image.fromarray(np.dstack([rgb.astype(np.uint8), alpha]))
    return save_room_webp(rgba_im, out_webp)


def punch_courtyard_sky(src_path: Path, out_webp: Path) -> tuple[int, int, int]:
    """Punch open sky in Firefly Veranda (engawa) at native size, preserving the wind chime."""
    im = Image.open(src_path).convert("RGB")
    w, h = im.size
    rgb = np.asarray(im, dtype=np.float32)

    poly_mask_img = Image.new("L", (w, h), 0)
    poly_pts = [
        (int(w * 0.238), int(h * 0.308)),
        (int(w * 0.995), int(h * 0.244)),
        (int(w * 0.995), int(h * 0.545)),
        (int(w * 0.238), int(h * 0.555)),
    ]
    ImageDraw.Draw(poly_mask_img).polygon(poly_pts, fill=255)
    in_opening = np.asarray(poly_mask_img) > 127

    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    lum = 0.299 * r + 0.587 * g + 0.114 * b

    is_foliage_or_wood = (lum < 186.0) | ((g - b) > 16.0) | ((r - b) > 28.0)

    xs = np.linspace(0.0, 1.0, w)[None, :]
    ys = np.linspace(0.0, 1.0, h)[:, None]
    in_chime_region = (xs > 0.79) & (xs < 0.92) & (ys > 0.24) & (ys < 0.39)
    gy, gx = np.gradient(lum)
    grad = np.hypot(gx, gy)
    is_chime_ink = in_chime_region & ((lum < 168.0) | ((r - b) > 12.0) | (grad > 9.5))
    chime_dilated = np.asarray(Image.fromarray(is_chime_ink.astype(np.uint8) * 255).filter(ImageFilter.MaxFilter(5))) > 127
    chime_filled = chime_dilated.copy()
    for yi in np.where(chime_dilated.any(axis=1))[0]:
        xs_row = np.where(chime_dilated[yi])[0]
        if len(xs_row) >= 2 and (xs_row[-1] - xs_row[0]) < int(w * 0.085):
            chime_filled[yi, xs_row[0] : xs_row[-1] + 1] = True

    is_sky = in_opening & (~is_foliage_or_wood) & (~chime_filled)
    sky_im = Image.fromarray(is_sky.astype(np.uint8) * 255).filter(ImageFilter.GaussianBlur(radius=4.0))
    sky_f = np.asarray(sky_im, dtype=np.float32) / 255.0

    horizon_fade = np.clip((0.535 - ys) / 0.08, 0.0, 1.0)
    alpha = np.clip((1.0 - sky_f * horizon_fade * 0.82) * 255.0, 0, 255).astype(np.uint8)
    rgba_im = Image.fromarray(np.dstack([rgb.astype(np.uint8), alpha]))
    return save_room_webp(rgba_im, out_webp)


# Complete manifest of all 47 transparent cat layers (repo-local paths only)
# Tuple: (layer_id, source_path, pose_family, safe_side, is_bed_mode, neck_occupied, width_override, export_jpg)
CAT_MANIFEST = [
    # Default Maine Coon forms & poses
    ("cat_eyes_closed", ARTWORK / "01-baby-eyesclosed.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.72, False),
    ("cat_form_1", ARTWORK / "02-baby-cat.jpg", "FLOOR_PLAYING", "LEFT", False, False, 0.49, False),
    ("cat_form_1_focus", ARTWORK / "02-baby-cat-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.70, False),
    ("cat_form_2", ARTWORK / "03-teen-cat.jpg", "FLOOR_PLAYING", "LEFT", False, False, 0.56, False),
    ("cat_form_2_focus", ARTWORK / "03-teen-cat-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.72, False),
    ("cat_form_3", ARTWORK / "04-grown-cat.jpg", "FLOOR_WALKING", "RIGHT", False, False, 0.62, False),
    ("cat_form_3_focus", ARTWORK / "04-grown-cat-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.78, False),
    ("cat_form_4", ARTWORK / "05-celestial-cat.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.54, True),
    ("cat_form_4_focus", ARTWORK / "05-celestial-cat-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.76, True),
    ("pose_back", ARTWORK / "02-baby-cat-pose-back.jpg", "FLOOR_PLAYING", "LEFT", False, True, 0.49, False),
    ("pose_back_rear", ARTWORK / "02-baby-cat-pose-back-rear.jpg", "FLOOR_PLAYING", "LEFT", False, False, 0.49, False),
    ("pose_squint", ARTWORK / "02-baby-cat-pose_squint.jpg", "FLOOR_PLAYING", "LEFT", False, False, 0.49, False),

    # Common skins
    ("skin_orange", ARTWORK / "10-orange-cat.jpg", "FLOOR_WALKING", "RIGHT", False, False, 0.62, False),
    ("skin_orange_focus", ARTWORK / "10-orange-cat-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.76, False),
    ("skin_orange_playing", ARTWORK / "10-orange-cat-playing.jpg", "FLOOR_PLAYING", "BOTH", False, False, 0.58, False),
    ("skin_american_shorthair", ARTWORK / "11-meiduan.jpg", "FLOOR_WALKING", "RIGHT", False, False, 0.62, False),
    ("skin_american_shorthair_focus", ARTWORK / "11-meiduan-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74, False),
    ("skin_chinchilla", ARTWORK / "12-jinjila.jpg", "FLOOR_WALKING", "RIGHT", False, False, 0.62, False),
    ("skin_chinchilla_focus", ARTWORK / "12-jinjila-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.76, False),

    # Rare skins
    ("skin_coffee_master", ARTWORK / "20-rare-coffee-master.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62, False),
    ("skin_coffee_master_focus", ARTWORK / "20-rare-coffee-master-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74, False),
    ("skin_focus_buddy", ARTWORK / "20-rare-focus-buddy.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62, False),
    ("skin_focus_buddy_focus", ARTWORK / "20-rare-focus-buddy-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.78, False),
    ("skin_misty_night", ARTWORK / "20-rare-misty-night.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62, False),
    ("skin_misty_night_focus", ARTWORK / "20-rare-misty-night-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74, False),
    ("skin_morning_glory", ARTWORK / "20-rare-morning-glory.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62, False),
    ("skin_morning_glory_focus", ARTWORK / "20-rare-morning-glory-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74, False),
    ("skin_rhythm", ARTWORK / "20-rare-rhythm.jpg", "FLOOR_WALKING", "RIGHT", False, True, 0.62, False),
    ("skin_rhythm_focus", ARTWORK / "20-rare-rhythm-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.74, False),

    # 6 Intent Achievement skins (T12)
    ("skin_scholar", ARTWORK / "50-scholar.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.50, True),
    ("skin_scholar_focus", ARTWORK / "50-scholar-focus.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.52, True),
    ("skin_master", ARTWORK / "50-master.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.50, True),
    ("skin_master_focus", ARTWORK / "50-master-focus.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.52, True),
    ("skin_bookish", ARTWORK / "50-bookish.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.50, True),
    ("skin_bookish_focus", ARTWORK / "50-bookish-focus.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.52, True),
    ("skin_geek", ARTWORK / "50-geek.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.50, True),
    ("skin_geek_focus", ARTWORK / "50-geek-focus.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.52, True),
    ("skin_muse", ARTWORK / "50-muse.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.50, True),
    ("skin_muse_focus", ARTWORK / "50-muse-focus.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.52, True),
    ("skin_zen", ARTWORK / "50-zen.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.50, True),
    ("skin_zen_focus", ARTWORK / "50-zen-focus.jpg", "MAJESTIC_SEATED", "BOTH", False, True, 0.52, True),

    # Legend & Ultra-Legend normal skins (their -focus variants except angel are full-bleed immersive)
    ("skin_deep_sea", ARTWORK / "30-legend-deep-sea.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.56, False),
    ("skin_lightning", ARTWORK / "30-legend-lighting.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.56, False),
    ("skin_time_keeper", ARTWORK / "30-legend-time.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.56, False),
    ("skin_angel", ARTWORK / "40-ulegend-angel.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.58, False),
    ("skin_angel_focus", ARTWORK / "40-ulegend-angel-focus.jpg", "SELF_CONTAINED_BED", "NONE", True, True, 0.76, False),
    ("skin_phoenix", ARTWORK / "40-ulegend-phoenix.jpg", "MAJESTIC_SEATED", "NONE", False, True, 0.58, False),
]

# Tuple: (prop_id, source_path, keep_soft_glow, soft_pastel_rim, max_height)
PROP_MANIFEST = [
    ("prop_flat_rug_woven", PROPS_DIR / "prop_flat_rug_woven.jpg", False, False, 340),
    ("prop_wall_hanging_plant", PROPS_DIR / "prop_wall_hanging_plant.jpg", False, False, 420),
    ("prop_plant_lamp", PROPS_DIR / "prop_plant_lamp.jpg", True, False, 440),
    ("prop_cushion_cream", PROPS_DIR / "prop_cushion_cream.jpg", False, False, 360),
    ("prop_trace_book_tea", PROPS_DIR / "prop_trace_book_tea.jpg", False, False, 360),
    ("prop_trace_study", PROPS_DIR / "prop_trace_study.jpg", False, True, 360),
    ("prop_trace_deep_work", PROPS_DIR / "prop_trace_deep_work.jpg", False, True, 360),
    ("prop_trace_coding", PROPS_DIR / "prop_trace_coding.jpg", False, False, 360),
    ("prop_trace_creative", PROPS_DIR / "prop_trace_creative.jpg", False, False, 360),
    ("prop_trace_meditation", PROPS_DIR / "prop_trace_meditation.jpg", False, True, 360),
]

WEARABLE_MANIFEST = [
    ("bowtie_100", WEARABLES_DIR / "bowtie_100.jpg", 240),
    ("bowtie_365", WEARABLES_DIR / "bowtie_365.jpg", 240),
]


def build_all_rooms() -> None:
    print("\n=== Building 6 native-resolution true-color RGBA WebP room backdrops ===")
    # Remove any legacy banded PNG8 room files so Res.drawable.room_* has zero duplicate-name clashes
    for old_png in DRAWABLE.glob("room_*.png"):
        old_png.unlink()

    specs = [
        ("room_sunlit_day", lambda: build_sunlit_window_cutout(ROOMS_DIR / "room_sunlit_day.jpg", ROOMS_DIR / "room_sunlit_day.jpg", DRAWABLE / "room_sunlit_day.webp")),
        ("room_sunlit_night", lambda: build_sunlit_window_cutout(ROOMS_DIR / "room_sunlit_night.jpg", ROOMS_DIR / "room_sunlit_day.jpg", DRAWABLE / "room_sunlit_night.webp")),
        (
            "room_rainy_window",
            lambda: punch_indoor_window(
                ROOMS_DIR / "room_rainy_window.jpg",
                DRAWABLE / "room_rainy_window.webp",
                poly_norm=[(0.495, 0.305), (0.895, 0.275), (0.895, 0.535), (0.495, 0.530)],
                top_valance_y_fn=lambda xs: 0.325 - (xs - 0.50) * 0.04,
            ),
        ),
        (
            "room_snowy_attic",
            lambda: punch_indoor_window(
                ROOMS_DIR / "room_snowy_attic.jpg",
                DRAWABLE / "room_snowy_attic.webp",
                poly_norm=[(0.520, 0.288), (0.805, 0.268), (0.822, 0.530), (0.515, 0.524)],
                left_curtain_x=0.562,
                right_curtain_x=0.778,
            ),
        ),
        ("room_firefly_courtyard", lambda: punch_courtyard_sky(ROOMS_DIR / "room_firefly_courtyard.jpg", DRAWABLE / "room_firefly_courtyard.webp")),
        (
            "room_fireplace_cabin",
            lambda: punch_indoor_window(
                ROOMS_DIR / "room_fireplace_cabin.jpg",
                DRAWABLE / "room_fireplace_cabin.webp",
                poly_norm=[(0.500, 0.282), (0.888, 0.258), (0.888, 0.535), (0.500, 0.528)],
            ),
        ),
    ]
    total_bytes = 0
    for rid, fn in specs:
        rw, rh, nbytes = fn()
        total_bytes += nbytes
        print(f"  ✓ {rid}.webp ({rw}x{rh}, {nbytes // 1024}KB)")
    print(f"Rooms total: {len(specs)} files, {total_bytes / 1048576:.2f} MB")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--rooms-only", action="store_true", help="Only rebuild the 6 WebP room backdrops")
    args = parser.parse_args()

    if args.rooms_only:
        build_all_rooms()
        return 0

    manifest_out = {}
    total_cat_bytes = 0

    print("=== 1. Batch extracting 47 layered cat cutouts (PNG8) ===")
    for lid, src, family, safe_side, is_bed, neck_occ, width_frac, export_jpg in CAT_MANIFEST:
        if not src.exists():
            raise FileNotFoundError(f"Missing cat source master: {src}")
        rgba, meta = ecl.extract_watercolor_rgba(
            src,
            work_max_dim=1400,
            is_prop=False,
            keep_soft_glow=False,
            soft_pastel_rim=is_bed,
        )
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

        if export_jpg:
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

    print("\n=== 2. Exporting 10 modular room & intent trace props (PNG8) ===")
    total_prop_bytes = 0
    for pid, src, has_glow, pastel_rim, max_h in PROP_MANIFEST:
        if not src.exists():
            raise FileNotFoundError(f"Missing prop source master: {src}")
        rgba, meta = ecl.extract_watercolor_rgba(
            src,
            work_max_dim=1200,
            is_prop=True,
            keep_soft_glow=has_glow,
            soft_pastel_rim=pastel_rim,
        )
        w, h = rgba.size
        x0, y0, x1, y1 = meta["tightCrop"]
        pad = 10
        cropped = rgba.crop((max(0, x0 - pad), max(0, y0 - pad), min(w, x1 + pad), min(h, y1 + pad)))
        ow, oh, nbytes = save_png8(cropped, DRAWABLE / f"{pid}.png", max_height=max_h)
        total_prop_bytes += nbytes
        print(f"  ✓ {pid}.png ({ow}x{oh}, {nbytes // 1024}KB)")
    print(f"Props total: {total_prop_bytes / 1024:.0f} KB")

    print("\n=== 3. Exporting 2 anniversary bowties (PNG8) ===")
    for wid, src, max_h in WEARABLE_MANIFEST:
        if not src.exists():
            raise FileNotFoundError(f"Missing wearable source master: {src}")
        rgba, meta = ecl.extract_watercolor_rgba(src, work_max_dim=1000, is_prop=True, keep_soft_glow=False)
        w, h = rgba.size
        x0, y0, x1, y1 = meta["tightCrop"]
        pad = 8
        cropped = rgba.crop((max(0, x0 - pad), max(0, y0 - pad), min(w, x1 + pad), min(h, y1 + pad)))
        ow, oh, nbytes = save_png8(cropped, DRAWABLE / f"{wid}.png", max_height=max_h)
        print(f"  ✓ {wid}.png ({ow}x{oh}, {nbytes // 1024}KB)")

    build_all_rooms()

    MANIFEST_PATH.parent.mkdir(parents=True, exist_ok=True)
    MANIFEST_PATH.write_text(json.dumps(manifest_out, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"\n✓ Wrote complete {len(manifest_out)}-entry manifest to {MANIFEST_PATH}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
