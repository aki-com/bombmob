import math
import struct
import zlib
from pathlib import Path

SIZE = 32
pixels = [[(0, 0, 0, 0) for _ in range(SIZE)] for _ in range(SIZE)]

def paint_polygon(points, color):
    for y in range(SIZE):
        for x in range(SIZE):
            inside = False
            j = len(points) - 1
            for i, (xi, yi) in enumerate(points):
                xj, yj = points[j]
                if ((yi > y) != (yj > y)) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
                    inside = not inside
                j = i
            if inside:
                pixels[y][x] = color

def paint_circle(cx, cy, radius, color, inner=None):
    for y in range(SIZE):
        for x in range(SIZE):
            d = math.hypot(x - cx, y - cy)
            if radius - 0.7 <= d <= radius + 0.7:
                pixels[y][x] = color
            elif inner is not None and d < inner:
                pixels[y][x] = color

# Red lacquer shield, gold edge, dark inset, silver-blue lunar rune.
paint_polygon([(15, 1), (28, 7), (26, 22), (16, 31), (6, 22), (3, 8)], (75, 17, 26, 255))
paint_polygon([(15, 3), (26, 8), (24, 21), (16, 28), (8, 21), (6, 9)], (226, 49, 54, 255))
paint_polygon([(15, 5), (24, 9), (22, 20), (16, 26), (10, 20), (8, 10)], (31, 39, 67, 255))
# Thin highlight on the lacquer rim.
for x, y in [(7, 9), (8, 8), (9, 7), (10, 7), (22, 8), (23, 9)]:
    pixels[y][x] = (255, 124, 115, 255)
# Crescent-like mirror and a small central glint.
paint_circle(16, 12, 6, (199, 224, 246, 255))
paint_circle(18, 10, 5, (31, 39, 67, 255))
pixels[9][13] = (255, 255, 255, 255)
pixels[10][12] = (140, 214, 247, 255)
# Stylized lower rune / paired arcs.
for x, y in [(11, 18), (12, 17), (13, 18), (14, 19), (15, 20), (16, 21),
             (17, 20), (18, 19), (19, 18), (20, 17), (21, 18)]:
    pixels[y][x] = (164, 211, 238, 255)
for x, y in [(12, 21), (13, 22), (14, 23), (18, 23), (19, 22), (20, 21), (16, 23)]:
    pixels[y][x] = (214, 235, 248, 255)

def png_bytes():
    raw = b"".join(b"\0" + bytes(channel for pixel in row for channel in pixel) for row in pixels)
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">2I5B", SIZE, SIZE, 8, 6, 0, 0, 0))
            + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))

target = Path(__file__).parents[1] / "src/main/resources/assets/bombmob/textures/item/bomb_mirror.png"
target.parent.mkdir(parents=True, exist_ok=True)
target.write_bytes(png_bytes())
print(target)
