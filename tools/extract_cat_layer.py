#!/usr/bin/env python3
"""Watercolor Cat & Prop Layered Cutout Pipeline for Glim Focus (pure Python: PIL + numpy).

Specifically engineered for Glim's hand-painted watercolor-on-cold-press-paper art:
  1. Gradient + Pigment Ink Barrier (Exterior Flood-Fill):
     Distinguishes real hand-drawn ink outlines (sharp local edge gradient OR
     saturated/dark watercolor paint) from smooth low-gradient floor shadows:
       - Seals 100% of fine fur/ankle outlines (white fur, belly, paws, eyes,
         bunnies stay solid opaque),
       - Flows effortlessly through smooth pale floor shadows to remove 100% of
         white paper pockets between the cat's legs and paws!
  2. Connected-Component Speckle Removal:
     Drops tiny disconnected paper-grain islands (< 0.05% area) for spotless night rooms.
  3. True Semi-Transparent Watercolor Shadow & Silky Lamp Glow Matting:
     Converts cast shadows into soft neutral dark shadows and feathers lamp halos
     smoothly with zero hard cutoff edge.
  4. White-Paper Color Decontamination (Anti-Halo):
     Solves Observed = alpha * F + (1 - alpha) * Paper on semi-transparent edges.
  5. Tight Crop + Normalized Anchor Metadata (JSON).

Usage:
  python3 tools/extract_cat_layer.py <input> <output_png> [--max-height 1200] [--meta-out meta.json] [--prop] [--glow]
"""

import argparse
import json
import sys
from collections import deque
from pathlib import Path

import numpy as np
from PIL import Image, ImageFilter

if sys.stdout.encoding and sys.stdout.encoding.lower() != "utf-8":
    sys.stdout.reconfigure(encoding="utf-8")
if sys.stderr.encoding and sys.stderr.encoding.lower() != "utf-8":
    sys.stderr.reconfigure(encoding="utf-8")


def _arr_to_L(arr_u8: np.ndarray) -> Image.Image:
    return Image.fromarray(arr_u8)


def estimate_paper_stats(rgb: np.ndarray) -> tuple[np.ndarray, float, float]:
    """Estimate paper RGB, 99.5th-percentile grain darkness, and grain chroma from borders."""
    h, w, _ = rgb.shape
    m_y = max(12, int(h * 0.08))
    m_x = max(10, int(w * 0.05))
    strips = np.concatenate(
        [
            rgb[:m_y, :, :].reshape(-1, 3),
            rgb[-m_y:, :, :].reshape(-1, 3),
            rgb[:, :m_x, :].reshape(-1, 3),
            rgb[:, -m_x:, :].reshape(-1, 3),
        ],
        axis=0,
    )
    lum = strips.mean(axis=1)
    paper_samples = strips[lum >= np.percentile(lum, 35)]
    paper_rgb = np.median(paper_samples, axis=0).astype(np.float32)
    dark = np.maximum(0.0, paper_rgb[None, :] - paper_samples).max(axis=1)
    chroma = paper_samples.max(axis=1) - paper_samples.min(axis=1)
    noise_dark = float(np.percentile(dark, 99.5))
    noise_chroma = float(np.percentile(chroma, 99.5))
    return paper_rgb, max(10.0, min(noise_dark, 34.0)), max(8.0, min(noise_chroma, 22.0))


def box_dilate(mask_bool: np.ndarray, radius: int) -> np.ndarray:
    if radius <= 0:
        return mask_bool
    im = _arr_to_L(mask_bool.astype(np.uint8) * 255)
    if radius > 14:
        scale = max(2, radius // 8)
        sw, sh = max(1, im.width // scale), max(1, im.height // scale)
        sr = max(1, int(round(radius / scale)))
        small = im.resize((sw, sh), Image.Resampling.BILINEAR)
        small = small.filter(ImageFilter.MaxFilter(sr * 2 + 1))
        im = small.resize(im.size, Image.Resampling.BILINEAR)
    else:
        im = im.filter(ImageFilter.MaxFilter(radius * 2 + 1))
    return np.asarray(im) > 127


def box_erode(mask_bool: np.ndarray, radius: int) -> np.ndarray:
    if radius <= 0:
        return mask_bool
    im = _arr_to_L(mask_bool.astype(np.uint8) * 255)
    im = im.filter(ImageFilter.MinFilter(radius * 2 + 1))
    return np.asarray(im) > 127


def gaussian_blur_f(arr: np.ndarray, radius: float) -> np.ndarray:
    if radius <= 0.1:
        return arr
    im = _arr_to_L(np.clip(arr * 255.0, 0, 255).astype(np.uint8))
    im = im.filter(ImageFilter.GaussianBlur(radius=radius))
    return np.asarray(im, dtype=np.float32) / 255.0


def compute_gradient_mag(rgb: np.ndarray) -> np.ndarray:
    """Compute Sobel-like luminance gradient magnitude (detects crisp ink outlines, ignores smooth shadows)."""
    lum = 0.299 * rgb[..., 0] + 0.587 * rgb[..., 1] + 0.114 * rgb[..., 2]
    # Light 1px smooth suppresses micro embossed paper grain while keeping ink lines crisp
    lum_s = gaussian_blur_f(lum / 255.0, radius=0.9) * 255.0
    gx = np.zeros_like(lum_s)
    gy = np.zeros_like(lum_s)
    gx[:, 1:-1] = (lum_s[:, 2:] - lum_s[:, :-2]) * 0.5
    gy[1:-1, :] = (lum_s[2:, :] - lum_s[:-2, :]) * 0.5
    return np.hypot(gx, gy)


def flood_fill_exterior(is_passable: np.ndarray) -> np.ndarray:
    """4-connected BFS flood fill from all passable border pixels."""
    h, w = is_passable.shape
    visited = np.zeros((h, w), dtype=bool)
    q = deque()

    for x in range(w):
        if is_passable[0, x] and not visited[0, x]:
            visited[0, x] = True
            q.append((0, x))
        if is_passable[h - 1, x] and not visited[h - 1, x]:
            visited[h - 1, x] = True
            q.append((h - 1, x))
    for y in range(1, h - 1):
        if is_passable[y, 0] and not visited[y, 0]:
            visited[y, 0] = True
            q.append((y, 0))
        if is_passable[y, w - 1] and not visited[y, w - 1]:
            visited[y, w - 1] = True
            q.append((y, w - 1))

    while q:
        y, x = q.popleft()
        if y > 0 and is_passable[y - 1, x] and not visited[y - 1, x]:
            visited[y - 1, x] = True
            q.append((y - 1, x))
        if y + 1 < h and is_passable[y + 1, x] and not visited[y + 1, x]:
            visited[y + 1, x] = True
            q.append((y + 1, x))
        if x > 0 and is_passable[y, x - 1] and not visited[y, x - 1]:
            visited[y, x - 1] = True
            q.append((y, x - 1))
        if x + 1 < w and is_passable[y, x + 1] and not visited[y, x + 1]:
            visited[y, x + 1] = True
            q.append((y, x + 1))

    return visited


def filter_small_components(mask_bool: np.ndarray, min_area_ratio: float = 0.0005) -> np.ndarray:
    """Keep only connected components with area >= min_area_ratio * total_pixels (runs on half-res)."""
    h, w = mask_bool.shape
    half_h, half_w = max(1, h // 2), max(1, w // 2)
    small = np.asarray(
        _arr_to_L(mask_bool.astype(np.uint8) * 255).resize((half_w, half_h), Image.Resampling.NEAREST)
    ) > 127

    visited = np.zeros_like(small, dtype=bool)
    keep = np.zeros_like(small, dtype=bool)
    min_pixels = max(16, int(round(half_h * half_w * min_area_ratio)))

    ys, xs = np.where(small)
    for sy, sx in zip(ys.tolist(), xs.tolist()):
        if visited[sy, sx]:
            continue
        comp = []
        q = deque([(sy, sx)])
        visited[sy, sx] = True
        while q:
            cy, cx = q.popleft()
            comp.append((cy, cx))
            if cy > 0 and small[cy - 1, cx] and not visited[cy - 1, cx]:
                visited[cy - 1, cx] = True
                q.append((cy - 1, cx))
            if cy + 1 < half_h and small[cy + 1, cx] and not visited[cy + 1, cx]:
                visited[cy + 1, cx] = True
                q.append((cy + 1, cx))
            if cx > 0 and small[cy, cx - 1] and not visited[cy, cx - 1]:
                visited[cy, cx - 1] = True
                q.append((cy, cx - 1))
            if cx + 1 < half_w and small[cy, cx + 1] and not visited[cy, cx + 1]:
                visited[cy, cx + 1] = True
                q.append((cy, cx + 1))
        if len(comp) >= min_pixels:
            for cy, cx in comp:
                keep[cy, cx] = True

    up = np.asarray(
        _arr_to_L(keep.astype(np.uint8) * 255).resize((w, h), Image.Resampling.NEAREST)
    ) > 127
    return mask_bool & up


def extract_watercolor_rgba(
    src_path: Path,
    work_max_dim: int = 1600,
    is_prop: bool = False,
    keep_soft_glow: bool = False,
    soft_pastel_rim: bool = False,
) -> tuple[Image.Image, dict]:
    """Extract clean RGBA cutout with preserved white fur, open leg gaps, zero specks & soft shadows."""
    orig = Image.open(src_path).convert("RGB")
    ow, oh = orig.size
    scale = min(1.0, work_max_dim / max(ow, oh))
    ww, wh = max(1, int(round(ow * scale))), max(1, int(round(oh * scale)))
    work = orig.resize((ww, wh), Image.Resampling.LANCZOS) if scale < 1.0 else orig

    rgb = np.asarray(work, dtype=np.float32)
    paper_rgb, paper_noise, paper_chroma = estimate_paper_stats(rgb)

    diff_dark = np.maximum(0.0, paper_rgb[None, None, :] - rgb)
    max_dark = diff_dark.max(axis=2)
    mean_dark = diff_dark.mean(axis=2)
    chroma = rgb.max(axis=2) - rgb.min(axis=2)
    grad = compute_gradient_mag(rgb)

    smooth_dark = gaussian_blur_f(np.clip(mean_dark / 255.0, 0.0, 1.0), radius=2.2) * 255.0
    smooth_chroma = gaussian_blur_f(np.clip(chroma / 255.0, 0.0, 1.0), radius=3.0) * 255.0

    # --- Pass 1: Crisp Ink-Outline + Deep Paint Barrier (ignores smooth pale shadows!) ---
    # 1) Real ink linework has crisp gradient (> 8.5) AND is noticeably darker/colored than paper
    ink_edge = (grad > 8.5) & ((max_dark > max(20.0, paper_noise + 7.0)) | (chroma > 16.0))
    # 2) Solid painted regions (fur, cushion, ceramic, wood) are clearly darker or more saturated
    #    than pale floor shadows (shadows typically have max_dark < 54 and chroma < 32).
    if keep_soft_glow:
        # For glowing lamps, NEVER let the bright yellow-amber watercolor halo become solid_interior!
        # Only dark physical ink/brass/terracotta/leaves form the solid body; the entire halo stays silky-feathered.
        solid_paint = (max_dark > 68.0)
        ink_edge = (grad > 11.5) & (max_dark > 34.0)
    elif soft_pastel_rim:
        # For Family D self-contained pastel cushions/moons/clouds (no leg gaps to open):
        # seal delicate pale-cream/pastel-yellow watercolor rims cleanly.
        solid_paint = (max_dark > 24.0) | (chroma > 16.0)
        ink_edge = (grad > 6.5) & ((max_dark > 15.0) | (chroma > 12.0))
    else:
        solid_paint = (max_dark > 58.0) | (chroma > 36.0)

    barrier_raw = ink_edge | solid_paint
    # Close tiny 1-2px ink breaks along white paws/ankles without bridging wide leg gaps
    barrier = box_erode(box_dilate(barrier_raw, 2), 1)

    # Flood fill exterior paper at half-res (fast + clean)
    half_h, half_w = max(1, wh // 2), max(1, ww // 2)
    barrier_half = np.asarray(
        _arr_to_L(barrier.astype(np.uint8) * 255).resize((half_w, half_h), Image.Resampling.BILINEAR)
    ) > 48
    exterior_half = flood_fill_exterior(~barrier_half)
    exterior = np.asarray(
        _arr_to_L(exterior_half.astype(np.uint8) * 255).resize((ww, wh), Image.Resampling.BILINEAR)
    ) > 127

    raw_solid = box_erode(~exterior, 1)
    solid_interior = filter_small_components(raw_solid, min_area_ratio=0.0005)

    # Border safety mask
    border_mask = np.ones((wh, ww), dtype=bool)
    bm = max(6, int(round(min(ww, wh) * 0.012)))
    border_mask[:bm, :] = False
    border_mask[-bm:, :] = False
    border_mask[:, :bm] = False
    border_mask[:, -bm:] = False
    solid_interior &= border_mask

    # --- Pass 2: Soft Edge / Whisker / Watercolor Cast Shadow Matting ---
    # 1. Fine edge & whisker band (within 9px of solid silhouette)
    edge_band = box_dilate(solid_interior, 9) & (~solid_interior) & border_mask
    whisker_a = np.clip((max_dark - (paper_noise + 6.0)) / 36.0, 0.0, 1.0)

    # 2. Soft watercolor contact shadow band around/below subject
    shadow_pad = 30 if not is_prop else 24
    shadow_band = box_dilate(solid_interior, shadow_pad) & (~solid_interior) & border_mask
    # Smooth low-frequency cast shadow (averages out paper bumps cleanly!)
    shadow_a = np.clip((smooth_dark - 8.5) / 56.0, 0.0, 0.42)

    ext_alpha = np.zeros((wh, ww), dtype=np.float32)
    ext_alpha = np.where(edge_band, np.maximum(ext_alpha, whisker_a), ext_alpha)
    ext_alpha = np.where(shadow_band, np.maximum(ext_alpha, shadow_a), ext_alpha)

    # 3. Silky watercolor glow halo (only when --glow is enabled, e.g. desk lamp!)
    glow_mask = np.zeros((wh, ww), dtype=np.float32)
    if keep_soft_glow:
        glow_zone = box_dilate(solid_interior, 110) & (~solid_interior) & border_mask
        # Warm glow has clear yellow-amber chroma (R > B by > 10)
        warmth = np.maximum(0.0, rgb[..., 0] - rgb[..., 2])
        warmth_s = gaussian_blur_f(np.clip(warmth / 255.0, 0.0, 1.0), radius=4.0) * 255.0
        raw_glow = np.where(glow_zone, np.clip((warmth_s - 6.0) / 55.0, 0.0, 0.58), 0.0)
        # Heavy Gaussian feather eliminates any circular cutoff rim!
        glow_mask = gaussian_blur_f(raw_glow, radius=16.0)
        ext_alpha = np.maximum(ext_alpha, glow_mask)

    alpha = np.where(solid_interior, 1.0, ext_alpha).astype(np.float32)

    # Gentle 0.6px anti-aliasing on silhouette seam
    alpha_soft = gaussian_blur_f(alpha, radius=0.6)
    alpha = np.where(solid_interior, np.maximum(alpha, alpha_soft), alpha_soft)
    alpha = np.where(alpha < 0.025, 0.0, np.clip(alpha, 0.0, 1.0))

    # --- Pass 3: White-Paper Color Decontamination (Anti-Halo on Dark Night Rooms!) ---
    safe_a = np.maximum(alpha, 0.14)[..., None]
    decontam = (rgb - (1.0 - alpha[..., None]) * paper_rgb[None, None, :]) / safe_a
    decontam = np.clip(decontam, 0.0, 255.0)

    if keep_soft_glow:
        # Keep lamp halo warm golden-amber (never darkened into gray shadow)
        warm_halo = np.stack(
            [
                np.full((wh, ww), 255.0, dtype=np.float32),
                np.full((wh, ww), 214.0, dtype=np.float32),
                np.full((wh, ww), 126.0, dtype=np.float32),
            ],
            axis=-1,
        )
        is_glow_px = (glow_mask > 0.02) & (~solid_interior)
        # Non-glow exterior pixels (pot/lamp base cast shadow) stay dark neutral shadow
        shadow_tint = np.clip(decontam * 0.48, 0.0, 120.0)
        ext_rgb = np.where(is_glow_px[..., None], warm_halo, shadow_tint)
    else:
        # Cast shadows outside solid silhouette become clean subtle neutral shadows
        # (never pale chalky lavender puddles on dark wooden floors!)
        shadow_tint = np.clip(decontam * 0.45, 0.0, 115.0)
        is_whisker = edge_band & (max_dark > 36.0)
        ext_rgb = np.where(is_whisker[..., None], decontam, shadow_tint)

    edge_blend = np.clip((0.98 - alpha) / 0.30, 0.0, 1.0)[..., None]
    out_rgb = np.where(
        solid_interior[..., None],
        rgb * (1.0 - edge_blend * 0.55) + decontam * (edge_blend * 0.55),
        ext_rgb,
    )

    rgba = np.zeros((wh, ww, 4), dtype=np.uint8)
    rgba[..., :3] = np.clip(np.round(out_rgb), 0, 255).astype(np.uint8)
    rgba[..., 3] = np.clip(np.round(alpha * 255.0), 0, 255).astype(np.uint8)

    # --- Compute Anchor Metadata on Normalized Canvas (0..1) ---
    solid_ys, solid_xs = np.where(solid_interior)
    vis_ys, vis_xs = np.where(alpha > 0.04)
    if len(solid_ys) == 0:
        solid_ys, solid_xs = vis_ys, vis_xs

    if len(vis_ys) > 0:
        x0, x1 = int(vis_xs.min()), int(vis_xs.max()) + 1
        y0, y1 = int(vis_ys.min()), int(vis_ys.max()) + 1
        foot_y = float(np.percentile(solid_ys, 97)) / wh
        head_y = float(np.percentile(solid_ys, 12)) / wh
        neck_y = float(np.percentile(solid_ys, 38)) / wh
        center_x = float(np.mean(solid_xs)) / ww
    else:
        x0, y0, x1, y1 = 0, 0, ww, wh
        foot_y, head_y, neck_y, center_x = 0.78, 0.28, 0.44, 0.50

    meta = {
        "source": src_path.name,
        "sourceSize": [ow, oh],
        "workSize": [ww, wh],
        "paperRgb": [round(float(c), 1) for c in paper_rgb],
        "paperNoiseP995": round(paper_noise, 2),
        "tightCrop": [x0, y0, x1, y1],
        "tightCropNorm": [
            round(x0 / ww, 4),
            round(y0 / wh, 4),
            round(x1 / ww, 4),
            round(y1 / wh, 4),
        ],
        "centerX": round(center_x, 4),
        "footAnchorY": round(foot_y, 4),
        "headAnchorY": round(head_y, 4),
        "neckAnchorY": round(neck_y, 4),
        "opaqueCoveragePct": round(float(np.mean(alpha > 0.05) * 100.0), 2),
    }

    return Image.fromarray(rgba), meta


def save_output(
    rgba_img: Image.Image,
    meta: dict,
    out_path: Path,
    tight_crop: bool = True,
    max_height: int = 1200,
    pad_px: int = 12,
) -> dict:
    w, h = rgba_img.size
    if tight_crop:
        x0, y0, x1, y1 = meta["tightCrop"]
        x0 = max(0, x0 - pad_px)
        y0 = max(0, y0 - pad_px)
        x1 = min(w, x1 + pad_px)
        y1 = min(h, y1 + pad_px)
        cropped = rgba_img.crop((x0, y0, x1, y1))
        cw, ch = cropped.size
        foot_in_crop = (meta["footAnchorY"] * h - y0) / max(1, ch)
        center_in_crop = (meta["centerX"] * w - x0) / max(1, cw)
        neck_in_crop = (meta["neckAnchorY"] * h - y0) / max(1, ch)
        meta["cropFootY"] = round(float(np.clip(foot_in_crop, 0.0, 1.0)), 4)
        meta["cropCenterX"] = round(float(np.clip(center_in_crop, 0.0, 1.0)), 4)
        meta["cropNeckY"] = round(float(np.clip(neck_in_crop, 0.0, 1.0)), 4)
        img = cropped
    else:
        img = rgba_img

    if max_height > 0 and img.height > max_height:
        ratio = max_height / img.height
        img = img.resize(
            (max(1, int(round(img.width * ratio))), max_height),
            Image.Resampling.LANCZOS,
        )

    out_path.parent.mkdir(parents=True, exist_ok=True)
    img.save(out_path, format="PNG", optimize=True)
    meta["outputSize"] = [img.width, img.height]
    meta["outputBytes"] = out_path.stat().st_size
    return meta


def main() -> int:
    parser = argparse.ArgumentParser(description="Extract layered RGBA watercolor cat/prop cutout")
    parser.add_argument("input", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--max-height", type=int, default=1200)
    parser.add_argument("--work-max-dim", type=int, default=1600)
    parser.add_argument("--no-crop", action="store_true", help="Keep full 9:16 canvas")
    parser.add_argument("--prop", action="store_true", help="Use tighter prop shadow radius")
    parser.add_argument("--glow", action="store_true", help="Preserve silky warm glow halo (e.g. lamps)")
    parser.add_argument("--bed", action="store_true", help="Seal pale pastel rim on self-contained bed/moon/cushion art")
    parser.add_argument("--meta-out", type=Path, default=None)
    args = parser.parse_args()

    rgba, meta = extract_watercolor_rgba(
        args.input,
        work_max_dim=args.work_max_dim,
        is_prop=args.prop,
        keep_soft_glow=args.glow,
        soft_pastel_rim=args.bed,
    )
    meta = save_output(
        rgba,
        meta,
        args.output,
        tight_crop=not args.no_crop,
        max_height=args.max_height,
    )
    if args.meta_out:
        args.meta_out.parent.mkdir(parents=True, exist_ok=True)
        args.meta_out.write_text(json.dumps(meta, indent=2, ensure_ascii=False), encoding="utf-8")

    print(
        f"✓ {args.input.name} -> {args.output.name} "
        f"({meta['outputSize'][0]}x{meta['outputSize'][1]}, {meta['outputBytes'] // 1024}KB, "
        f"footY={meta['footAnchorY']}, cropFootY={meta.get('cropFootY')})"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
