#!/usr/bin/env python3
"""Phase 2A Tail Asset Processor:
1. Extracts Form 4 Celestial Cat focus pose -> layer_cat_form_4_focus.png + cat_form_4_focus.jpg
2. Extracts 5 remaining intent trace props -> prop_trace_{study,deep_work,coding,creative,meditation}.png
3. Builds translucent window/sky cutout PNG8s for the 4 bespoke Glim+ rooms:
   - room_rainy_window.png
   - room_snowy_attic.png
   - room_firefly_courtyard.png
   - room_fireplace_cabin.png
4. Renders a visual verification sheet to artifact directory so we can visually inspect every cutout!
"""

from __future__ import annotations

import json
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import extract_cat_layer as ecl  # noqa: E402

DRAWABLE = ROOT / "shared/src/commonMain/composeResources/drawable"
ARTIFACT_DIR = Path("/Users/chaoz/.gemini/antigravity/brain/cd6de392-012a-4005-bf22-e6e826b07548")


def save_png8(rgba: Image.Image, out_path: Path, max_height: int = 880) -> tuple[int, int, int]:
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


def punch_indoor_window(
    src_path: Path,
    out_png: Path,
    poly_norm: list[tuple[float, float]],
    left_curtain_x: float | None = None,
    right_curtain_x: float | None = None,
    top_valance_y_fn=None,
    target_w: int = 900,
    target_h: int = 1600,
) -> tuple[Image.Image, int]:
    """Punch 82%-transparent glass panes strictly inside wooden window frame."""
    im = Image.open(src_path).convert("RGB").resize((target_w, target_h), Image.Resampling.LANCZOS)
    rgb = np.asarray(im, dtype=np.float32)
    h, w, _ = rgb.shape

    poly_mask_img = Image.new("L", (w, h), 0)
    poly_pts = [(int(w * px), int(h * py)) for px, py in poly_norm]
    ImageDraw.Draw(poly_mask_img).polygon(poly_pts, fill=255)
    in_window = np.asarray(poly_mask_img) > 127

    r, g, b = rgb[..., 0], rgb[..., 1], rgb[..., 2]
    lum = 0.299 * r + 0.587 * g + 0.114 * b

    # Wooden mullions are warm brown (R - B > 22 and lum < 210); dark ink is lum < 145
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

    glass_u8 = is_glass.astype(np.uint8) * 255
    glass_im = Image.fromarray(glass_u8).filter(ImageFilter.MinFilter(3)).filter(ImageFilter.GaussianBlur(radius=1.8))
    glass_f = np.asarray(glass_im, dtype=np.float32) / 255.0

    alpha = np.clip((1.0 - glass_f * 0.84) * 255.0, 0, 255).astype(np.uint8)
    rgba = np.dstack([rgb.astype(np.uint8), alpha])
    rgba_im = Image.fromarray(rgba)
    _, _, nbytes = save_png8(rgba_im, out_png, max_height=target_h)
    return rgba_im, nbytes


def punch_courtyard_sky(
    src_path: Path,
    out_png: Path,
    target_w: int = 900,
    target_h: int = 1600,
) -> tuple[Image.Image, int]:
    """Punch open sky in Firefly Veranda (engawa) so L0 Day/Night sky gradient shines naturally."""
    im = Image.open(src_path).convert("RGB").resize((target_w, target_h), Image.Resampling.LANCZOS)
    rgb = np.asarray(im, dtype=np.float32)
    h, w, _ = rgb.shape

    # Sky opening sits below the slanted cedar roof eave and right of the left wooden pillar:
    # Pillar right edge ~ x=0.235; roof eave goes from (0.235, 0.305) to (0.995, 0.245);
    # horizon/hills sit around y=0.535.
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

    # Keep dark foliage, wooden pillar, roof eave, and wind chime strip intact;
    # Open sky is bright pale blue/cream (lum > 186 and not warm green/brown foliage)
    is_foliage_or_wood = (lum < 186.0) | ((g - b) > 16.0) | ((r - b) > 28.0)

    # Protect ONLY the wind chime's glass contour & warm paper strip (no rectangular box!):
    # The sky around the chime is cool pale blue (b >= r - 2), whereas the paper strip is warm cream (r > b + 6)
    # and the glass rim/string is darker ink (lum < 205) or high gradient!
    xs = np.linspace(0.0, 1.0, w)[None, :]
    ys = np.linspace(0.0, 1.0, h)[:, None]
    in_chime_region = (xs > 0.79) & (xs < 0.92) & (ys > 0.24) & (ys < 0.39)
    gy, gx = np.gradient(lum)
    grad = np.hypot(gx, gy)
    is_chime_ink = in_chime_region & ((lum < 168.0) | ((r - b) > 12.0) | (grad > 9.5))
    # Dilate slightly and fill row-spans strictly between ink outlines of the chime bell & strip
    chime_u8 = (is_chime_ink.astype(np.uint8) * 255)
    chime_dilated = np.asarray(Image.fromarray(chime_u8).filter(ImageFilter.MaxFilter(5))) > 127
    chime_filled = chime_dilated.copy()
    ys_idx = np.where(chime_dilated.any(axis=1))[0]
    for yi in ys_idx:
        xs_row = np.where(chime_dilated[yi])[0]
        if len(xs_row) >= 2 and (xs_row[-1] - xs_row[0]) < int(w * 0.085):
            chime_filled[yi, xs_row[0] : xs_row[-1] + 1] = True

    is_sky = in_opening & (~is_foliage_or_wood) & (~chime_filled)

    # Smooth feathering so horizon haze blends softly into the L0 Day/Night sky gradient
    sky_im = Image.fromarray(is_sky.astype(np.uint8) * 255).filter(ImageFilter.GaussianBlur(radius=4.5))
    sky_f = np.asarray(sky_im, dtype=np.float32) / 255.0

    # Vertical fade near horizon so grass/distant hills blend into sky without a hard line
    horizon_fade = np.clip((0.535 - ys) / 0.08, 0.0, 1.0)
    effective_cut = sky_f * horizon_fade * 0.82

    alpha = np.clip((1.0 - effective_cut) * 255.0, 0, 255).astype(np.uint8)
    rgba = np.dstack([rgb.astype(np.uint8), alpha])
    rgba_im = Image.fromarray(rgba)
    _, _, nbytes = save_png8(rgba_im, out_png, max_height=target_h)
    return rgba_im, nbytes


def main() -> int:
    results = {}

    print("=== 1. Extracting Form 4 Celestial Cat Focus Pose ===")
    f4_src = ARTIFACT_DIR / "cat_form_4_focus_raw_1797700873522.jpg"
    rgba, meta = ecl.extract_watercolor_rgba(
        f4_src,
        work_max_dim=1400,
        is_prop=False,
        keep_soft_glow=False,
        soft_pastel_rim=True,  # cream cloud cushion -> seal pale pastel rim!
    )
    w, h = rgba.size
    x0, y0, x1, y1 = meta["tightCrop"]
    pad = 10
    x0, y0, x1, y1 = max(0, x0 - pad), max(0, y0 - pad), min(w, x1 + pad), min(h, y1 + pad)
    cropped = rgba.crop((x0, y0, x1, y1))
    cw, ch = cropped.size
    crop_center_x = round(float(np.clip((meta["centerX"] * w - x0) / max(1, cw), 0.0, 1.0)), 4)
    ow, oh, nbytes = save_png8(cropped, DRAWABLE / "layer_cat_form_4_focus.png", max_height=880)

    # Also save optimized legacy JPG for Pure Paper mode
    orig = Image.open(f4_src).convert("RGB")
    scale = min(1.0, 2048 / max(orig.size))
    jpg_im = orig.resize((int(round(orig.width * scale)), int(round(orig.height * scale))), Image.Resampling.LANCZOS)
    jpg_im.save(DRAWABLE / "cat_form_4_focus.jpg", format="JPEG", quality=84, optimize=True)
    results["cat_form_4_focus"] = {
        "size": [ow, oh],
        "bytes": nbytes,
        "cropCenterX": crop_center_x,
    }
    print(f"  ✓ layer_cat_form_4_focus.png ({ow}x{oh}, {nbytes // 1024}KB, centerX={crop_center_x})")

    print("\n=== 2. Extracting 5 Remaining Intent Trace Props ===")
    trace_props = [
        ("prop_trace_study", ARTIFACT_DIR / "prop_trace_study_raw_1797700934716.jpg", True),
        ("prop_trace_deep_work", ARTIFACT_DIR / "prop_trace_deep_work_raw_1797700943911.jpg", True),
        ("prop_trace_coding", ARTIFACT_DIR / "prop_trace_coding_raw_1797700892531.jpg", False),
        ("prop_trace_creative", ARTIFACT_DIR / "prop_trace_creative_raw_1797700901046.jpg", False),
        ("prop_trace_meditation", ARTIFACT_DIR / "prop_trace_meditation_raw_1797700911588.jpg", True),
    ]
    prop_images = {}
    for pid, psrc, pastel_rim in trace_props:
        prgba, pmeta = ecl.extract_watercolor_rgba(
            psrc,
            work_max_dim=1200,
            is_prop=True,
            keep_soft_glow=False,
            soft_pastel_rim=pastel_rim,
        )
        pw, ph = prgba.size
        px0, py0, px1, py1 = pmeta["tightCrop"]
        pad = 10
        pcrop = prgba.crop((max(0, px0 - pad), max(0, py0 - pad), min(pw, px1 + pad), min(ph, py1 + pad)))
        pow_, poh_, pbytes = save_png8(pcrop, DRAWABLE / f"{pid}.png", max_height=360)
        prop_images[pid] = pcrop
        print(f"  ✓ {pid}.png ({pow_}x{poh_}, {pbytes // 1024}KB)")

    print("\n=== 3. Building 4 Bespoke Glim+ Rooms (Translucent Window/Sky Cutouts) ===")
    room_specs = [
        (
            "room_rainy_window",
            ARTIFACT_DIR / "room_rainy_window_raw_1797700955284.jpg",
            "indoor",
            {
                "poly_norm": [(0.495, 0.305), (0.895, 0.275), (0.895, 0.535), (0.495, 0.530)],
                "top_valance_y_fn": lambda xs: 0.325 - (xs - 0.50) * 0.04,
            },
            (110, 130, 155),  # preview rainy blue-grey sky
        ),
        (
            "room_snowy_attic",
            ARTIFACT_DIR / "room_snowy_attic_raw_1797700893417.jpg",
            "indoor",
            {
                "poly_norm": [(0.520, 0.288), (0.805, 0.268), (0.822, 0.530), (0.515, 0.524)],
                "left_curtain_x": 0.562,
                "right_curtain_x": 0.778,
            },
            (30, 48, 82),  # preview snowy winter night sky
        ),
        (
            "room_firefly_courtyard",
            ARTIFACT_DIR / "room_firefly_courtyard_raw_1797700913161.jpg",
            "courtyard",
            {},
            (22, 48, 52),  # preview summer firefly twilight sky
        ),
        (
            "room_fireplace_cabin",
            ARTIFACT_DIR / "room_fireplace_cabin_raw_1797700923786.jpg",
            "indoor",
            {
                "poly_norm": [(0.500, 0.282), (0.888, 0.258), (0.888, 0.535), (0.500, 0.528)],
            },
            (36, 26, 38),  # preview winter cabin dusk sky
        ),
    ]

    room_previews = []
    sample_cat = Image.open(DRAWABLE / "layer_cat_form_3.png").convert("RGBA")
    for rid, rsrc, mode, kwargs, sky_rgb in room_specs:
        out_png = DRAWABLE / f"{rid}.png"
        if mode == "indoor":
            room_rgba, rbytes = punch_indoor_window(rsrc, out_png, **kwargs)
        else:
            room_rgba, rbytes = punch_courtyard_sky(rsrc, out_png)
        print(f"  ✓ {rid}.png (900x1600, {rbytes // 1024}KB)")

        # Compose quick visual preview: sky + punched room + sample cat
        canvas = Image.new("RGBA", (900, 1600), (*sky_rgb, 255))
        canvas.alpha_composite(room_rgba)
        # Paste sample cat at stageX=0.5, stageY=0.752, width=0.60
        cw = int(900 * 0.58)
        ch = int(sample_cat.height * (cw / sample_cat.width))
        cat_rs = sample_cat.resize((cw, ch), Image.Resampling.LANCZOS)
        canvas.alpha_composite(cat_rs, (int(450 - cw * 0.5), int(1600 * 0.752 - ch * 0.84)))
        room_previews.append((rid, canvas.convert("RGB").resize((450, 800), Image.Resampling.LANCZOS)))

    # Build verification contact sheet: top row = 4 bespoke rooms w/ sky cutout + cat;
    # bottom row = Form 4 focus + 5 trace props on warm wood tone so any white halo shows up immediately!
    sheet_w = 450 * 4
    sheet_h = 800 + 360
    sheet = Image.new("RGB", (sheet_w, sheet_h), (242, 234, 223))
    for i, (rid, rp) in enumerate(room_previews):
        sheet.paste(rp, (i * 450, 0))

    # Bottom strip: warm oak background (188, 152, 114) to test halo cleanliness on Form 4 focus + 5 props!
    strip = Image.new("RGBA", (sheet_w, 360), (188, 152, 114, 255))
    items = [("cat_form_4_focus", cropped)] + list(prop_images.items())
    cell_w = sheet_w // len(items)
    for i, (name, im_rgba) in enumerate(items):
        scale = min((cell_w - 24) / im_rgba.width, 320 / im_rgba.height)
        rs = im_rgba.resize((max(1, int(im_rgba.width * scale)), max(1, int(im_rgba.height * scale))), Image.Resampling.LANCZOS)
        ox = i * cell_w + (cell_w - rs.width) // 2
        oy = (360 - rs.height) // 2
        strip.alpha_composite(rs, (ox, oy))
    sheet.paste(strip.convert("RGB"), (0, 800))

    verify_path = ARTIFACT_DIR / "phase2a_tail_verification.jpg"
    sheet.save(verify_path, format="JPEG", quality=88, optimize=True)
    print(f"\n✓ Saved visual verification sheet: {verify_path}")
    print(json.dumps(results, indent=2))
    return 0


if __name__ == "__main__":
    sys.exit(main())
