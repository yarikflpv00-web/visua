#!/usr/bin/env python3
"""Generates a multi-channel signed distance field (MSDF) font atlas.

Pipeline:
  1. Extract glyph outlines from a TTF with fontTools (quadratic beziers
     are flattened to short line segments for robust distance queries).
  2. Color every segment into one of 3 channels (R/G/B), cycling at corners.
  3. For every pixel in the glyph cell compute, per channel, the signed
     distance to the nearest segment of that color (non-zero winding rule
     provides the sign; channels without nearby edges fall back to the
     global signed distance).
  4. Encode distance/pxRange into RGB and pack cells into an atlas PNG.

Outputs:
  assets/darkneonui/textures/font/msdf_atlas.png (+ .png.mcmeta)
  assets/darkneonui/font/msdf_metrics.json
  tools/msdf_preview.png (human-checkable rasterization of the atlas)
"""

import json
import math
import os
import sys

import numpy as np
from fontTools.pens.basePen import decomposeQuadraticSegment
from fontTools.pens.recordingPen import RecordingPen
from fontTools.ttLib import TTFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

FONT_PATH = os.path.join(ROOT, "tools/fonts/JetBrainsMono-Regular.ttf")
ATLAS_OUT = os.path.join(
    ROOT, "src/main/resources/assets/darkneonui/textures/font/msdf_atlas.png")
METRICS_OUT = os.path.join(
    ROOT, "src/main/resources/assets/darkneonui/font/msdf_metrics.json")
PREVIEW_OUT = os.path.join(ROOT, "tools/msdf_preview.png")

ATLAS_SIZE = 512
CELL = 32          # cell size in atlas pixels
PX_RANGE = 4.0     # SDF range in atlas pixels
SCALE = 21.0       # glyph em pixels inside a cell
CURVE_STEPS = 16   # line segments per quadratic bezier

CHARSET = (
    " !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`"
    "abcdefghijklmnopqrstuvwxyz{|}~"
    "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"
    "абвгдеёжзийклмнопрстуфхцчшщъыьэюя"
    "«»—…°"
)


def flatten_outline(glyph_set, glyph_name, upem):
    """Returns scaled (to px) contours, each a list of (x, y) points."""
    k = SCALE / upem
    pen = RecordingPen()
    glyph_set[glyph_name].draw(pen)
    contours = []
    current = []

    def quadratic(p0, p1, p2):
        for i in range(1, CURVE_STEPS + 1):
            t = i / CURVE_STEPS
            mt = 1.0 - t
            x = mt * mt * p0[0] + 2 * mt * t * p1[0] + t * t * p2[0]
            y = mt * mt * p0[1] + 2 * mt * t * p1[1] + t * t * p2[1]
            current.append((x, y))

    for op, args in pen.value:
        if op == "moveTo":
            current = [(float(args[0][0]) * k, float(args[0][1]) * k)]
        elif op == "lineTo":
            current.append((float(args[0][0]) * k, float(args[0][1]) * k))
        elif op == "qCurveTo":
            pts = [(float(p[0]) * k, float(p[1]) * k) for p in args]
            if len(pts) == 2:
                quadratic(current[-1], pts[0], pts[1])
            else:
                start = current[-1]
                for ctrl, on_curve in decomposeQuadraticSegment(pts):
                    quadratic(start, ctrl, on_curve)
                    start = on_curve
        elif op == "curveTo":
            pts = [(float(p[0]) * k, float(p[1]) * k) for p in args]
            p0 = current[-1]
            p1, p2, p3 = pts
            for i in range(1, CURVE_STEPS + 1):
                t = i / CURVE_STEPS
                mt = 1.0 - t
                x = (mt**3 * p0[0] + 3 * mt * mt * t * p1[0]
                     + 3 * mt * t * t * p2[0] + t**3 * p3[0])
                y = (mt**3 * p0[1] + 3 * mt * mt * t * p1[1]
                     + 3 * mt * t * t * p2[1] + t**3 * p3[1])
                current.append((x, y))
        elif op == "closePath":
            if len(current) >= 3:
                contours.append(current)
            current = []
    if len(current) >= 3:
        contours.append(current)
    return contours


def color_segments(contours):
    """Splits contours into segments and assigns each an RGB channel."""
    segments = []  # (x0, y0, x1, y1, corner_before)
    for contour in contours:
        n = len(contour)
        segs = []
        for i in range(n):
            x0, y0 = contour[i]
            x1, y1 = contour[(i + 1) % n]
            if abs(x1 - x0) > 1e-9 or abs(y1 - y0) > 1e-9:
                segs.append((x0, y0, x1, y1))
        for i in range(len(segs)):
            px0, py0, px1, py1 = segs[i - 1]
            qx0, qy0, qx1, qy1 = segs[i]
            cross = ((px1 - px0) * (qy1 - qy0) - (py1 - py0) * (qx1 - qx0))
            corner = cross > 1e-6
            segments.append((qx0, qy0, qx1, qy1, corner))
    colors = []
    channel = 0
    for (_, _, _, _, corner) in segments:
        if corner:
            channel = (channel + 1) % 3
        colors.append(channel)
    return segments, colors


def glyph_msdf(segments, colors, pad):
    """Renders an MSDF for one glyph cell. Returns (H, W, 3) float in [0,1]."""
    xs = [s[0] for s in segments] + [s[2] for s in segments]
    ys = [s[1] for s in segments] + [s[3] for s in segments]
    min_x, max_x = min(xs), max(xs)
    min_y, max_y = min(ys), max(ys)
    origin_x = min_x - pad
    origin_y = min_y - pad
    w = int(math.ceil(max_x - min_x) + pad * 2)
    h = int(math.ceil(max_y - min_y) + pad * 2)

    px = np.arange(w) + 0.5 + origin_x
    py = np.arange(h) + 0.5 + origin_y
    gx, gy = np.meshgrid(px, py)

    seg_arr = np.array([(s[0], s[1], s[2], s[3]) for s in segments])
    col_arr = np.array(colors, dtype=np.int32)

    global_min = np.full((h, w), 1e30, dtype=np.float64)
    chan_min = [np.full((h, w), 1e30, dtype=np.float64) for _ in range(3)]
    winding = np.zeros((h, w), dtype=np.int64)

    for i in range(len(seg_arr)):
        x0, y0, x1, y1 = seg_arr[i]
        dx, dy = x1 - x0, y1 - y0
        len2 = dx * dx + dy * dy
        t = np.clip(((gx - x0) * dx + (gy - y0) * dy) / len2, 0.0, 1.0)
        cx = x0 + t * dx
        cy = y0 + t * dy
        dist = np.hypot(gx - cx, gy - cy)
        global_min = np.minimum(global_min, dist)
        c = chan_min[col_arr[i]]
        np.minimum(c, dist, out=c)
        swap = (y0 <= gy) & (gy < y1) if dy > 0 else np.zeros_like(gy, dtype=bool)
        swap2 = (y1 <= gy) & (gy < y0) if dy < 0 else np.zeros_like(gy, dtype=bool)
        if dy > 0:
            x_cross = x0 + (gy - y0) * dx / dy
            winding += np.where(swap & (gx < x_cross), 1, 0)
        elif dy < 0:
            x_cross = x0 + (gy - y0) * dx / dy
            winding += np.where(swap2 & (gx < x_cross), -1, 0)

    inside = winding != 0
    global_signed = np.where(inside, -global_min, global_min)

    field = np.zeros((h, w, 3), dtype=np.float64)
    for c in range(3):
        chan_signed = np.where(inside, -chan_min[c], chan_min[c])
        keep = (chan_min[c] < 1e29) & ((np.sign(chan_signed) == np.sign(global_signed))
                                       | (chan_min[c] <= global_min))
        field[:, :, c] = np.where(keep, chan_signed, global_signed)

    norm = 0.5 - np.clip(field / (2.0 * PX_RANGE), -0.5, 0.5)
    return norm, origin_x, origin_y, w, h


def main():
    font = TTFont(FONT_PATH)
    upem = font["head"].unitsPerEm
    glyph_set = font.getGlyphSet()
    cmap = font.getBestCmap()
    hmtx = font["hmtx"]

    cell_px = np.zeros((ATLAS_SIZE, ATLAS_SIZE, 3), dtype=np.float64)
    metrics = {"atlas": ATLAS_SIZE, "cell": CELL, "pxRange": PX_RANGE,
               "scale": SCALE, "pad": int(PX_RANGE + 2), "glyphs": {}}
    per_row = ATLAS_SIZE // CELL

    used = 0
    for ch in CHARSET:
        code = ord(ch)
        if code not in cmap:
            continue
        gname = cmap[code]
        adv, lsb = hmtx[gname]
        contours = flatten_outline(glyph_set, gname, upem)
        if not contours:
            metrics["glyphs"][ch] = {
                "adv": round(adv * SCALE / upem, 3),
                "w": 0, "h": 0, "u": 0, "v": 0, "ox": 0, "oy": 0,
            }
            continue

        segments, colors = color_segments(contours)
        pad = int(PX_RANGE + 2)
        norm, origin_x, origin_y, w, h = glyph_msdf(
            segments, colors, pad)
        if w > CELL or h > CELL:
            print(f"WARN: glyph {ch!r} too big ({w}x{h})")
        cell = np.zeros((CELL, CELL, 3), dtype=np.float64)
        cw, chh = min(w, CELL), min(h, CELL)
        cell[:chh, :cw] = norm[:chh, :cw]

        idx = used
        used += 1
        cx, cy = (idx % per_row) * CELL, (idx // per_row) * CELL
        cell_px[cy:cy + CELL, cx:cx + CELL] = cell

        metrics["glyphs"][ch] = {
            "adv": round(adv * SCALE / upem, 3),
            "w": w, "h": h,
            "u": cx, "v": cy,
            "ox": round(-origin_x, 3),
            "oy": round(-origin_y, 3),
        }

    from PIL import Image
    img = Image.fromarray(
        (np.clip(cell_px, 0, 1) * 255).astype(np.uint8), "RGB")
    os.makedirs(os.path.dirname(ATLAS_OUT), exist_ok=True)
    os.makedirs(os.path.dirname(METRICS_OUT), exist_ok=True)
    img.save(ATLAS_OUT)
    with open(ATLAS_OUT + ".mcmeta", "w") as f:
        json.dump({"texture": {"blur": True, "clamp": True}}, f, indent=2)
    with open(METRICS_OUT, "w", encoding="utf-8") as f:
        json.dump(metrics, f, ensure_ascii=False, indent=1)
    print(f"atlas: {used} glyphs -> {ATLAS_OUT}")

    preview = render_preview(metrics, cell_px, ATLAS_SIZE)
    Image.fromarray(preview).save(PREVIEW_OUT)
    print(f"preview -> {PREVIEW_OUT}")


def render_preview(metrics, atlas_px, atlas_size):
    """Rasterizes text from the MSDF atlas the same way the .fsh does."""
    pad = metrics["pad"]

    def draw(canvas, text, pen_x, y_base, size_px):
        rs = size_px / metrics["scale"]
        glyphs = metrics["glyphs"]
        for ch in text:
            g = glyphs.get(ch)
            if g is None:
                pen_x += 14 * rs
                continue
            before = pen_x
            pen_x += g["adv"] * rs
            if g["w"] == 0:
                continue
            gw = max(1, int(round(g["w"] * rs)))
            gh = max(1, int(round(g["h"] * rs)))
            qx = int(round(before - g["ox"] * rs))
            qy = int(round(y_base - (g["h"] - g["oy"]) * rs))
            ii = (np.arange(gw) + 0.5) / rs - 0.5 + g["u"]
            jj = (np.arange(gh) + 0.5) / rs - 0.5 + g["v"]
            i_ok = (ii >= g["u"]) & (ii < g["u"] + g["w"])
            j_ok = (jj >= g["v"]) & (jj < g["v"] + g["h"])
            si = np.clip(jj.astype(int), 0, atlas_size - 1)
            sj = np.clip(ii.astype(int), 0, atlas_size - 1)
            med = np.median(atlas_px[np.ix_(si, sj)], axis=2)
            spread = 2.0 * metrics["pxRange"] * rs
            alpha = np.clip(0.5 + (med - 0.5) * spread, 0.0, 1.0)
            alpha[~j_ok, :] = 0
            alpha[:, ~i_ok] = 0
            ty0, tx0 = max(qy, 0), max(qx, 0)
            ty1, tx1 = min(qy + gh, canvas.shape[0]), min(qx + gw, canvas.shape[1])
            if ty1 > ty0 and tx1 > tx0:
                sy = slice(ty0 - qy, ty1 - qy)
                sx = slice(tx0 - qx, tx1 - qx)
                region = canvas[ty0:ty1, tx0:tx1]
                canvas[ty0:ty1, tx0:tx1] = np.maximum(region, alpha[sy, sx])
        return pen_x

    canvas = np.zeros((64, 900), dtype=np.float64)
    draw(canvas, "DarkNeon 1.21.11", 8, 24, 24)
    draw(canvas, "Жёёмкий шрифт! MSDF вектор", 8, 52, 30)
    rgb = np.zeros((64, 900, 3), dtype=np.uint8)
    rgb[:, :, 0] = (canvas * 80).astype(np.uint8)
    rgb[:, :, 1] = (canvas * 255).astype(np.uint8)
    rgb[:, :, 2] = (canvas * 220).astype(np.uint8)
    return rgb


if __name__ == "__main__":
    sys.exit(main())
