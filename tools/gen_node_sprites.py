#!/usr/bin/env python3
"""Generates 6 modernized 32-frame 64x64 node strips in rows 7..12 of nodes.png
directly by compositing, re-hueing, and enhancing the original Thaumcraft 4 strips (rows 0..6)
and lightningringv.png so all 12 node types share the exact same painterly ethereal style.

Original rows 0..6 and 31 are preserved untouched.
Row mapping:
  7  -> STORM      (indigo storm core + cyan UNSTABLE sparks + real lightningringv arcs)
  8  -> TEMPORAL   (amber-bronze smoky core + dual counter-flowing golden PURE ripples)
  9  -> ELDRITCH   (elongated DARK void rift + violet-crimson corona + reverse HUNGRY mist)
  10 -> ALCHEMICAL (swirling teal/violet dual-phase TAINTED orb + HUNGRY eddy + motes)
  11 -> VERDANT    (forest-emerald core + blooming lime PURE rings + golden UNSTABLE pollen)
  12 -> RESONANT   (astral core + alternating cyan/gold PURE harmonic rings + NORMAL star)
"""

import math
from pathlib import Path
from PIL import Image, ImageChops, ImageFilter

REPO = Path(__file__).resolve().parent.parent
NODES_PNG = REPO / "src/main/resources/assets/thaumcraft/textures/misc/nodes.png"
RING_PNG = REPO / "src/main/resources/assets/thaumcraft/textures/item/lightningringv.png"

S = 64
FRAMES = 32


def crop_strip(sheet: Image.Image, row: int, frame: int) -> Image.Image:
    f = frame % FRAMES
    return sheet.crop((f * S, row * S, (f + 1) * S, (row + 1) * S)).convert("RGBA")


def crop_ring(ring_sheet: Image.Image, frame: int) -> Image.Image:
    f = frame % 16
    return ring_sheet.crop((f * 256, 0, (f + 1) * 256, 256)).convert("RGBA")


def colorize_luma(sprite: Image.Image, rgb, alpha_scale: float = 1.0, gamma: float = 1.0) -> Image.Image:
    """Re-tints a grayscale/colored original TC4 sprite smoothly by luminance while preserving soft alpha."""
    tr, tg, tb = rgb
    src = sprite.load()
    out = Image.new("RGBA", sprite.size, (0, 0, 0, 0))
    dst = out.load()
    w, h = sprite.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = src[x, y]
            if a == 0:
                continue
            luma = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            if gamma != 1.0:
                luma = luma ** gamma
            # Preserve bright white highlights naturally when luma is near 1.0
            hi = max(0.0, (luma - 0.72) / 0.28)
            nr = min(255, int((tr * luma) * (1.0 - hi * 0.45) + 255 * (hi * 0.45)))
            ng = min(255, int((tg * luma) * (1.0 - hi * 0.45) + 255 * (hi * 0.45)))
            nb = min(255, int((tb * luma) * (1.0 - hi * 0.45) + 255 * (hi * 0.45)))
            na = min(255, int(a * alpha_scale))
            dst[x, y] = (nr, ng, nb, na)
    return out


def additive_over(base: Image.Image, layer: Image.Image) -> Image.Image:
    """Composites glowing layer additively onto RGBA sprite, updating alpha smoothly."""
    b_px = base.load()
    l_px = layer.load()
    out = Image.new("RGBA", base.size, (0, 0, 0, 0))
    o_px = out.load()
    w, h = base.size
    for y in range(h):
        for x in range(w):
            br, bg, bb, ba = b_px[x, y]
            lr, lg, lb, la = l_px[x, y]
            if la == 0:
                o_px[x, y] = (br, bg, bb, ba)
                continue
            lf = la / 255.0
            bf = ba / 255.0
            na = min(1.0, bf + lf * (1.0 - bf * 0.35))
            if na <= 0:
                continue
            # Premultiplied additive glow
            nr = min(255, int((br * bf + lr * lf) / max(0.001, na)))
            ng = min(255, int((bg * bf + lg * lf) / max(0.001, na)))
            nb = min(255, int((bb * bf + lb * lf) / max(0.001, na)))
            o_px[x, y] = (nr, ng, nb, int(na * 255))
    return out


def soft_disc(radius: float, inner_rgba, outer_rgba, stretch_x: float = 1.0, stretch_y: float = 1.0) -> Image.Image:
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    px = img.load()
    cx = cy = S / 2.0
    ir, ig, ib, ia = inner_rgba
    or_, og, ob, oa = outer_rgba
    for y in range(S):
        dy = (y - cy) / stretch_y
        for x in range(S):
            dx = (x - cx) / stretch_x
            d = math.hypot(dx, dy)
            if d < radius:
                t = (d / radius) ** 1.6
                px[x, y] = (
                    int(ir + (or_ - ir) * t),
                    int(ig + (og - ig) * t),
                    int(ib + (ob - ib) * t),
                    int(ia + (oa - ia) * t),
                )
    return img


def scale_center(img: Image.Image, factor: float, angle: float = 0.0) -> Image.Image:
    ns = max(4, int(round(S * factor)))
    resized = img.resize((ns, ns), Image.Resampling.BICUBIC)
    if angle != 0.0:
        resized = resized.rotate(angle, resample=Image.Resampling.BICUBIC, expand=True)
    canvas = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    ox = (S - resized.width) // 2
    oy = (S - resized.height) // 2
    canvas.alpha_composite(resized, (ox, oy))
    return canvas


def build_storm(sheet: Image.Image, ring_sheet: Image.Image, f: int) -> Image.Image:
    # Dark stormy core (soft feathered, like DARK's contrast)
    out = soft_disc(20, (8, 22, 48, 235), (14, 46, 88, 0))
    # Original HUNGRY turbulent cloud ring tinted deep storm-cyan
    hungry = colorize_luma(crop_strip(sheet, 3, f), (55, 195, 255), alpha_scale=0.65)
    hungry = scale_center(hungry, 0.88, angle=f * (360.0 / FRAMES))
    out = additive_over(out, hungry)
    # Original lightningringv.png scaled cleanly inside the node
    ring = crop_ring(ring_sheet, f // 2).resize((S, S), Image.Resampling.BICUBIC)
    ring = colorize_luma(ring, (110, 238, 255), alpha_scale=0.95)
    out = additive_over(out, ring)
    # Original UNSTABLE crackling spark core on top
    unstable = colorize_luma(crop_strip(sheet, 6, f), (185, 248, 255), alpha_scale=0.95)
    out = additive_over(out, unstable)
    return out


def build_temporal(sheet: Image.Image, _ring: Image.Image, f: int) -> Image.Image:
    # Warm smoky amber-bronze orb derived from TAINTED
    out = soft_disc(21, (36, 22, 6, 230), (64, 38, 8, 0))
    smoke = colorize_luma(crop_strip(sheet, 5, f), (175, 115, 28), alpha_scale=0.68, gamma=1.1)
    smoke = scale_center(smoke, 0.92)
    out = Image.alpha_composite(out, smoke)
    # Two counter-rotating PURE feathered ripples in antique gold (offset by 16 frames -> endless chrono-pulse)
    p1 = colorize_luma(crop_strip(sheet, 4, f), (255, 212, 92), alpha_scale=0.92)
    p1 = scale_center(p1, 0.96, angle=f * (180.0 / FRAMES))
    p2 = colorize_luma(crop_strip(sheet, 4, (FRAMES - f) % FRAMES), (255, 168, 52), alpha_scale=0.70)
    p2 = scale_center(p2, 0.72, angle=-f * (180.0 / FRAMES))
    out = additive_over(out, p1)
    out = additive_over(out, p2)
    # Crisp bright NORMAL core spark
    core = colorize_luma(crop_strip(sheet, 1, f), (255, 242, 185), alpha_scale=0.95)
    out = additive_over(out, core)
    return out


def build_eldritch(sheet: Image.Image, _ring: Image.Image, f: int) -> Image.Image:
    # Evolved DARK node: spiky abyssal corona shifted toward crimson-violet + subtle swirling HUNGRY haze
    dark = crop_strip(sheet, 2, f)
    corona = colorize_luma(dark, (178, 52, 255), alpha_scale=1.0, gamma=0.9)
    corona = scale_center(corona, 1.12, angle=-f * (90.0 / FRAMES))
    out = soft_disc(24, (22, 4, 36, 200), (42, 6, 68, 0))
    out = Image.alpha_composite(out, corona)
    # Subtle outer abyssal mist from HUNGRY rotating backwards
    mist = colorize_luma(crop_strip(sheet, 3, (FRAMES - f) % FRAMES), (140, 32, 215), alpha_scale=0.45)
    mist = scale_center(mist, 1.05, angle=-f * (180.0 / FRAMES))
    out = additive_over(out, mist)
    # Organic vertical void rift in the center (soft feathered, subtly breathing — matches DARK's black hole)
    pulse = 1.0 + math.sin((f / FRAMES) * math.tau) * 0.14
    rift_glow = soft_disc(13.5, (230, 95, 255, 220), (120, 20, 210, 0), stretch_x=0.68 * pulse, stretch_y=1.18)
    out = additive_over(out, rift_glow)
    rift = soft_disc(10.5, (4, 0, 10, 255), (12, 0, 24, 0), stretch_x=0.48 * pulse, stretch_y=1.08)
    out = Image.alpha_composite(out, rift)
    return out


def build_alchemical(sheet: Image.Image, _ring: Image.Image, f: int) -> Image.Image:
    # Alchemical cousin of TAINTED: dual swirling transmutation clouds (emerald-teal + magenta)
    out = soft_disc(22, (6, 30, 30, 225), (12, 48, 46, 0))
    t1 = colorize_luma(crop_strip(sheet, 5, f), (38, 245, 198), alpha_scale=0.90)
    t1 = scale_center(t1, 1.02, angle=f * (180.0 / FRAMES))
    t2 = colorize_luma(crop_strip(sheet, 5, (f + 16) % FRAMES), (218, 72, 255), alpha_scale=0.68)
    t2 = scale_center(t2, 0.84, angle=-f * (180.0 / FRAMES))
    out = Image.alpha_composite(out, t1)
    out = additive_over(out, t2)
    # Swirling transmutation eddy from HUNGRY + fine sparks from UNSTABLE
    eddy = colorize_luma(crop_strip(sheet, 3, f), (95, 255, 220), alpha_scale=0.50)
    eddy = scale_center(eddy, 0.82, angle=f * (360.0 / FRAMES))
    out = additive_over(out, eddy)
    sparks = colorize_luma(crop_strip(sheet, 6, (f + 8) % FRAMES), (190, 255, 245), alpha_scale=0.75)
    out = additive_over(out, sparks)
    return out


def build_verdant(sheet: Image.Image, _ring: Image.Image, f: int) -> Image.Image:
    # Living botanical twin of PURE: deep moss-green core + blooming emerald PURE rings + golden pollen motes
    out = soft_disc(20, (8, 36, 14, 225), (16, 58, 22, 0))
    aura = colorize_luma(crop_strip(sheet, 0, f), (38, 198, 68), alpha_scale=0.55)
    aura = scale_center(aura, 0.72)
    out = Image.alpha_composite(out, aura)
    # Feathered PURE petals blooming in bright spring-lime
    pure = colorize_luma(crop_strip(sheet, 4, f), (112, 255, 118), alpha_scale=0.95)
    pure = scale_center(pure, 1.0, angle=f * (90.0 / FRAMES))
    out = additive_over(out, pure)
    # Warm golden pollen motes from UNSTABLE
    pollen = colorize_luma(crop_strip(sheet, 6, f), (255, 234, 118), alpha_scale=0.88)
    out = additive_over(out, pollen)
    return out


def build_resonant(sheet: Image.Image, _ring: Image.Image, f: int) -> Image.Image:
    # Harmonic astral cousin of NORMAL + PURE: alternating sky-blue and pale-gold resonance waves
    out = soft_disc(20, (12, 24, 48, 220), (18, 40, 76, 0))
    w1 = colorize_luma(crop_strip(sheet, 4, f), (98, 226, 255), alpha_scale=0.92)
    w2 = colorize_luma(crop_strip(sheet, 4, (f + 16) % FRAMES), (255, 226, 138), alpha_scale=0.82)
    w2 = scale_center(w2, 0.86)
    out = additive_over(out, w1)
    out = additive_over(out, w2)
    # Crisp luminous NORMAL star heart with subtle breathing aura
    star = colorize_luma(crop_strip(sheet, 1, f), (232, 248, 255), alpha_scale=1.0)
    star = scale_center(star, 1.15)
    out = additive_over(out, star)
    return out


def main():
    sheet = Image.open(NODES_PNG).convert("RGBA")
    ring_sheet = Image.open(RING_PNG).convert("RGBA")
    assert sheet.size == (2048, 2048), f"Unexpected nodes.png size: {sheet.size}"

    # Read from an immutable snapshot of original rows 0..6
    source = sheet.copy()

    builders = {
        7: build_storm,
        8: build_temporal,
        9: build_eldritch,
        10: build_alchemical,
        11: build_verdant,
        12: build_resonant,
    }

    for row, fn in builders.items():
        for frame in range(FRAMES):
            sprite = fn(source, ring_sheet, frame)
            sheet.paste(sprite, (frame * S, row * S))
        print(f"Generated row {row} ({fn.__name__}) — {FRAMES} frames")

    sheet.save(NODES_PNG)
    print(f"Updated {NODES_PNG}")


if __name__ == "__main__":
    main()
