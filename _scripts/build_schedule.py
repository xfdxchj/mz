# -*- coding: utf-8 -*-
"""欲望学院MZ：时段框架（上课可跳/课间/午餐/晚上）+ 五位女主课间互动"""
import json, os

DATA = r"D:\游戏\欲望学院MZ\data"

def load(n):
    return json.load(open(os.path.join(DATA, n), encoding="utf-8"))

def save(n, obj):
    json.dump(obj, open(os.path.join(DATA, n), "w", encoding="utf-8"), ensure_ascii=False, indent=1)

# ---------- 1. 开关命名 ----------
system = load("System.json")
sw = system["switches"]
while len(sw) <= 14:
    sw.append("")
for k, v in {10: "课间", 11: "午餐", 12: "晚上自由活动", 13: "早上", 14: "上课"}.items():
    sw[k] = v
save("System.json", system)

# ---------- 2. 重写 CE5/6/7 的脚本 ----------
ce = load("CommonEvents.json")

def set_script(ce_id, script):
    for c in ce:
        if c and c["id"] == ce_id:
            for cmd in c["list"]:
                if cmd["code"] == 355:
                    cmd["parameters"][0] = script
                    return
            c["list"].insert(0, {"code": 355, "indent": 0, "parameters": [script]})
            return
    raise SystemExit("CE not found: %d" % ce_id)

set_script(5,
  "var v=$gameVariables;v.setValue(1,1);v.setValue(2,0);"
  "for(var i=3;i<=18;i++)v.setValue(i,0);v.setValue(13,'早上');"
  "var S=$gameSwitches;S.setValue(1,true);S.setValue(10,false);S.setValue(11,false);"
  "S.setValue(12,false);S.setValue(13,true);S.setValue(14,false);")

set_script(6,
  "var v=$gameVariables;var p=v.value(2)+1,d=v.value(1);"
  "if(p>5){p=0;d=d+1;v.setValue(1,d);for(var i=14;i<=18;i++)v.setValue(i,0);}"
  "v.setValue(2,p);v.setValue(13,['早上','上课','课间','午餐','上课','晚上自由活动'][p]);"
  "var S=$gameSwitches;S.setValue(10,p===2);S.setValue(11,p===3);S.setValue(12,p===5);"
  "S.setValue(13,p===0);S.setValue(14,p===1||p===4);"
  "if(d>25){S.setValue(8,true);}")

set_script(7,
  "var v=$gameVariables;v.setValue(1,v.value(1)+1);v.setValue(2,0);v.setValue(13,'早上');"
  "for(var i=14;i<=18;i++)v.setValue(i,0);"
  "var S=$gameSwitches;S.setValue(10,false);S.setValue(11,false);S.setValue(12,false);"
  "S.setValue(13,true);S.setValue(14,false);")

save("CommonEvents.json", ce)

# ---------- 3. 通用命令构造 ----------
def cmd(code, params, indent=0):
    return {"code": code, "indent": indent, "parameters": params}

def msg(lines, indent=0):
    out = [cmd(101, ["", 0, 0, 2, ""], indent)]
    for l in lines:
        out.append(cmd(401, [l], indent))
    return out

def shift(cmds, d):
    out = []
    for c in cmds:
        c = dict(c)
        c["indent"] = c.get("indent", 0) + d
        out.append(c)
    return out

def if_var(var, value, then, els=None, indent=0):
    out = [cmd(111, [1, var, 0, value, 1], indent)]
    if then:
        out += shift(then, indent + 1)
    else:
        out.append(cmd(0, [], indent + 1))
    if els is not None:
        out.append(cmd(411, [], indent))
        if els:
            out += shift(els, indent + 1)
        else:
            out.append(cmd(0, [], indent + 1))
    out.append(cmd(412, [], indent))
    return out

def choices(options, bodies, indent=0):
    out = [cmd(102, [options, -1, 0, 1, 0], indent)]
    for i, (opt, b) in enumerate(zip(options, bodies)):
        out.append(cmd(402, [i, opt], indent))
        if b:
            out += shift(b, indent + 1)
        else:
            out.append(cmd(0, [], indent + 1))
    out.append(cmd(404, [], indent))
    return out

def call_ce(cid, indent=0):
    return cmd(117, [cid], indent)

def var_add(v, n, indent=0):
    return cmd(122, [v, v, 1, 0, n], indent)

def var_set(v, n, indent=0):
    return cmd(122, [v, v, 0, 0, n], indent)

END = {"code": 0, "indent": 0, "parameters": []}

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

def vpage(list_, value, **kw):
    return page(list_, cond={"variableId": 2, "variableValue": value, "variableValid": True}, **kw)

def spage(list_, switch_id, **kw):
    return page(list_, cond={"switch1Id": switch_id, "switch1Valid": True}, **kw)

# ---------- 4. Map2 座位事件：按时段分页面（降序阈值） ----------
m2 = load("Map002.json")
seat = next(e for e in m2["events"] if e and e["name"] == "自己的座位")
seat["pages"] = [
    vpage(msg(["今天的课结束了。", "晚上自由活动时间。"]) + [END], 5),
    vpage(msg(["下午的课开始了。", "要跳过吗？"]) +
          choices(["认真听讲", "翘课"], [[call_ce(6)], [call_ce(6)]]) + [END], 4),
    vpage(msg(["午餐时间。去食堂吧。"]) + [END], 3),
    vpage(msg(["课间休息。", "去和谁聊聊吧。"]) + [END], 2),
    vpage(msg(["上午的课开始了。", "要跳过吗？"]) +
          choices(["认真听讲", "翘课"], [[call_ce(6)], [call_ce(6)]]) + [END], 1),
    vpage(msg(["早上，第一节课要开始了。"]) +
          choices(["去上课", "再逛逛"], [[call_ce(6)], []]) + [END], 0),
]
save("Map002.json", m2)

# ---------- 5. Map16 食堂事件 ----------
m16 = load("Map016.json")
if not any(e and e["name"] == "食堂打饭" for e in m16["events"]):
    m16["events"].append({
        "id": len(m16["events"]), "name": "食堂打饭", "note": "", "x": 12, "y": 2,
        "pages": [
            spage(msg(["要去食堂吃午饭吗？"]) +
                  choices(["去吃饭", "还不饿"], [[call_ce(6)], []]) + [END], 10),
            spage(msg(["午餐吃饱了。上午没上完的课……", "下午的课要开始了。"]) + [call_ce(6), END], 11),
            page(msg(["还没到饭点。"]) + [END]),
        ],
    })
save("Map016.json", m16)

# ---------- 6. 五位女主：课间互动（仅课间显示） ----------
def npc_page(switch_id, dialogue, options, good_text, bad_text, var_id, today_var, ch_idx):
    body = if_var(today_var, 1,
                  msg(["今天已经聊过了。"]) + [END],
                  msg(dialogue) + choices(
                      options,
                      [
                          [var_add(var_id, 2), var_set(today_var, 1)] + msg([good_text]) + [END],
                          [cmd(122, [var_id, var_id, 2, 0, 1]), var_set(today_var, 1)] + msg([bad_text]) + [END],
                      ]) + [END])
    return spage(body, switch_id,
                 image={"characterIndex": ch_idx, "characterName": "", "direction": 2, "pattern": 0, "tileId": 0})

def add_npc(map_id, name, x, y, sheet, ch_idx, switch_id, dialogue, options, good, bad, var_id, today_var):
    path = "Map%03d.json" % map_id
    m = load(path)
    if any(e and e["name"] == name for e in m["events"]):
        return
    pg = npc_page(switch_id, dialogue, options, good, bad, var_id, today_var, ch_idx)
    pg["image"]["characterName"] = sheet
    m["events"].append({"id": len(m["events"]), "name": name, "note": "", "x": x, "y": y, "pages": [pg]})
    save(path, m)

add_npc(2, "天音心", 5, 6, "People2", 5, 10,
        ["天音心：……哼，来得还挺早嘛。怎么，想我了？"],
        ["我想你了。", "别挡路。"],
        "天音心别过脸去，耳根有点红。", "她撇了撇嘴：「真没趣。」",
        3, 14)
add_npc(2, "如月澪", 9, 6, "People2", 1, 10,
        ["如月澪：…………（她抱着书，低着头，欲言又止。）"],
        ["有什么事想跟我说？", "没事就让开。"],
        "如月澪小声说了句「……谢谢」。", "她缩了缩肩膀，没再说话。",
        5, 15)
add_npc(3, "桐生凛", 6, 6, "People1", 3, 10,
        ["桐生凛：喂，看你站那儿半天了，想练练？"],
        ["奉陪到底。", "你很烦。"],
        "桐生凛咧嘴一笑：「这才像话。」", "桐生凛翻了个白眼。",
        7, 16)
add_npc(7, "御堂绫音", 6, 6, "People1", 7, 10,
        ["御堂绫音：……你，是来打听我们的事的？"],
        ["我想听听你的计划。", "没兴趣。"],
        "御堂绫音微微眯起眼：「有意思。」", "御堂绫音没再看你。",
        9, 17)
add_npc(8, "美咲桃", 6, 6, "People3", 3, 10,
        ["美咲桃：哟，悠，找我有事？"],
        ["来帮你个忙。", "你男朋友呢？"],
        "美咲桃笑了：「你人还不错嘛。」", "美咲桃笑容淡了点：「别提他。」",
        11, 18)

# ---------- 7. Map17 床：按晚上开关判断 ----------
m17 = load("Map017.json")
bed = next(e for e in m17["events"] if e and e["name"] == "床")
bed["pages"] = [
    spage([call_ce(7), END], 12),
    page(msg(["天还亮着，再逛逛吧。"]) + [END]),
]
save("Map017.json", m17)

print("schedule built")
