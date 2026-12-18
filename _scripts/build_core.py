# -*- coding: utf-8 -*-
"""欲望学院MZ：基础数据（变量/开关/角色名）+ 开场 / 时间推进 / 新的一天 公共事件与地图事件"""
import json, os, copy

DATA = r"D:\游戏\欲望学院MZ\data"

def load(n):
    return json.load(open(os.path.join(DATA, n), encoding="utf-8"))

def save(n, obj):
    json.dump(obj, open(os.path.join(DATA, n), "w", encoding="utf-8"), ensure_ascii=False, indent=1)

# ---------- System：变量/开关命名 ----------
system = load("System.json")
vars_ = system["variables"]
sw_ = system["switches"]
while len(vars_) <= 20:
    vars_.append("")
while len(sw_) <= 10:
    sw_.append("")
names_v = {
    1: "天数", 2: "时段",
    3: "天音心好感", 4: "天音心欲望",
    5: "如月澪好感", 6: "如月澪欲望",
    7: "桐生凛好感", 8: "桐生凛欲望",
    9: "御堂绫音好感", 10: "御堂绫音欲望",
    11: "美咲桃好感", 12: "美咲桃欲望",
    13: "时段名",
    14: "心今日互动", 15: "澪今日互动", 16: "凛今日互动",
    17: "绫音今日互动", 18: "桃今日互动",
}
for k, v in names_v.items():
    vars_[k] = v
names_s = {
    1: "开场已播放", 2: "加入女S阵营", 3: "第18天堕落选择", 4: "真结局条件4",
    5: "第20天前上过3楼", 6: "获得剪刀", 7: "获得针线包",
}
for k, v in names_s.items():
    sw_[k] = v
save("System.json", system)

# ---------- Actors：主角名 ----------
actors = load("Actors.json")
for a in actors:
    if a and a["id"] == 1:
        a["name"] = "叶山 悠"
        a["nickname"] = ""
save("Actors.json", actors)

# ---------- CommonEvents ----------
ce = load("CommonEvents.json")
def ce_list(id_, name, cmds):
    return {"id": id_, "list": cmds, "name": name, "switchId": 1, "trigger": 0}

def script(s):
    return {"code": 355, "indent": 0, "parameters": [s]}

def text(lines, name=""):
    out = [{"code": 101, "indent": 0, "parameters": ["", 0, 0, 2, name]}]
    for ln in lines:
        out.append({"code": 401, "indent": 0, "parameters": [ln]})
    return out

END = {"code": 0, "indent": 0, "parameters": []}

# CE5 开场
setup = ("var v=$gameVariables;v.setValue(1,1);v.setValue(2,0);"
         "for(var i=3;i<=18;i++)v.setValue(i,0);"
         "v.setValue(13,'早上');$gameSwitches.setValue(1,true);")
list5 = [script(setup)] + text([
    "【第 1 天 · 早上】",
    "学校被「欲望的力量」封锁了。",
    "前 10 天一切照常，之后会怎样没人知道。",
    "先去教室看看吧。",
]) + [END]

# CE6 时间推进
advance = ("var v=$gameVariables;var p=v.value(2)+1,d=v.value(1);"
           "if(p>5){p=0;d=d+1;v.setValue(1,d);for(var i=14;i<=18;i++)v.setValue(i,0);}"
           "v.setValue(2,p);"
           "v.setValue(13,['早上','上课','课间','午餐','上课','晚上自由活动'][p]);"
           "if(d>25){$gameSwitches.setValue(8,true);}")
list6 = [script(advance)] + text([
    "第 \\V[1] 天 · \\V[13]",
]) + [END]

# CE7 新的一天
newday = ("var v=$gameVariables;v.setValue(1,v.value(1)+1);v.setValue(2,0);v.setValue(13,'早上');"
          "for(var i=14;i<=18;i++)v.setValue(i,0);")
list7 = [script(newday)] + text([
    "第 \\V[1] 天 · \\V[13]",
    "……新的一天开始了。",
]) + [END]

existing = {c["id"] for c in ce if c}
for c in [ce_list(5, "开场", list5), ce_list(6, "时间推进", list6), ce_list(7, "新的一天", list7)]:
    if c["id"] in existing:
        ce[c["id"]] = c
    else:
        ce.append(c)
save("CommonEvents.json", ce)

# ---------- 地图事件 ----------
def page(list_, trigger=0, priority=1, image=None, cond=None):
    c = {"actorId": 1, "actorValid": False, "itemId": 1, "itemValid": False,
         "selfSwitchCh": "A", "selfSwitchValid": False,
         "switch1Id": 1, "switch1Valid": False, "switch2Id": 1, "switch2Valid": False,
         "variableId": 1, "variableValid": False, "variableValue": 0}
    if cond:
        c.update(cond)
    return {
        "conditions": c, "directionFix": False,
        "image": image or {"characterIndex": 0, "characterName": "", "direction": 2, "pattern": 0, "tileId": 0},
        "list": list_, "moveFrequency": 3,
        "moveRoute": {"list": [{"code": 0, "parameters": []}], "repeat": True, "skippable": False, "wait": False},
        "moveSpeed": 3, "moveType": 0, "priorityType": priority,
        "stepAnime": False, "through": False, "trigger": trigger, "walkAnime": True,
    }

def add_event(map_id, name, x, y, pages):
    path = "Map%03d.json" % map_id
    m = load(path)
    eid = len(m["events"])
    m["events"].append({"id": eid, "name": name, "note": "", "pages": pages, "x": x, "y": y})
    save(path, m)

call = lambda cid: {"code": 117, "indent": 0, "parameters": [cid]}
msg_ok = lambda: [END]

# Map15 校园外观：开场（自动执行）→ 开关1 后变成可交互空事件
add_event(15, "开场", 12, 3, [
    page([call(5), END], trigger=3, priority=1),
    page([END], trigger=0, priority=1, cond={"switch1Id": 1, "switch1Valid": True}),
])

# Map2 1-A教室：叶山悠的座位（椅子 (2,5)），推进时段
add_event(2, "自己的座位", 2, 5, [
    page([call(6), END], trigger=0, priority=1),
])

# Map17 男宿舍：床 (2,3)，晚上自由活动后才能睡
add_event(17, "床", 2, 3, [
    page(text(["天还亮着，再逛逛吧。"]) + [END], trigger=0, priority=1),
    page([call(7), END], trigger=0, priority=1,
         cond={"variableId": 2, "variableValue": 5, "variableValid": True}),
])

print("core built")
