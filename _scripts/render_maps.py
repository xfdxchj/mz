# -*- coding: utf-8 -*-
"""把 D:\\游戏\\欲望学院MZ 的地图按 MZ 规则渲染成预览图"""
import json, os
from PIL import Image

PROJ = r"D:\游戏\欲望学院MZ"
ts = json.load(open(os.path.join(PROJ, "data", "Tilesets.json"), encoding="utf-8"))[7]
sheets = {}
for i, n in enumerate(ts["tilesetNames"]):
    if n:
        sheets[i] = Image.open(os.path.join(PROJ, "img", "tilesets", n + ".png")).convert("RGBA")

def pos(tid):
    setn = 4 if 1536 <= tid < 2048 else 5 + tid // 256
    return setn, ((tid // 128) % 2 * 8 + tid % 8) * 48, ((tid % 256) // 8 % 16) * 48

for mid in range(1, 19):
    m = json.load(open(os.path.join(PROJ, "data", "Map%03d.json" % mid), encoding="utf-8"))
    W, H = m["width"], m["height"]
    img = Image.new("RGBA", (W * 48, H * 48), (0, 0, 0, 255))
    for z in range(6):
        for y in range(H):
            for x in range(W):
                tid = m["data"][(z * H + y) * W + x]
                if tid <= 0:
                    continue
                setn, sx, sy = pos(tid)
                sh = sheets.get(setn)
                if sh is None:
                    continue
                img.alpha_composite(sh.crop((sx, sy, sx + 48, sy + 48)), (x * 48, y * 48))
    for ev in m["events"]:
        if not ev:
            continue
        tid = ev["pages"][0]["image"].get("tileId", 0)
        if tid:
            setn, sx, sy = pos(tid)
            sh = sheets.get(setn)
            if sh:
                img.alpha_composite(sh.crop((sx, sy, sx + 48, sy + 48)), (ev["x"] * 48, ev["y"] * 48))
    img.convert("RGB").save(r"D:\游戏\_素材\_map_preview_%d.png" % mid)
print("rendered 18 maps")
