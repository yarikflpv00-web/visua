#!/usr/bin/env python3
"""Generate DarkNeon UI textures for the Fabric mod.

Reads vanilla 1.21.11 GUI textures from tools/vanilla_ref (used as pixel
masks / alpha sources) and writes themed overrides into
src/main/resources/assets/minecraft/textures/gui/.
"""
import math
import os
import random
import shutil

from PIL import Image, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
REF = os.path.join(ROOT, "tools", "vanilla_ref")
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "minecraft", "textures", "gui")

DARK = (8, 11, 20)
PANEL_TOP = (14, 19, 34)
PANEL_BOT = (9, 12, 22)
CYAN = (0, 240, 255)
MAGENTA = (255, 46, 196)
AMBER = (255, 210, 90)
EDGE = (70, 76, 100)


def lerp(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(len(a)))


def lerp3(a, b, t):
    return (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t)


def load_ref(rel):
    return Image.open(os.path.join(REF, rel)).convert("RGBA")


def save(img, rel):
    path = os.path.join(OUT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("wrote", rel, img.size)


def copy_vanilla_mcmeta(rel):
    src = os.path.join(REF, rel + ".mcmeta")
    if os.path.exists(src):
        dst = os.path.join(OUT, rel + ".mcmeta")
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copy(src, dst)
        print("wrote", rel + ".mcmeta")


def lum_map(img, dark, light, gamma=1.0, white_shift=0.0, alpha_mul=1.0):
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            l = ((r / 255.0 + g / 255.0 + b / 255.0) / 3.0) ** gamma
            c = lerp(dark, light, l)
            if white_shift > 0:
                c = tuple(round(v + (255 - v) * white_shift) for v in c)
            px[x, y] = (c[0], c[1], c[2], min(255, round(a * alpha_mul)))
    return out


def gradient_bar(img, c1, c2):
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            l = (r / 255.0 + g / 255.0 + b / 255.0) / 3.0
            hue = lerp3(c1, c2, x / max(1, out.width - 1))
            k = 0.55 + 0.45 * l
            px[x, y] = (round(hue[0] * k), round(hue[1] * k), round(hue[2] * k), a)
    return out


def vgrad_fill(img, top, bottom):
    px = img.load()
    for y in range(img.height):
        c = lerp(top, bottom, y / max(1, img.height - 1))
        for x in range(img.width):
            px[x, y] = (c[0], c[1], c[2], px[x, y][3])


def rect_border(px, w, h, color):
    for x in range(w):
        px[x, 0] = color
        px[x, h - 1] = color
    for y in range(h):
        px[0, y] = color
        px[w - 1, y] = color


def cut_corners(px, w, h):
    for cx, cy in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        px[cx, cy] = (0, 0, 0, 0)


def panel(w, h, top, bottom, border, highlight=None):
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = img.load()
    for y in range(h):
        c = lerp(top, bottom, y / max(1, h - 1))
        for x in range(w):
            px[x, y] = (c[0], c[1], c[2], 235)
    if highlight:
        for x in range(1, w - 1):
            r, g, b, a = px[x, 1]
            px[x, 1] = (highlight[0], highlight[1], highlight[2], highlight[3])
    rect_border(px, w, h, border)
    cut_corners(px, w, h)
    return img


def border_gradient(px, w, h, c1, c2, a=255):
    for x in range(w):
        c = lerp(c1, c2, x / max(1, w - 1))
        px[x, 0] = (c[0], c[1], c[2], a)
        px[x, h - 1] = (c[0], c[1], c[2], a)
    for y in range(h):
        px[0, y] = (c1[0], c1[1], c1[2], a)
        px[w - 1, y] = (c2[0], c2[1], c2[2], a)


def gen_buttons():
    save(panel(200, 20, PANEL_TOP, PANEL_BOT, (*CYAN, 150), (0, 240, 255, 40)), "sprites/widget/button.png")
    copy_vanilla_mcmeta("sprites/widget/button.png")

    img = panel(200, 20, (17, 25, 46), (10, 14, 28), (*CYAN, 255))
    px = img.load()
    for x in range(1, 199):
        c = lerp(CYAN, MAGENTA, x / 199.0)
        px[x, 1] = (c[0], c[1], c[2], 90)
        px[x, 2] = (c[0], c[1], c[2], 45)
    save(img, "sprites/widget/button_highlighted.png")
    copy_vanilla_mcmeta("sprites/widget/button_highlighted.png")

    save(panel(200, 20, (12, 15, 23), (9, 11, 17), (*EDGE, 170)), "sprites/widget/button_disabled.png")
    copy_vanilla_mcmeta("sprites/widget/button_disabled.png")


def gen_sliders():
    save(panel(200, 20, (10, 13, 24), (7, 9, 16), (*CYAN, 90)), "sprites/widget/slider.png")
    copy_vanilla_mcmeta("sprites/widget/slider.png")
    img = panel(200, 20, (12, 16, 30), (8, 11, 20), (*CYAN, 230))
    px = img.load()
    for x in range(1, 199):
        px[x, 1] = (0, 240, 255, 70)
    save(img, "sprites/widget/slider_highlighted.png")
    copy_vanilla_mcmeta("sprites/widget/slider_highlighted.png")

    for name, top, bot, edge in (
        ("slider_handle", (170, 255, 255), (0, 170, 200), (0, 110, 130)),
        ("slider_handle_highlighted", (225, 255, 255), (110, 225, 255), (0, 150, 180)),
    ):
        img = Image.new("RGBA", (8, 20), (0, 0, 0, 0))
        px = img.load()
        for y in range(20):
            c = lerp(top, bot, y / 19.0)
            for x in range(1, 7):
                px[x, y] = (c[0], c[1], c[2], 255)
        for y in range(20):
            c = lerp(edge, tuple(round(v * 0.7) for v in edge), y / 19.0)
            px[0, y] = (c[0], c[1], c[2], 255)
            px[7, y] = (c[0], c[1], c[2], 255)
        for x in range(8):
            c = lerp(top, (255, 255, 255), 0.5)
            px[x, 0] = (c[0], c[1], c[2], 255)
        cut_corners(px, 8, 20)
        save(img, "sprites/widget/%s.png" % name)
        copy_vanilla_mcmeta("sprites/widget/%s.png" % name)


def gen_text_fields():
    tf = Image.new("RGBA", (200, 20), (5, 7, 12, 235))
    px = tf.load()
    rect_border(px, 200, 20, (96, 104, 132, 255))
    cut_corners(px, 200, 20)
    save(tf, "sprites/widget/text_field.png")
    copy_vanilla_mcmeta("sprites/widget/text_field.png")

    tfh = tf.copy()
    px = tfh.load()
    rect_border(px, 200, 20, (0, 240, 255, 230))
    for x in range(1, 199):
        px[x, 1] = (0, 240, 255, 40)
    cut_corners(px, 200, 20)
    save(tfh, "sprites/widget/text_field_highlighted.png")
    copy_vanilla_mcmeta("sprites/widget/text_field_highlighted.png")


def gen_checkboxes():
    vanilla = load_ref("sprites/widget/checkbox.png")
    xs = [x for x in range(vanilla.width) for y in range(vanilla.height) if vanilla.getpixel((x, y))[3] > 0]
    ys = [y for y in range(vanilla.height) for x in range(vanilla.width) if vanilla.getpixel((x, y))[3] > 0]
    bx0, bx1, by0, by1 = min(xs), max(xs), min(ys), max(ys)
    bw, bh = bx1 - bx0 + 1, by1 - by0 + 1

    def box(border, fill, bright):
        img = Image.new("RGBA", (20, 20), (0, 0, 0, 0))
        px = img.load()
        for y in range(by0, by1 + 1):
            for x in range(bx0, bx1 + 1):
                c = lerp(fill, tuple(round(v * 1.35) for v in fill), (y - by0) / max(1, bh - 1) * bright)
                px[x, y] = (c[0], c[1], c[2], 235)
        rect_border = None
        for x in range(bx0, bx1 + 1):
            px[x, by0] = border
            px[x, by1] = border
        for y in range(by0, by1 + 1):
            px[bx0, y] = border
            px[bx1, y] = border
        return img, px

    for name, border, selected in (
        ("checkbox", (0, 240, 255, 150), False),
        ("checkbox_highlighted", (0, 240, 255, 255), False),
        ("checkbox_selected", (0, 240, 255, 180), True),
        ("checkbox_selected_highlighted", (120, 255, 255, 255), True),
    ):
        img, px = box(border, (10, 14, 26), 0.3)
        if selected:
            pts = []
            x0, y0 = bx0 + bw // 4, by0 + int(bh * 0.55)
            x1, y1 = bx0 + int(bw * 0.45), by0 + int(bh * 0.78)
            x2, y2 = bx0 + int(bw * 0.78), by0 + int(bh * 0.22)
            for seg in ((x0, y0, x1, y1), (x1, y1, x2, y2)):
                steps = max(abs(seg[2] - seg[0]), abs(seg[3] - seg[1])) * 2
                for i in range(steps + 1):
                    t = i / max(1, steps)
                    pts.append((round(seg[0] + (seg[2] - seg[0]) * t), round(seg[1] + (seg[3] - seg[1]) * t)))
            for i, (x, y) in enumerate(pts):
                c = lerp(CYAN, MAGENTA, i / max(1, len(pts) - 1))
                px[x, y] = (c[0], c[1], c[2], 255)
                if y + 1 <= by1:
                    px[x, y + 1] = (c[0], c[1], c[2], 200)
        save(img, "sprites/widget/%s.png" % name)


def gen_scroller():
    img = Image.new("RGBA", (6, 32), (0, 0, 0, 0))
    px = img.load()
    for y in range(1, 31):
        c = lerp((0, 200, 230), (0, 120, 150), (y - 1) / 29.0)
        for x in range(1, 5):
            px[x, y] = (c[0], c[1], c[2], 255)
    for y in range(32):
        px[0, y] = (0, 110, 130, 255)
        px[5, y] = (0, 110, 130, 255)
    for x in range(6):
        px[x, 0] = (0, 160, 185, 255)
        px[x, 31] = (0, 90, 110, 255)
    save(img, "sprites/widget/scroller.png")
    copy_vanilla_mcmeta("sprites/widget/scroller.png")

    bg = Image.new("RGBA", (6, 32), (8, 10, 18, 210))
    px = bg.load()
    rect_border(px, 6, 32, (40, 46, 64, 255))
    save(bg, "sprites/widget/scroller_background.png")
    copy_vanilla_mcmeta("sprites/widget/scroller_background.png")


def gen_tabs():
    specs = (
        ("tab", (0, 240, 255, 110), False, False),
        ("tab_highlighted", (0, 240, 255, 220), False, True),
        ("tab_selected", (255, 46, 196, 255), True, False),
        ("tab_selected_highlighted", (255, 120, 230, 255), True, True),
    )
    for name, border, selected, glow in specs:
        img = Image.new("RGBA", (130, 24), (0, 0, 0, 0))
        px = img.load()
        for y in range(24):
            c = lerp(PANEL_TOP if not selected else (18, 14, 32), PANEL_BOT, y / 23.0)
            for x in range(1, 129):
                px[x, y] = (c[0], c[1], c[2], 235)
        for y in range(24):
            px[0, y] = (0, 0, 0, 0)
            px[129, y] = (0, 0, 0, 0)
        for x in range(1, 129):
            px[x, 0] = border
            if selected:
                px[x, 1] = (border[0], border[1], border[2], 90)
            if glow:
                px[x, 1] = (border[0], border[1], border[2], 120)
            px[x, 23] = (9, 12, 22, 255)
        for y in range(1, 23):
            px[1, y] = (border[0], border[1], border[2], 70)
            px[128, y] = (border[0], border[1], border[2], 70)
        save(img, "sprites/widget/%s.png" % name)
        copy_vanilla_mcmeta("sprites/widget/%s.png" % name)


def gen_hud_recolors():
    specs = (
        ("sprites/hud/hotbar.png", (8, 11, 20), (60, 200, 220), 2.0, 0.0, 1.0),
        ("sprites/hud/hotbar_offhand_left.png", (8, 11, 20), (60, 200, 220), 2.0, 0.0, 1.0),
        ("sprites/hud/hotbar_offhand_right.png", (8, 11, 20), (60, 200, 220), 2.0, 0.0, 1.0),
        ("sprites/hud/hotbar_selection.png", (0, 120, 140), (190, 255, 255), 1.4, 0.0, 1.0),
        ("sprites/hud/crosshair.png", (80, 160, 180), (215, 250, 255), 1.0, 0.0, 1.0),
        ("sprites/hud/air.png", (30, 80, 120), (140, 235, 255), 1.2, 0.0, 1.0),
        ("sprites/hud/air_bursting.png", (30, 80, 120), (140, 235, 255), 1.2, 0.0, 1.0),
        ("sprites/hud/air_empty.png", (24, 30, 46), (80, 90, 115), 1.6, 0.0, 1.0),
        ("sprites/hud/armor_full.png", (14, 40, 60), (0, 240, 255), 1.3, 0.0, 1.0),
        ("sprites/hud/armor_half.png", (14, 40, 60), (0, 240, 255), 1.3, 0.0, 1.0),
        ("sprites/hud/armor_empty.png", (22, 28, 44), (75, 85, 110), 1.6, 0.0, 1.0),
        ("sprites/hud/food_full.png", (110, 60, 10), (255, 170, 40), 1.3, 0.0, 1.0),
        ("sprites/hud/food_half.png", (110, 60, 10), (255, 170, 40), 1.3, 0.0, 1.0),
        ("sprites/hud/food_empty.png", (30, 34, 50), (85, 95, 118), 1.6, 0.0, 1.0),
        ("sprites/hud/food_full_hunger.png", (50, 90, 20), (140, 255, 140), 1.3, 0.0, 1.0),
        ("sprites/hud/food_half_hunger.png", (50, 90, 20), (140, 255, 140), 1.3, 0.0, 1.0),
        ("sprites/hud/food_empty_hunger.png", (26, 40, 30), (80, 110, 95), 1.6, 0.0, 1.0),
        ("sprites/hud/experience_bar_background.png", (10, 13, 24), (60, 70, 100), 1.6, 0.0, 1.0),
        ("sprites/hud/jump_bar_background.png", (10, 13, 24), (60, 70, 100), 1.6, 0.0, 1.0),
        ("sprites/hud/jump_bar_cooldown.png", (60, 60, 70), (160, 180, 200), 1.3, 0.0, 1.0),
        ("sprites/hud/effect_background.png", (10, 13, 22), (60, 70, 100), 1.6, 0.0, 1.0),
        ("sprites/hud/effect_background_ambient.png", (10, 13, 22), (60, 70, 100), 1.6, 0.0, 1.0),
        ("sprites/hud/hotbar_attack_indicator_background.png", (10, 13, 24), (60, 70, 100), 1.6, 0.0, 1.0),
        ("sprites/hud/hotbar_attack_indicator_progress.png", (120, 90, 20), (255, 220, 90), 1.2, 0.0, 1.0),
        ("sprites/hud/crosshair_attack_indicator_background.png", (10, 13, 24), (60, 70, 100), 1.6, 0.0, 1.0),
        ("sprites/hud/crosshair_attack_indicator_full.png", (120, 90, 20), (255, 220, 90), 1.2, 0.0, 1.0),
        ("sprites/hud/crosshair_attack_indicator_progress.png", (120, 90, 20), (255, 220, 90), 1.2, 0.0, 1.0),
    )
    for rel, dark, light, gamma, shift, amul in specs:
        save(lum_map(load_ref(rel), dark, light, gamma, shift, amul), rel)

    save(gradient_bar(load_ref("sprites/hud/experience_bar_progress.png"), CYAN, MAGENTA), "sprites/hud/experience_bar_progress.png")
    save(gradient_bar(load_ref("sprites/hud/jump_bar_progress.png"), CYAN, MAGENTA), "sprites/hud/jump_bar_progress.png")


HEART_PALETTES = {
    "": ((120, 10, 40), (255, 64, 128)),
    "hardcore_": ((90, 8, 50), (255, 46, 196)),
    "poisoned_": ((20, 90, 40), (80, 255, 140)),
    "withered_": ((30, 24, 38), (120, 90, 150)),
    "frozen_": ((40, 90, 130), (140, 220, 255)),
    "absorbing_": ((120, 90, 10), (255, 210, 80)),
    "vehicle_": ((40, 50, 70), (150, 200, 255)),
}


def gen_hearts():
    container_dark = (16, 20, 34)
    container_light = (65, 75, 105)
    for kind in ("container", "container_hardcore"):
        save(lum_map(load_ref("sprites/hud/heart/%s.png" % kind), container_dark, container_light, 1.8), "sprites/hud/heart/%s.png" % kind)
        save(
            lum_map(load_ref("sprites/hud/heart/%s_blinking.png" % kind), container_dark, container_light, 1.8, 0.25),
            "sprites/hud/heart/%s_blinking.png" % kind,
        )
    for prefix, (dark, light) in HEART_PALETTES.items():
        for base in ("full", "half"):
            rel = "sprites/hud/heart/%s%s.png" % (prefix, base)
            blink_rel = "sprites/hud/heart/%s%s_blinking.png" % (prefix, base)
            if not os.path.exists(os.path.join(REF, rel)):
                continue
            save(lum_map(load_ref(rel), dark, light, 1.4), rel)
            if os.path.exists(os.path.join(REF, blink_rel)):
                save(lum_map(load_ref(blink_rel), dark, light, 1.4, 0.3), blink_rel)


def gen_boss_bar():
    boss_dir = os.path.join(REF, "sprites/boss_bar")
    for name in sorted(os.listdir(boss_dir)):
        if not name.endswith(".png"):
            continue
        rel = "sprites/boss_bar/" + name
        if "background" in name:
            save(lum_map(load_ref(rel), (10, 13, 24), (65, 75, 105), 1.7), rel)
        else:
            save(gradient_bar(load_ref(rel), CYAN, MAGENTA), rel)


def gen_misc_icons():
    for rel in (
        "sprites/widget/cross_button.png",
        "sprites/widget/cross_button_highlighted.png",
        "sprites/widget/page_backward.png",
        "sprites/widget/page_forward.png",
        "sprites/widget/page_backward_highlighted.png",
        "sprites/widget/page_forward_highlighted.png",
        "sprites/widget/unlocked_button.png",
        "sprites/widget/unlocked_button_disabled.png",
        "sprites/widget/unlocked_button_highlighted.png",
    ):
        save(lum_map(load_ref(rel), (40, 50, 70), (0, 240, 255), 1.3), rel)
    for rel in (
        "sprites/widget/locked_button.png",
        "sprites/widget/locked_button_highlighted.png",
    ):
        save(lum_map(load_ref(rel), (40, 50, 70), (255, 210, 90), 1.3), rel)
    save(lum_map(load_ref("sprites/widget/locked_button_disabled.png"), (30, 34, 46), (80, 88, 110), 1.6), "sprites/widget/locked_button_disabled.png")
    for rel in (
        "sprites/tooltip/background.png",
        "sprites/tooltip/border.png",
    ):
        p = os.path.join(REF, rel)
        if os.path.exists(p):
            save(lum_map(load_ref(rel), (8, 10, 18), (0, 200, 220), 2.2), rel)


def gen_icon():
    heart = load_ref("sprites/hud/heart/full.png")
    size = 128
    img = Image.new("RGBA", (size, size), (7, 10, 18, 255))
    px = img.load()
    for y in range(size):
        for x in range(size):
            d = math.hypot(x - 64, y - 64) / 90.0
            k = max(0.0, 1.0 - d) ** 2
            px[x, y] = (round(7 + 30 * k), round(10 + 12 * k), round(18 + 60 * k), 255)
    big = heart.resize((80, 80), Image.NEAREST)
    glow = big.filter(ImageFilter.GaussianBlur(6))
    img.alpha_composite(glow, (24, 26))
    img.alpha_composite(big, (24, 26))
    path = os.path.join(ROOT, "src", "main", "resources", "assets", "darkneonui", "icon.png")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("wrote assets/darkneonui/icon.png")



def gen_weather():
    def rain_tex():
        img = Image.new("RGBA", (64, 256), (0, 0, 0, 0))
        px = img.load()
        rnd = random.Random(777)
        cols = [2, 7, 11, 17, 22, 28, 33, 39, 44, 50, 55, 61]
        for cx in cols:
            x0 = cx + rnd.choice((0, 1))
            width = 2 if rnd.random() < 0.3 else 1
            y = rnd.randint(-40, 0)
            while y < 256:
                seg = rnd.randint(40, 140)
                peak = rnd.randint(70, 165)
                tail = rnd.randint(0, max(0, seg - 10))
                for yy in range(seg):
                    yv = y + yy
                    if 0 <= yv < 256:
                        t = yy / max(1, seg - 1)
                        a = peak * min(1.0, t / 0.25) * (1.0 - 0.75 * max(0.0, (t - 0.55) / 0.45))
                        for xx in range(width):
                            xi = (x0 + xx) % 64
                            r, g, b, oa = px[xi, yv]
                            na = min(255, round(max(oa, a)))
                            tint = rnd.choice((0, 4, 10))
                            px[xi, yv] = (min(255, 210 + tint), min(255, 230 + tint // 2), 255, na)
                y += seg + rnd.randint(2, 24)
        return img

    def snow_tex():
        img = Image.new("RGBA", (64, 256), (0, 0, 0, 0))
        rnd = random.Random(555)
        for _ in range(240):
            x = rnd.randrange(64)
            y = rnd.randrange(256)
            size = rnd.choice((1, 1, 2, 2, 3))
            a = rnd.randint(120, 225)
            c = rnd.choice(((255, 255, 255), (230, 245, 255), (215, 235, 255)))
            for dx in range(-size, size + 1):
                for dy in range(-size, size + 1):
                    d = (dx * dx + dy * dy) ** 0.5
                    if d <= size:
                        k = 1.0 - d / (size + 0.5)
                        px = img.load()
                        xi, yi = (x + dx) % 64, (y + dy) % 256
                        r, g, b, oa = px[xi, yi]
                        na = min(255, round(max(oa, a * k)))
                        px[xi, yi] = (c[0], c[1], c[2], na)
        return img

    save(rain_tex(), "../environment/rain.png")
    save(snow_tex(), "../environment/snow.png")

def main():
    gen_buttons()
    gen_sliders()
    gen_text_fields()
    gen_checkboxes()
    gen_scroller()
    gen_tabs()
    gen_hud_recolors()
    gen_hearts()
    gen_weather()
    gen_boss_bar()
    gen_misc_icons()
    gen_icon()
    print("done")


if __name__ == "__main__":
    main()
