# -*- coding: utf-8 -*-
"""在 D:\\游戏\\欲望学院MZ 中导入 com_sho 学校图块并搭建校园地图（草稿版）"""
import json, os, shutil, copy

PROJ = r"D:\游戏\欲望学院MZ"
SRC = r"D:\游戏\_素材\comsho_school\sch"
TS_DIR = os.path.join(PROJ, "img", "tilesets")
DATA = os.path.join(PROJ, "data")

# ---------- 1. 复制图块图片 ----------
for n in ["sch_A5", "sch_inside", "sch_wall", "sch_D"]:
    shutil.copy(os.path.join(SRC, n + ".png"), os.path.join(TS_DIR, n + ".png"))

# ---------- 2. 新增 tileset ----------
tilesets = json.load(open(os.path.join(DATA, "Tilesets.json"), encoding="utf-8"))
existing = [t for t in tilesets if t and t["name"] == "学校"]
new_id = existing[0]["id"] if existing else max(t["id"] for t in tilesets if t) + 1
FLAGS = [0] * 8192
# C 图块（墙）全部不可通行
for r in range(16):
    for c in range(16):
        idx = r * 16 + c
        tid = 256 + r * 8 + (c % 8) + (128 if c >= 8 else 0)
        if 0 < tid < 512:
            FLAGS[tid] = 0x0F
# D 图块（家具）全部不可通行
for r in range(16):
    for c in range(16):
        idx = r * 16 + c
        tid = 512 + r * 8 + (c % 8) + (128 if c >= 8 else 0)
        if 0 < tid < 768:
            FLAGS[tid] = 0x0F
entry = {
    "id": new_id,
    "flags": FLAGS,
    "mode": 0,
    "name": "学校",
    "note": "",
    "tilesetNames": ["", "", "", "", "sch_A5", "sch_inside", "sch_wall", "sch_D", ""],
}
# 按索引保留原表：index = id，先把旧的同名条目清空，再放到 new_id
for i, t in enumerate(tilesets):
    if t and t["name"] == "学校":
        tilesets[i] = None
while len(tilesets) <= new_id:
    tilesets.append(None)
tilesets[new_id] = entry
json.dump(tilesets, open(os.path.join(DATA, "Tilesets.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)

TID = new_id

# ---------- 3. tile id 换算 ----------
def B(idx):
    r, c = idx // 16, idx % 16
    return r * 8 + (c % 8) + (128 if c >= 8 else 0)

def C(idx):
    r, c = idx // 16, idx % 16
    return 256 + r * 8 + (c % 8) + (128 if c >= 8 else 0)

def D(idx):
    r, c = idx // 16, idx % 16
    return 512 + r * 8 + (c % 8) + (128 if c >= 8 else 0)

def A5(idx):
    return 1536 + idx

# 常用图块
FLOOR_WOOD = B(17)       # 走廊木地板
FLOOR_CLASS = B(96)      # 教室人字木地板
FLOOR_LIB = B(33)        # 图书室深木
FLOOR_TOILET = B(114)    # 厕所瓷砖
FLOOR_INFIRM = B(98)     # 保健室绿色地砖
FLOOR_CAFE = B(64)       # 食堂亮木
FLOOR_ROOF = A5(18)      # 天台水泥地
GROUND_GRASS = A5(32)    # 校园草地
GROUND_PATH = A5(33)     # 校园土路
DESK = D(236)            # 课桌
CHAIR = D(234)           # 椅子
WALL = C(68)             # 白墙
SHELF0 = C(72)           # 书架墙
DOOR = D(122)            # 木门

base = json.load(open(os.path.join(DATA, "Map001.json"), encoding="utf-8"))

def make_map(w, h, name):
    m = copy.deepcopy(base)
    m["width"] = w
    m["height"] = h
    m["tilesetId"] = TID
    m["displayName"] = name
    m["data"] = [0] * (w * h * 6)
    m["events"] = [None]
    return m

def set_tile(m, x, y, z, tid):
    W, H = m["width"], m["height"]
    m["data"][(z * H + y) * W + x] = tid

def fill(m, x0, y0, x1, y1, z, tid):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            set_tile(m, x, y, z, tid)

def add_door(m, name, x, y, target_map, tx, ty, tile=DOOR):
    eid = len(m["events"])
    ev = {
        "id": eid, "name": name, "note": "",
        "pages": [{
            "conditions": {"actorId": 1, "actorValid": False, "itemId": 1, "itemValid": False,
                           "selfSwitchCh": "A", "selfSwitchValid": False, "switch1Id": 1, "switch1Valid": False,
                           "switch2Id": 1, "switch2Valid": False, "variableId": 1, "variableValid": False,
                           "variableValue": 0},
            "directionFix": False,
            "image": {"characterIndex": 0, "characterName": "", "direction": 2, "pattern": 0, "tileId": tile},
            "list": [{"code": 201, "indent": 0, "parameters": [0, target_map, tx, ty, 0, 0]},
                     {"code": 0, "indent": 0, "parameters": []}],
            "moveFrequency": 3,
            "moveRoute": {"list": [{"code": 0, "parameters": []}], "repeat": True, "skippable": False, "wait": False},
            "moveSpeed": 3, "moveType": 0, "priorityType": 0,
            "stepAnime": False, "through": False, "trigger": 1, "walkAnime": True,
        }],
        "x": x, "y": y,
    }
    m["events"].append(ev)

maps = {}

# ---------- Map 1: 1F走廊 ----------
m = make_map(24, 8, "1F走廊")
fill(m, 0, 0, 23, 0, 0, WALL)
fill(m, 0, 1, 23, 7, 0, FLOOR_WOOD)
add_door(m, "1-A", 3, 7, 2, 6, 9)
add_door(m, "1-B", 8, 7, 3, 6, 9)
add_door(m, "图书室", 14, 7, 4, 7, 9)
add_door(m, "厕所1F", 19, 7, 5, 4, 6)
add_door(m, "校门", 0, 6, 15, 12, 3)
add_door(m, "上楼", 23, 7, 6, 23, 5)
maps[1] = m

# ---------- 教室通用 ----------
def classroom(name):
    m = make_map(13, 11, name)
    fill(m, 0, 0, 12, 1, 0, WALL)
    for k in range(7):
        set_tile(m, 3 + k, 0, 0, D(185 + k))
        set_tile(m, 3 + k, 1, 0, D(201 + k))
    fill(m, 0, 2, 12, 10, 0, FLOOR_CLASS)
    set_tile(m, 5, 2, 1, D(180)); set_tile(m, 6, 2, 1, D(181))
    for x in [2, 4, 6, 8, 10]:
        for y in [4, 6, 8]:
            set_tile(m, x, y, 1, DESK)
            set_tile(m, x, y + 1, 1, CHAIR)
    return m

m = classroom("1-A教室"); add_door(m, "走廊", 6, 10, 1, 3, 6); maps[2] = m
m = classroom("1-B教室"); add_door(m, "走廊", 6, 10, 1, 8, 6); maps[3] = m

# ---------- Map 4: 图书室 ----------
m = make_map(15, 11, "图书室")
fill(m, 0, 0, 14, 1, 0, WALL)
for x in range(1, 14):
    set_tile(m, x, 1, 0, C(72 + (x % 4)))
fill(m, 0, 2, 14, 10, 0, FLOOR_LIB)
set_tile(m, 4, 5, 1, D(180)); set_tile(m, 5, 5, 1, D(181))
set_tile(m, 9, 5, 1, D(180)); set_tile(m, 10, 5, 1, D(181))
add_door(m, "走廊", 7, 10, 1, 14, 6)
maps[4] = m

# ---------- Map 5: 1F厕所 ----------
m = make_map(9, 8, "1F厕所")
fill(m, 0, 0, 8, 1, 0, WALL)
fill(m, 0, 2, 8, 7, 0, FLOOR_TOILET)
set_tile(m, 2, 3, 1, D(105)); set_tile(m, 6, 3, 1, D(105))
set_tile(m, 2, 5, 1, D(105)); set_tile(m, 6, 5, 1, D(105))
set_tile(m, 2, 2, 1, D(144)); set_tile(m, 3, 2, 1, D(145))
add_door(m, "走廊", 4, 7, 1, 19, 6)
maps[5] = m

# ---------- Map 6: 2F走廊 ----------
m = make_map(24, 8, "2F走廊")
fill(m, 0, 0, 23, 0, 0, WALL)
fill(m, 0, 1, 23, 7, 0, FLOOR_WOOD)
add_door(m, "2-A", 3, 7, 7, 6, 9)
add_door(m, "2-B", 8, 7, 8, 6, 9)
add_door(m, "保健室", 14, 7, 9, 6, 8)
add_door(m, "厕所2F", 19, 7, 10, 4, 6)
add_door(m, "天台", 22, 4, 11, 8, 9)
add_door(m, "下楼", 23, 6, 1, 23, 6)
add_door(m, "上楼", 22, 7, 12, 22, 5)
maps[6] = m

# ---------- Map 7/8: 2F教室 ----------
m = classroom("2-A教室"); add_door(m, "走廊", 6, 10, 6, 3, 6); maps[7] = m
m = classroom("2-B教室"); add_door(m, "走廊", 6, 10, 6, 8, 6); maps[8] = m

# ---------- Map 9: 保健室 ----------
m = make_map(13, 10, "保健室")
fill(m, 0, 0, 12, 1, 0, WALL)
fill(m, 0, 2, 12, 9, 0, FLOOR_INFIRM)
for bx in [2, 5, 8]:
    set_tile(m, bx, 3, 1, D(237)); set_tile(m, bx, 4, 1, D(253))
set_tile(m, 10, 3, 1, D(180)); set_tile(m, 11, 3, 1, D(181))
add_door(m, "走廊", 6, 9, 6, 14, 6)
maps[9] = m

# ---------- Map 10: 2F厕所 ----------
m = make_map(9, 8, "2F厕所")
fill(m, 0, 0, 8, 1, 0, WALL)
fill(m, 0, 2, 8, 7, 0, FLOOR_TOILET)
set_tile(m, 2, 3, 1, D(105)); set_tile(m, 6, 3, 1, D(105))
set_tile(m, 2, 5, 1, D(105)); set_tile(m, 6, 5, 1, D(105))
set_tile(m, 2, 2, 1, D(144)); set_tile(m, 3, 2, 1, D(145))
add_door(m, "走廊", 4, 7, 6, 19, 6)
maps[10] = m

# ---------- Map 11: 天台 ----------
m = make_map(17, 11, "天台")
fill(m, 0, 0, 16, 1, 0, WALL)
fill(m, 0, 2, 16, 10, 0, FLOOR_ROOF)
add_door(m, "下楼", 8, 10, 6, 22, 4)
maps[11] = m

# ---------- Map 12: 3F走廊 ----------
m = make_map(24, 8, "3F走廊")
fill(m, 0, 0, 23, 0, 0, WALL)
fill(m, 0, 1, 23, 7, 0, FLOOR_WOOD)
add_door(m, "教室办公室", 5, 7, 13, 7, 8)
add_door(m, "资料室", 14, 7, 14, 6, 7)
add_door(m, "下楼", 22, 6, 6, 22, 6)
maps[12] = m

# ---------- Map 13: 教室办公室 ----------
m = make_map(15, 10, "教室办公室")
fill(m, 0, 0, 14, 1, 0, WALL)
fill(m, 0, 2, 14, 9, 0, FLOOR_LIB)
for tx in [2, 6, 10]:
    for ty in [4, 7]:
        set_tile(m, tx, ty, 1, D(180)); set_tile(m, tx + 1, ty, 1, D(181))
add_door(m, "走廊", 7, 9, 12, 5, 6)
maps[13] = m

# ---------- Map 14: 资料室 ----------
m = make_map(13, 9, "资料室")
fill(m, 0, 0, 12, 1, 0, WALL)
for x in range(1, 12):
    set_tile(m, x, 1, 0, C(72 + (x % 4)))
fill(m, 0, 2, 12, 8, 0, FLOOR_LIB)
add_door(m, "走廊", 6, 8, 12, 14, 6)
maps[14] = m

# ---------- Map 15: 校园外观 ----------
m = make_map(25, 15, "校园外观")
fill(m, 0, 0, 24, 14, 0, GROUND_GRASS)
fill(m, 11, 2, 13, 14, 0, GROUND_PATH)
fill(m, 4, 11, 20, 13, 0, GROUND_PATH)
fill(m, 4, 0, 20, 1, 0, WALL)
add_door(m, "教学楼入口", 12, 2, 1, 1, 6)
add_door(m, "食堂", 4, 12, 16, 7, 8)
add_door(m, "男宿舍", 20, 12, 17, 7, 8)
add_door(m, "女宿舍", 20, 6, 18, 7, 8)
maps[15] = m

# ---------- Map 16: 食堂 ----------
m = make_map(15, 10, "食堂")
fill(m, 0, 0, 14, 1, 0, WALL)
fill(m, 0, 2, 14, 9, 0, FLOOR_CAFE)
for tx in [3, 9]:
    for ty in [4, 7]:
        set_tile(m, tx, ty, 1, D(180)); set_tile(m, tx + 1, ty, 1, D(181))
add_door(m, "室外", 7, 9, 15, 4, 11)
maps[16] = m

# ---------- Map 17: 男宿舍 ----------
m = make_map(15, 10, "男宿舍")
fill(m, 0, 0, 14, 1, 0, WALL)
fill(m, 0, 2, 14, 9, 0, FLOOR_WOOD)
for bx in [2, 5, 8, 11]:
    set_tile(m, bx, 3, 1, D(237)); set_tile(m, bx, 4, 1, D(253))
add_door(m, "室外", 7, 9, 15, 20, 11)
maps[17] = m

# ---------- Map 18: 女宿舍 ----------
m = make_map(15, 10, "女宿舍")
fill(m, 0, 0, 14, 1, 0, WALL)
fill(m, 0, 2, 14, 9, 0, FLOOR_WOOD)
for bx in [2, 5, 8, 11]:
    set_tile(m, bx, 3, 1, D(237)); set_tile(m, bx, 4, 1, D(253))
add_door(m, "室外", 7, 9, 15, 20, 5)
maps[18] = m

# ---------- 写文件 ----------
for mid, m in maps.items():
    json.dump(m, open(os.path.join(DATA, "Map%03d.json" % mid), "w", encoding="utf-8"), ensure_ascii=False, indent=1)

# ---------- MapInfos ----------
infos = [None]
hier = [
    (15, "校园外观", 0, 1),
    (1, "1F走廊", 15, 2),
    (2, "1-A教室", 1, 3),
    (3, "1-B教室", 1, 4),
    (4, "图书室", 1, 5),
    (5, "1F厕所", 1, 6),
    (6, "2F走廊", 1, 7),
    (7, "2-A教室", 6, 8),
    (8, "2-B教室", 6, 9),
    (9, "保健室", 6, 10),
    (10, "2F厕所", 6, 11),
    (11, "天台", 6, 12),
    (12, "3F走廊", 6, 13),
    (13, "教室办公室", 12, 14),
    (14, "资料室", 12, 15),
    (16, "食堂", 15, 16),
    (17, "男宿舍", 15, 17),
    (18, "女宿舍", 15, 18),
]
arr = [None] * 19
for mid, nm, parent, order in hier:
    arr[mid] = {"id": mid, "expanded": False, "name": nm, "order": order, "parentId": parent, "scrollX": 0, "scrollY": 0}
json.dump(arr, open(os.path.join(DATA, "MapInfos.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)

# ---------- System 起始位置 ----------
sysd = json.load(open(os.path.join(DATA, "System.json"), encoding="utf-8"))
sysd["startMapId"] = 15
sysd["startX"] = 12
sysd["startY"] = 4
sysd["gameTitle"] = "欲望学院-被封锁的25天"
json.dump(sysd, open(os.path.join(DATA, "System.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)

print("done: tileset", TID, "maps", sorted(maps))
