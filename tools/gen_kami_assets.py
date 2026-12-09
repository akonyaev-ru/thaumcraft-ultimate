#!/usr/bin/env python3
"""Generates Wave 2 (Thaumic Tinkerer: KAMI / Ichor + Osmotic Enchanter) textures
in native Thaumcraft 4 pixel style, deriving tool/armor/wand UVs directly from TC4 assets.
"""

from pathlib import Path
from PIL import Image, ImageDraw

REPO = Path(__file__).resolve().parent.parent
TEX = REPO / "src/main/resources/assets/thaumcraft/textures"
ITEM = TEX / "item"
MODEL = TEX / "model"
BLOCK = TEX / "block"


def recolor(src_path: Path, dst_path: Path, dark_rgb, mid_rgb, light_rgb, crop_first_frame: bool = False):
    im = Image.open(src_path).convert("RGBA")
    if crop_first_frame and im.height > im.width:
        im = im.crop((0, 0, im.width, im.width))
    w, h = im.size
    src = im.load()
    lumas = []
    for y in range(h):
        for x in range(w):
            r, g, b, a = src[x, y]
            if a > 10:
                lumas.append((0.299 * r + 0.587 * g + 0.114 * b) / 255.0)
    lo = min(lumas) if lumas else 0.0
    hi = max(lumas) if lumas else 1.0
    span = max(0.05, hi - lo)

    out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    dst = out.load()
    for y in range(h):
        for x in range(w):
            r, g, b, a = src[x, y]
            if a == 0:
                continue
            luma = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            t = max(0.0, min(1.0, (luma - lo) / span))
            if t < 0.5:
                u = t * 2.0
                nr = int(dark_rgb[0] + (mid_rgb[0] - dark_rgb[0]) * u)
                ng = int(dark_rgb[1] + (mid_rgb[1] - dark_rgb[1]) * u)
                nb = int(dark_rgb[2] + (mid_rgb[2] - dark_rgb[2]) * u)
            else:
                u = (t - 0.5) * 2.0
                nr = int(mid_rgb[0] + (light_rgb[0] - mid_rgb[0]) * u)
                ng = int(mid_rgb[1] + (light_rgb[1] - mid_rgb[1]) * u)
                nb = int(mid_rgb[2] + (light_rgb[2] - mid_rgb[2]) * u)
            dst[x, y] = (nr, ng, nb, a)
    out.save(dst_path)


def make_ichor_gem(dst: Path):
    """16x16 radiant golden-amber divine ichor droplet/gem."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    shape = [
        "................",
        ".......yy.......",
        "......yWWy......",
        ".....yWGGWy.....",
        "....yWGGGGWy....",
        "....yGWWWWGy....",
        "...yGGWWWWGGy...",
        "...yGGWWWWGGy...",
        "...yGGGGGGGGy...",
        "...oGGGGGGGGy...",
        "....oGGGGGGy....",
        "....ooGGGGoo....",
        ".....ooGGoo.....",
        "......oooo......",
        "................",
        "................",
    ]
    pal = {
        "W": (255, 255, 225, 255),
        "y": (255, 215, 72, 255),
        "G": (255, 168, 28, 255),
        "o": (175, 82, 14, 255),
    }
    for y, row in enumerate(shape):
        for x, ch in enumerate(row):
            if ch in pal:
                px[x, y] = pal[ch]
    im.save(dst)


def make_osmotic_textures():
    """16x16 obsidian-gold-violet arcane enchanter block faces."""
    # Bottom: carved dark obsidian
    bot = Image.new("RGBA", (16, 16), (18, 14, 28, 255))
    bd = ImageDraw.Draw(bot)
    bd.rectangle([0, 0, 15, 15], outline=(42, 32, 62, 255))
    bd.rectangle([2, 2, 13, 13], outline=(28, 22, 44, 255))
    bot.save(BLOCK / "osmotic_enchanter_bottom.png")

    # Side: obsidian pedestal with golden rim & glowing violet runes
    side = Image.new("RGBA", (16, 16), (22, 16, 36, 255))
    sd = ImageDraw.Draw(side)
    sd.rectangle([0, 0, 15, 15], outline=(48, 36, 72, 255))
    # Golden upper trim & crimson velvet band
    sd.rectangle([0, 0, 15, 2], fill=(218, 168, 48, 255))
    sd.rectangle([1, 3, 14, 5], fill=(138, 22, 44, 255))
    sd.line([(1, 3), (14, 3)], fill=(255, 215, 92, 255))
    # Glowing arcane runes along the lower obsidian body
    for rx in (3, 7, 11):
        sd.rectangle([rx, 8, rx + 1, 12], fill=(172, 82, 255, 255))
        sd.point((rx, 9), fill=(242, 200, 255, 255))
    side.save(BLOCK / "osmotic_enchanter_side.png")

    # Top: crimson-obsidian altar cloth with golden border & radiant arcane star
    top = Image.new("RGBA", (16, 16), (26, 18, 42, 255))
    td = ImageDraw.Draw(top)
    td.rectangle([0, 0, 15, 15], outline=(228, 178, 56, 255))
    td.rectangle([2, 2, 13, 13], fill=(122, 18, 38, 255), outline=(255, 218, 95, 255))
    # Glowing osmotic sigil in center
    td.line([(7, 4), (7, 11)], fill=(120, 238, 255, 255))
    td.line([(8, 4), (8, 11)], fill=(120, 238, 255, 255))
    td.line([(4, 7), (11, 7)], fill=(120, 238, 255, 255))
    td.line([(4, 8), (11, 8)], fill=(120, 238, 255, 255))
    td.rectangle([6, 6, 9, 9], fill=(255, 248, 195, 255))
    top.save(BLOCK / "osmotic_enchanter_top.png")


def main():
    # 1. Ichor core materials
    make_ichor_gem(ITEM / "ichor.png")
    recolor(ITEM / "cloth.png", ITEM / "ichor_cloth.png", (72, 14, 24), (195, 42, 52), (255, 218, 92))
    recolor(ITEM / "thaumiumingot.png", ITEM / "ichor_ingot.png", (78, 18, 16), (218, 96, 28), (255, 238, 132))

    # 2. Ichor wand caps & rods (crimson-gold KAMI palette)
    recolor(ITEM / "wand_cap_thaumium.png", ITEM / "wand_cap_ultimate_ichor.png", (88, 16, 16), (225, 118, 28), (255, 245, 162), crop_first_frame=True)
    recolor(ITEM / "wand_cap_thaumium_inert.png", ITEM / "wand_cap_ultimate_ichor_inert.png", (58, 22, 22), (138, 66, 36), (204, 152, 92), crop_first_frame=True)
    recolor(MODEL / "wand_cap_thaumium.png", MODEL / "wand_cap_ultimate_ichor.png", (88, 16, 16), (225, 118, 28), (255, 245, 162))

    recolor(ITEM / "wand_rod_silverwood.png", ITEM / "wand_rod_ultimate_ichor.png", (62, 10, 18), (195, 36, 42), (255, 222, 102))
    recolor(ITEM / "staff_rod_silverwood.png", ITEM / "staff_rod_ultimate_ichor.png", (62, 10, 18), (195, 36, 42), (255, 222, 102))
    recolor(MODEL / "wand_rod_silverwood.png", MODEL / "wand_rod_ultimate_ichor.png", (62, 10, 18), (195, 36, 42), (255, 222, 102))

    # 3. 4 Awakened Ichorium Tools (over native TC4 elemental tool pixel art)
    ichor_tool_pal = ((68, 12, 16), (215, 78, 26), (255, 238, 126))
    recolor(ITEM / "elementalpick.png", ITEM / "awakened_ichor_pickaxe.png", *ichor_tool_pal)
    recolor(ITEM / "elementalshovel.png", ITEM / "awakened_ichor_shovel.png", *ichor_tool_pal)
    recolor(ITEM / "elementalaxe.png", ITEM / "awakened_ichor_axe.png", *ichor_tool_pal)
    recolor(ITEM / "elementalsword.png", ITEM / "awakened_ichor_sword.png", *ichor_tool_pal)

    # 4. 4 KAMI Armor icons + 3D humanoid armor layers (legendary crimson-gold KAMI robes)
    kami_armor_pal = ((58, 10, 20), (186, 34, 48), (255, 218, 96))
    recolor(ITEM / "thaumiumhelm.png", ITEM / "ichor_helmet.png", *kami_armor_pal)
    recolor(ITEM / "thaumiumchest.png", ITEM / "ichor_chestplate.png", *kami_armor_pal)
    recolor(ITEM / "thaumiumlegs.png", ITEM / "ichor_leggings.png", *kami_armor_pal)
    recolor(ITEM / "thaumiumboots.png", ITEM / "ichor_boots.png", *kami_armor_pal)
    recolor(MODEL / "thaumium_1.png", MODEL / "ichor_1.png", *kami_armor_pal)
    recolor(MODEL / "thaumium_2.png", MODEL / "ichor_2.png", *kami_armor_pal)

    # 5. Osmotic Enchanter block textures
    make_osmotic_textures()
    print("Generated all Wave 2 (KAMI / Ichor + Osmotic Enchanter) textures successfully!")


if __name__ == "__main__":
    main()
