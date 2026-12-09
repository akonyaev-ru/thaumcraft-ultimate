#!/usr/bin/env python3
"""Generates 6 custom 32-frame animated 64x64 node core strips in rows 7..12 of nodes.png.

Original Thaumcraft 4 rows (0..6 and 31) are preserved untouched.
Row mapping:
  7  -> STORM      (dark storm eye + crackling cyan lightning arcs)
  8  -> TEMPORAL   (arcane golden clockwork dial with rotating gear & hands)
  9  -> ELDRITCH   (blinking violet void eye + orbiting occult rune shards)
  10 -> ALCHEMICAL (teal/magenta transmutation vortex + bubbling seal)
  11 -> VERDANT    (blooming 6-petal emerald lotus + drifting golden pollen)
  12 -> RESONANT   (rotating faceted crystal + expanding harmonic rings)
"""

import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

REPO = Path(__file__).resolve().parent.parent
NODES_PNG = REPO / "src/main/resources/assets/thaumcraft/textures/misc/nodes.png"

FRAME_SIZE = 64
SS = 3  # 3x supersampling -> crisp anti-aliased 64x64 pixel art / painterly glow
S = FRAME_SIZE * SS  # 192
CX = CY = S / 2.0
FRAMES = 32
TAU = math.tau


def downsample(img: Image.Image) -> Image.Image:
    return img.resize((FRAME_SIZE, FRAME_SIZE), Image.Resampling.LANCZOS)


def add_glow(base: Image.Image, glow_layer: Image.Image, radius: float = 5.0) -> Image.Image:
    blurred = glow_layer.filter(ImageFilter.GaussianBlur(radius=radius))
    out = Image.alpha_composite(base, blurred)
    return Image.alpha_composite(out, glow_layer)


def draw_radial_disc(img: Image.Image, r_outer: float, inner_rgba, outer_rgba):
    px = img.load()
    ir, ig, ib, ia = inner_rgba
    or_, og, ob, oa = outer_rgba
    x0 = max(0, int(CX - r_outer - 1))
    x1 = min(S, int(CX + r_outer + 2))
    y0 = max(0, int(CY - r_outer - 1))
    y1 = min(S, int(CY + r_outer + 2))
    for y in range(y0, y1):
        dy = y - CY
        for x in range(x0, x1):
            dx = x - CX
            d = math.hypot(dx, dy)
            if d <= r_outer:
                t = (d / r_outer) ** 1.4
                r = int(ir + (or_ - ir) * t)
                g = int(ig + (og - ig) * t)
                b = int(ib + (ob - ib) * t)
                a = int(ia + (oa - ia) * t)
                px[x, y] = (r, g, b, a)


def render_storm(f: int) -> Image.Image:
    """Row 7: Deep storm-navy eye laced with crackling jagged cyan lightning bolts."""
    base = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    draw_radial_disc(base, 64, (8, 22, 52, 245), (12, 48, 92, 0))
    draw_radial_disc(base, 40, (6, 16, 40, 250), (14, 42, 86, 200))

    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)

    phase = (f / FRAMES) * TAU
    # Outer crackling electric ring
    ring_pts = []
    for i in range(28):
        a = (i / 28.0) * TAU + phase * 0.5
        jitter = math.sin(i * 3.7 + f * 1.9) * 5.5 + math.cos(i * 7.1 - f * 2.3) * 3.0
        r = 46 + jitter
        ring_pts.append((CX + math.cos(a) * r, CY + math.sin(a) * r))
    ring_pts.append(ring_pts[0])
    gd.line(ring_pts, fill=(70, 225, 255, 235), width=5)
    gd.line(ring_pts, fill=(220, 252, 255, 255), width=2)

    # 5 jagged radial lightning bolts snapping outward
    for b in range(5):
        base_angle = (b / 5.0) * TAU + phase + math.sin(f * 0.8 + b * 2.1) * 0.25
        pts = [(CX, CY)]
        for step in range(1, 7):
            frac = step / 6.0
            r = 8 + frac * 72
            jag = math.sin(step * 4.3 + b * 3.1 + f * 2.7) * (10.0 * frac)
            a = base_angle + jag / max(18.0, r)
            pts.append((CX + math.cos(a) * r, CY + math.sin(a) * r))
        gd.line(pts, fill=(45, 200, 255, 230), width=6)
        gd.line(pts, fill=(235, 255, 255, 255), width=2)

    # Bright electric core spark
    r_core = 12 + math.sin(phase * 4) * 3
    gd.ellipse([CX - r_core, CY - r_core, CX + r_core, CY + r_core], fill=(225, 252, 255, 255))

    return downsample(add_glow(base, glow, radius=5.0))


def render_temporal(f: int) -> Image.Image:
    """Row 8: Arcane golden clockwork astrolabe with rotating gear & sweeping hands."""
    base = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    draw_radial_disc(base, 66, (30, 20, 8, 245), (56, 36, 10, 0))
    draw_radial_disc(base, 48, (24, 15, 6, 248), (44, 28, 10, 225))

    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)

    phase = (f / FRAMES) * TAU
    # Outer rotating cog/gear teeth
    teeth = 12
    gear_pts = []
    for i in range(teeth * 2):
        a0 = (i / (teeth * 2.0)) * TAU + phase * 0.5
        a1 = ((i + 0.5) / (teeth * 2.0)) * TAU + phase * 0.5
        r = 62 if i % 2 == 0 else 52
        gear_pts.append((CX + math.cos(a0) * r, CY + math.sin(a0) * r))
        gear_pts.append((CX + math.cos(a1) * r, CY + math.sin(a1) * r))
    gear_pts.append(gear_pts[0])
    gd.line(gear_pts, fill=(255, 204, 72, 245), width=4)

    # Inner clock rim
    gd.ellipse([CX - 46, CY - 46, CX + 46, CY + 46], outline=(255, 222, 115, 255), width=4)
    gd.ellipse([CX - 34, CY - 34, CX + 34, CY + 34], outline=(190, 140, 48, 180), width=2)

    # 12 hour ticks
    for h in range(12):
        a = (h / 12.0) * TAU - math.pi / 2
        r0 = 36 if h % 3 == 0 else 40
        r1 = 45
        w = 4 if h % 3 == 0 else 2
        gd.line(
            [(CX + math.cos(a) * r0, CY + math.sin(a) * r0), (CX + math.cos(a) * r1, CY + math.sin(a) * r1)],
            fill=(255, 232, 150, 250),
            width=w,
        )

    # Minute hand (full 360° sweep in 32 frames) & hour hand (slower counter-harmonic)
    a_min = phase - math.pi / 2
    a_hr = -phase * 0.5 - math.pi / 6
    gd.line([(CX, CY), (CX + math.cos(a_min) * 38, CY + math.sin(a_min) * 38)], fill=(255, 248, 205, 255), width=5)
    gd.line([(CX, CY), (CX + math.cos(a_hr) * 26, CY + math.sin(a_hr) * 26)], fill=(255, 180, 55, 255), width=6)

    # Center jewel pivot
    gd.ellipse([CX - 7, CY - 7, CX + 7, CY + 7], fill=(255, 248, 210, 255))

    return downsample(add_glow(base, glow, radius=4.0))


def render_eldritch(f: int) -> Image.Image:
    """Row 9: Unblinking/pulsing Eldritch Void Eye + 6 orbiting violet rune shards."""
    base = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    draw_radial_disc(base, 72, (16, 4, 30, 245), (30, 6, 54, 0))

    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    phase = (f / FRAMES) * TAU

    # Almond/eye outer contour (blinks/squints slightly)
    eye_h = 34 + math.sin(phase * 2) * 5
    eye_w = 58
    top_pts = []
    bot_pts = []
    for i in range(25):
        t = (i / 24.0) * 2.0 - 1.0  # -1..1
        x = CX + t * eye_w
        y_off = (1.0 - t * t) * eye_h
        top_pts.append((x, CY - y_off))
        bot_pts.append((x, CY + y_off))
    eye_poly = top_pts + list(reversed(bot_pts))

    # Fill eye sclera with dark eldritch violet, then glowing iris, then pitch-black vertical slit pupil
    bd = ImageDraw.Draw(base)
    bd.polygon(eye_poly, fill=(38, 10, 68, 250))

    # Glowing purple-magenta iris
    ir_r = 25 + math.sin(phase * 2) * 2
    gd.ellipse([CX - ir_r, CY - ir_r, CX + ir_r, CY + ir_r], fill=(165, 55, 255, 245))
    gd.ellipse([CX - ir_r * 0.72, CY - ir_r * 0.72, CX + ir_r * 0.72, CY + ir_r * 0.72], fill=(228, 125, 255, 255))

    # Eye outline glow
    gd.line(eye_poly + [eye_poly[0]], fill=(205, 110, 255, 255), width=4)

    # 6 orbiting eldritch diamond rune shards
    for k in range(6):
        a = -phase + (k / 6.0) * TAU
        rx = CX + math.cos(a) * 68
        ry = CY + math.sin(a) * 68
        sz = 7 + math.sin(phase * 2 + k) * 2
        shard = [(rx, ry - sz), (rx + sz * 0.65, ry), (rx, ry + sz), (rx - sz * 0.65, ry)]
        gd.polygon(shard, fill=(215, 130, 255, 240))

    combined = add_glow(base, glow, radius=5.0)
    # Draw pitch-black vertical slit pupil on top so it stays razor-dark!
    cd = ImageDraw.Draw(combined)
    slit_w = 5.5 + math.sin(phase) * 2.0
    slit_h = 22.0
    slit = [(CX, CY - slit_h), (CX + slit_w, CY), (CX, CY + slit_h), (CX - slit_w, CY)]
    cd.polygon(slit, fill=(4, 0, 10, 255))

    return downsample(combined)


def render_alchemical(f: int) -> Image.Image:
    """Row 10: Swirling teal/magenta transmutation vortex + inscribed hexagram + bubbles."""
    base = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    draw_radial_disc(base, 68, (8, 34, 32, 245), (14, 52, 48, 0))
    draw_radial_disc(base, 46, (6, 26, 28, 248), (12, 44, 46, 210))

    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    phase = (f / FRAMES) * TAU

    # 3 swirling spiral vortex arms (alternating teal & magenta)
    for arm in range(3):
        pts = []
        col = (42, 255, 205, 240) if arm != 1 else (230, 90, 255, 235)
        for s in range(28):
            frac = s / 27.0
            r = 6 + frac * 62
            a = phase + (arm / 3.0) * TAU + frac * 3.1
            pts.append((CX + math.cos(a) * r, CY + math.sin(a) * r))
        gd.line(pts, fill=col, width=5)

    # Counter-rotating alchemical transmutation triangles (Star of Alchemy)
    for sign, col in ((1, (90, 255, 225, 220)), (-1, (240, 130, 255, 205))):
        tri = []
        for v in range(3):
            a = sign * phase * 0.5 + (v / 3.0) * TAU + (0 if sign == 1 else math.pi / 3)
            tri.append((CX + math.cos(a) * 44, CY + math.sin(a) * 44))
        tri.append(tri[0])
        gd.line(tri, fill=col, width=3)

    # Bubbling alchemical droplets
    for b in range(6):
        b_phase = ((f / FRAMES) + b / 6.0) % 1.0
        angle = b * 1.15 + phase * 0.3
        r = 16 + b_phase * 54
        bx = CX + math.cos(angle) * r
        by = CY + math.sin(angle) * r
        br = max(2.0, (1.0 - b_phase) * 7.5)
        alpha = int(255 * math.sin(b_phase * math.pi))
        gd.ellipse([bx - br, by - br, bx + br, by + br], outline=(170, 255, 240, alpha), width=2)

    return downsample(add_glow(base, glow, radius=4.5))


def render_verdant(f: int) -> Image.Image:
    """Row 11: Blooming 6-petal emerald lotus mandala + golden pollen motes."""
    base = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    draw_radial_disc(base, 66, (8, 42, 16, 245), (14, 62, 22, 0))

    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    phase = (f / FRAMES) * TAU
    breathe = 1.0 + math.sin(phase) * 0.11

    # 6 outer emerald petals + 6 inner lime petals
    for layer, (count, r_len, r_wid, rot, col_fill, col_edge) in enumerate([
        (6, 62 * breathe, 20, phase * 0.25, (28, 175, 65, 220), (110, 255, 130, 250)),
        (6, 40 * breathe, 14, -phase * 0.25 + math.pi / 6, (85, 235, 100, 230), (210, 255, 165, 255)),
    ]):
        for p in range(count):
            a = rot + (p / count) * TAU
            ca, sa = math.cos(a), math.sin(a)
            pa, qa = -sa, ca
            pts = [
                (CX + ca * 8, CY + sa * 8),
                (CX + ca * (r_len * 0.55) + pa * r_wid, CY + sa * (r_len * 0.55) + qa * r_wid),
                (CX + ca * r_len, CY + sa * r_len),
                (CX + ca * (r_len * 0.55) - pa * r_wid, CY + sa * (r_len * 0.55) - qa * r_wid),
            ]
            gd.polygon(pts, fill=col_fill)
            gd.line(pts + [pts[0]], fill=col_edge, width=3)

    # Golden blooming heart
    hr = 13 + math.sin(phase * 2) * 2
    gd.ellipse([CX - hr, CY - hr, CX + hr, CY + hr], fill=(255, 235, 115, 255))

    # Drifting golden pollen motes
    for m in range(8):
        mp = ((f / FRAMES) + m / 8.0) % 1.0
        a = (m / 8.0) * TAU + mp * 0.7
        r = 24 + mp * 52
        mx = CX + math.cos(a) * r
        my = CY + math.sin(a) * r
        al = int(255 * math.sin(mp * math.pi))
        gd.ellipse([mx - 3.5, my - 3.5, mx + 3.5, my + 3.5], fill=(255, 245, 145, al))

    return downsample(add_glow(base, glow, radius=4.0))


def render_resonant(f: int) -> Image.Image:
    """Row 12: Rotating faceted harmonic crystal + 2 expanding concentric resonance waves."""
    base = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    draw_radial_disc(base, 64, (14, 24, 48, 242), (20, 38, 72, 0))

    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    phase = (f / FRAMES) * TAU

    # 2 expanding harmonic shockwave rings (seamless loop every 16 frames)
    for w_idx in range(2):
        wp = ((f / (FRAMES / 2.0)) + w_idx * 0.5) % 1.0
        r = 20 + wp * 58
        al = int(245 * math.sin(wp * math.pi))
        col = (115, 225, 255, al) if w_idx == 0 else (255, 226, 130, al)
        gd.ellipse([CX - r, CY - r, CX + r, CY + r], outline=col, width=4)

    # Rotating faceted 3D-like octahedron crystal in the center
    spin = phase
    top = (CX, CY - 38)
    bot = (CX, CY + 38)
    # 4 equatorial vertices projected in 3D
    eq = []
    for k in range(4):
        a = spin + k * (math.pi / 2)
        ex = CX + math.cos(a) * 26
        ey = CY + math.sin(a) * 8
        eq.append((ex, ey, math.sin(a)))

    # Draw back-to-front facets with sky-blue / gold harmonic shading
    for k in range(4):
        v0 = eq[k]
        v1 = eq[(k + 1) % 4]
        depth = (v0[2] + v1[2]) * 0.5
        if depth >= -0.15:
            shade = 0.65 + 0.35 * max(0.0, depth)
            c_top = (int(120 * shade + 70), int(215 * shade + 40), 255, 235)
            c_bot = (int(230 * shade + 25), int(195 * shade + 35), int(115 * shade + 30), 235)
            gd.polygon([top, (v0[0], v0[1]), (v1[0], v1[1])], fill=c_top)
            gd.polygon([bot, (v0[0], v0[1]), (v1[0], v1[1])], fill=c_bot)
            gd.line([top, (v0[0], v0[1]), bot], fill=(240, 252, 255, 255), width=3)
            gd.line([(v0[0], v0[1]), (v1[0], v1[1])], fill=(255, 246, 200, 255), width=3)

    return downsample(add_glow(base, glow, radius=4.0))


def main():
    sheet = Image.open(NODES_PNG).convert("RGBA")
    assert sheet.size == (2048, 2048), f"Unexpected nodes.png size: {sheet.size}"

    generators = {
        7: render_storm,
        8: render_temporal,
        9: render_eldritch,
        10: render_alchemical,
        11: render_verdant,
        12: render_resonant,
    }

    for row, fn in generators.items():
        for frame in range(FRAMES):
            sprite = fn(frame)
            sheet.paste(sprite, (frame * FRAME_SIZE, row * FRAME_SIZE))
        print(f"Generated row {row} ({fn.__name__}) — {FRAMES} frames")

    sheet.save(NODES_PNG)
    print(f"Updated {NODES_PNG}")


if __name__ == "__main__":
    main()
