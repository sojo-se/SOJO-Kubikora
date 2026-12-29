#!/usr/bin/env python3
"""Generates the Kubikora app icons for iOS, desktop, web and the sojo.se PWA without external dependencies."""

import math
import pathlib
import struct
import zlib

SIZE = 1024

ROOT = pathlib.Path(__file__).resolve().parent.parent
DRAWABLE_DIR = ROOT / "composeApp" / "src" / "commonMain" / "composeResources" / "drawable"
ICONSET_DIR = DRAWABLE_DIR / "kubikora.iconset"
PWA_ICONS_DIR = ROOT / "pwa" / "icons"
IOS_ICON = (
    ROOT
    / "iosApp"
    / "iosApp"
    / "Assets.xcassets"
    / "AppIcon.appiconset"
    / "AppIcon-1024.png"
)

CROSS_AMBER = (251, 191, 36)


def lerp(a, b, t):
    return a + (b - a) * t


def blend(pixels, x, y, color, alpha):
    if alpha <= 0 or x < 0 or y < 0 or x >= SIZE or y >= SIZE:
        return
    i = (y * SIZE + x) * 3
    inv = 1.0 - alpha
    pixels[i] = int(pixels[i] * inv + color[0] * alpha)
    pixels[i + 1] = int(pixels[i + 1] * inv + color[1] * alpha)
    pixels[i + 2] = int(pixels[i + 2] * inv + color[2] * alpha)


def gem(pixels, cx, cy, radius, color):
    """Draws one round glass token with a soft glow and specular glint."""
    glow_radius = radius * 1.18
    for py in range(max(0, int(cy - glow_radius)), min(SIZE, int(cy + glow_radius) + 1)):
        for px in range(max(0, int(cx - glow_radius)), min(SIZE, int(cx + glow_radius) + 1)):
            distance = math.hypot(px - cx, py - cy)
            if distance <= glow_radius:
                edge = max(0.0, 1.0 - distance / glow_radius)
                blend(pixels, px, py, color, 0.18 * edge ** 2)

    for py in range(max(0, int(cy - radius)), min(SIZE, int(cy + radius) + 1)):
        for px in range(max(0, int(cx - radius)), min(SIZE, int(cx + radius) + 1)):
            distance = math.hypot(px - cx, py - cy)
            if distance > radius:
                continue
            rim = max(0.0, (distance / radius - 0.88) / 0.12)
            rim_tint = 1.0 - rim * 0.64
            shade = 0.78 + 0.22 * (1.0 - distance / radius)
            if distance > radius - 4:
                shade *= 0.88
            blend(
                pixels,
                px,
                py,
                tuple(int(c * shade) for c in color),
                rim_tint,
            )
            if distance > radius - 5:
                blend(pixels, px, py, (255, 255, 255), 0.18)

    glint_cx = cx - radius * 0.32
    glint_cy = cy - radius * 0.34
    glint_r = radius * 0.20
    for py in range(int(glint_cy - glint_r), int(glint_cy + glint_r) + 1):
        for px in range(int(glint_cx - glint_r), int(glint_cx + glint_r) + 1):
            if math.hypot(px - glint_cx, py - glint_cy) <= glint_r:
                blend(pixels, px, py, (255, 255, 255), 0.60)


def render_master():
    pixels = bytearray(SIZE * SIZE * 3)
    top = (7, 5, 15)
    bottom = (20, 13, 38)
    for y in range(SIZE):
        t = y / (SIZE - 1)
        base = (
            int(lerp(top[0], bottom[0], t)),
            int(lerp(top[1], bottom[1], t)),
            int(lerp(top[2], bottom[2], t)),
        )
        for x in range(SIZE):
            i = (y * SIZE + x) * 3
            pixels[i] = base[0]
            pixels[i + 1] = base[1]
            pixels[i + 2] = base[2]

    # Coloured atmospheric glows.
    for y in range(SIZE):
        for x in range(SIZE):
            dc = math.hypot(x - 840, y - 150)
            glow = max(0.0, 1.0 - dc / 780.0) ** 2
            if glow:
                blend(pixels, x, y, (34, 211, 238), glow * 0.18)

            dm = math.hypot(x - 140, y - 900)
            glow_m = max(0.0, 1.0 - dm / 760.0) ** 2
            if glow_m:
                blend(pixels, x, y, (232, 121, 249), glow_m * 0.15)

    # Faint dot grid.
    step = 64
    for gy in range(32, SIZE, step):
        for gx in range(32, SIZE, step):
            for dy in range(-2, 3):
                for dx in range(-2, 3):
                    if dx * dx + dy * dy <= 4:
                        blend(pixels, gx + dx, gy + dy, (255, 255, 255), 0.04)

    # The Kubikora Cross constellation: five round amber glass gems.
    spacing = 184
    radius = 104
    cx = 512
    cy = 512
    gem(pixels, cx, cy - spacing, radius, CROSS_AMBER)
    gem(pixels, cx - spacing, cy, radius, CROSS_AMBER)
    gem(pixels, cx, cy, radius, CROSS_AMBER)
    gem(pixels, cx + spacing, cy, radius, CROSS_AMBER)
    gem(pixels, cx, cy + spacing, radius, CROSS_AMBER)
    return pixels


def downscale(source, target_size):
    """Box-filter the 1024 px master down to a smaller square icon."""
    if target_size == SIZE:
        return bytes(source)
    ratio = SIZE / target_size
    out = bytearray(target_size * target_size * 3)
    for dy in range(target_size):
        sy0 = dy * ratio
        sy1 = (dy + 1) * ratio
        iy0 = int(sy0)
        iy1 = min(SIZE, int(math.ceil(sy1)))
        for dx in range(target_size):
            sx0 = dx * ratio
            sx1 = (dx + 1) * ratio
            ix0 = int(sx0)
            ix1 = min(SIZE, int(math.ceil(sx1)))
            r = g = b = total = 0.0
            for sy in range(iy0, iy1):
                wy = min(sy + 1, sy1) - max(sy, sy0)
                if wy <= 0:
                    continue
                row = sy * SIZE
                for sx in range(ix0, ix1):
                    wx = min(sx + 1, sx1) - max(sx, sx0)
                    if wx <= 0:
                        continue
                    weight = wx * wy
                    i = (row + sx) * 3
                    r += source[i] * weight
                    g += source[i + 1] * weight
                    b += source[i + 2] * weight
                    total += weight
            oi = (dy * target_size + dx) * 3
            out[oi] = int(r / total + 0.5)
            out[oi + 1] = int(g / total + 0.5)
            out[oi + 2] = int(b / total + 0.5)
    return bytes(out)


def encode_png(pixels, size):
    raw = bytearray()
    for y in range(size):
        raw.append(0)
        raw.extend(pixels[y * size * 3 : (y + 1) * size * 3])

    def chunk(tag, data):
        return (
            struct.pack(">I", len(data))
            + tag
            + data
            + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
        )

    png = bytearray(b"\x89PNG\r\n\x1a\n")
    png.extend(chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 2, 0, 0, 0)))
    png.extend(chunk(b"IDAT", zlib.compress(bytes(raw), 9)))
    png.extend(chunk(b"IEND", b""))
    return bytes(png)


def encode_ico(png_by_size, sizes):
    entries = []
    offset = 6 + 16 * len(sizes)
    for size in sizes:
        data = png_by_size[size]
        width = 0 if size >= 256 else size
        height = 0 if size >= 256 else size
        entries.append((width, height, len(data), offset))
        offset += len(data)
    ico = bytearray(struct.pack("<HHH", 0, 1, len(sizes)))
    for width, height, length, data_offset in entries:
        ico.extend(struct.pack("<BBBBHHII", width, height, 0, 0, 1, 32, length, data_offset))
    for size in sizes:
        ico.extend(png_by_size[size])
    return bytes(ico)


def encode_icns(png_by_size, chunks):
    body = bytearray()
    for tag, size in chunks:
        data = png_by_size[size]
        body.extend(tag.encode("ascii"))
        body.extend(struct.pack(">I", len(data) + 8))
        body.extend(data)
    return b"icns" + struct.pack(">I", len(body) + 8) + bytes(body)


def main():
    master = render_master()
    png_by_size = {SIZE: encode_png(master, SIZE)}

    def png_for(size):
        if size not in png_by_size:
            png_by_size[size] = encode_png(downscale(master, size), size)
        return png_by_size[size]

    # 1024 px master icon for iOS and Linux bundles.
    for path in (IOS_ICON, DRAWABLE_DIR / "kubikora.png"):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(png_for(SIZE))

    # macOS iconset: (filename, pixel size).
    iconset = [
        ("icon_16x16.png", 16),
        ("icon_16x16@2x.png", 32),
        ("icon_32x32.png", 32),
        ("icon_32x32@2x.png", 64),
        ("icon_128x128.png", 128),
        ("icon_128x128@2x.png", 256),
        ("icon_256x256.png", 256),
        ("icon_256x256@2x.png", 512),
        ("icon_512x512.png", 512),
        ("icon_512x512@2x.png", 1024),
    ]
    ICONSET_DIR.mkdir(parents=True, exist_ok=True)
    for filename, size in iconset:
        (ICONSET_DIR / filename).write_bytes(png_for(size))

    # Windows icon with PNG-compressed entries.
    ico_sizes = [16, 32, 48, 64, 128, 256]
    for size in ico_sizes:
        png_for(size)
    (DRAWABLE_DIR / "kubikora.ico").write_bytes(encode_ico(png_by_size, ico_sizes))

    # PWA icons for the sojo.se-hosted web app. The artwork already sits well
    # inside the maskable safe zone, so the same opaque master works for both
    # the regular and maskable 512 px icons.
    PWA_ICONS_DIR.mkdir(parents=True, exist_ok=True)
    pwa_pngs = {
        "icon-192.png": png_for(192),
        "icon-512.png": png_for(512),
        "icon-maskable-512.png": png_for(512),
        "apple-touch-icon.png": png_for(180),
        "favicon-32.png": png_for(32),
    }
    for filename, data in pwa_pngs.items():
        (PWA_ICONS_DIR / filename).write_bytes(data)
    (PWA_ICONS_DIR / "favicon.ico").write_bytes(encode_ico(png_by_size, [16, 32, 48]))

    # macOS icns with modern PNG chunks.
    icns_chunks = [
        ("icp4", 16),
        ("icp5", 32),
        ("icp6", 64),
        ("ic07", 128),
        ("ic08", 256),
        ("ic09", 512),
        ("ic10", 1024),
        ("ic11", 32),
        ("ic12", 64),
        ("ic13", 256),
        ("ic14", 512),
    ]
    for _, size in icns_chunks:
        png_for(size)
    (DRAWABLE_DIR / "kubikora.icns").write_bytes(encode_icns(png_by_size, icns_chunks))

    print("wrote Kubikora gem icons:")
    for path in (
        IOS_ICON,
        DRAWABLE_DIR / "kubikora.png",
        DRAWABLE_DIR / "kubikora.ico",
        DRAWABLE_DIR / "kubikora.icns",
    ):
        print(f"  {path.relative_to(ROOT)} ({path.stat().st_size} bytes)")
    print(f"  {ICONSET_DIR.relative_to(ROOT)}/ ({len(iconset)} PNG files)")
    print(f"  {PWA_ICONS_DIR.relative_to(ROOT)}/ ({len(pwa_pngs)} PNG files + favicon.ico)")


if __name__ == "__main__":
    main()
