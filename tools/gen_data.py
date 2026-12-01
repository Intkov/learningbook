#!/usr/bin/env python3
"""Generates every JSON resource of the altar module. Run: python3 tools/gen_data.py"""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources")
NS = "learningbook"


def w(rel, obj):
    p = os.path.join(RES, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


def A(rel): return f"assets/{NS}/{rel}"
def D(rel): return f"data/{NS}/{rel}"


# ------------------------------------------------------------------ models / blockstates
def cube_all(name, tex=None):
    w(A(f"models/block/{name}.json"), {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{tex or name}"}})


def item_block(name, parent=None):
    w(A(f"models/item/{name}.json"), {"parent": f"{NS}:block/{parent or name}"})


def item_flat(name, tex_dir="block", tex=None):
    w(A(f"models/item/{name}.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:{tex_dir}/{tex or name}"}})


def single(name, model=None):
    w(A(f"blockstates/{name}.json"), {"variants": {"": {"model": f"{NS}:block/{model or name}"}}})


# crystal rock: three weighted visual variants
for i in range(3):
    cube_all(f"crystal_rock_{i}")
w(A("blockstates/crystal_rock.json"), {"variants": {"": [
    {"model": f"{NS}:block/crystal_rock_0", "weight": 6},
    {"model": f"{NS}:block/crystal_rock_1", "weight": 3},
    {"model": f"{NS}:block/crystal_rock_2", "weight": 2},
]}})
item_block("crystal_rock", "crystal_rock_0")

for n in ("polished_crystal_rock", "ritual_rune_block", "attuned_crystal_rock", "veinwood_planks"):
    cube_all(n); single(n); item_block(n)

# earth
for n in ("distorted_earth", "attuned_earth"):
    w(A(f"models/block/{n}.json"), {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": f"{NS}:block/{n}_top", "side": f"{NS}:block/{n}_side", "bottom": f"{NS}:block/distorted_earth_bottom"}})
    single(n); item_block(n)

# logs
w(A("models/block/veinwood_log.json"), {"parent": "minecraft:block/cube_column", "textures": {
    "end": f"{NS}:block/veinwood_log_top", "side": f"{NS}:block/veinwood_log"}})
w(A("blockstates/veinwood_log.json"), {"variants": {
    "axis=y": {"model": f"{NS}:block/veinwood_log"},
    "axis=x": {"model": f"{NS}:block/veinwood_log", "x": 90, "y": 90},
    "axis=z": {"model": f"{NS}:block/veinwood_log", "x": 90}}})
item_block("veinwood_log")

# leaves
w(A("models/block/veinwood_leaves.json"), {"parent": "minecraft:block/leaves", "textures": {"all": f"{NS}:block/veinwood_leaves"}})
single("veinwood_leaves"); item_block("veinwood_leaves")

# cross plants
for n in ("crystal_cluster", "astral_bloom", "veinwood_sapling"):
    w(A(f"models/block/{n}.json"), {"parent": "minecraft:block/cross", "textures": {"cross": f"{NS}:block/{n}"}})
    item_flat(n)
single("astral_bloom"); single("veinwood_sapling")
m = f"{NS}:block/crystal_cluster"
w(A("blockstates/crystal_cluster.json"), {"variants": {
    "facing=up": {"model": m},
    "facing=down": {"model": m, "x": 180},
    "facing=north": {"model": m, "x": 90},
    "facing=east": {"model": m, "x": 90, "y": 90},
    "facing=south": {"model": m, "x": 90, "y": 180},
    "facing=west": {"model": m, "x": 90, "y": 270}}})

# energy root: flat 1px ground cover
w(A("models/block/energy_root.json"), {"textures": {"root": f"{NS}:block/energy_root", "particle": f"{NS}:block/energy_root"},
    "elements": [{"from": [0, 0, 0], "to": [16, 0.5, 16], "shade": False,
                  "faces": {"up": {"texture": "#root", "tintindex": -1}, "down": {"texture": "#root"}}}]})
single("energy_root"); item_flat("energy_root")

# altar (non-cubic, hand-built from cuboids)
def box(f, t, faces):
    return {"from": f, "to": t, "faces": faces}
def all_faces(tex="#side", up=None, down=None):
    return {k: {"texture": tex} for k in ("north", "south", "east", "west")} | {"up": {"texture": up or tex}, "down": {"texture": down or "#bottom"}}
els = [
    box([0, 0, 0], [16, 4, 16], all_faces("#side", "#top")),
    box([0, 4, 0], [3, 12, 3], all_faces("#side", "#top")), box([13, 4, 0], [16, 12, 3], all_faces("#side", "#top")),
    box([0, 4, 13], [3, 12, 16], all_faces("#side", "#top")), box([13, 4, 13], [16, 12, 16], all_faces("#side", "#top")),
    box([3, 4, 3], [13, 9, 13], all_faces("#side", "#top")),
    box([2, 9, 2], [14, 11, 4], all_faces("#side", "#top")), box([2, 9, 12], [14, 11, 14], all_faces("#side", "#top")),
    box([2, 9, 4], [4, 11, 12], all_faces("#side", "#top")), box([12, 9, 4], [14, 11, 12], all_faces("#side", "#top")),
    box([4, 9, 4], [12, 10, 12], {"up": {"texture": "#core"}}),
]
w(A("models/block/sacrifice_altar.json"), {"textures": {
    "side": f"{NS}:block/sacrifice_altar_side", "top": f"{NS}:block/sacrifice_altar_top",
    "bottom": f"{NS}:block/sacrifice_altar_bottom", "core": f"{NS}:block/sacrifice_altar_core",
    "particle": f"{NS}:block/sacrifice_altar_side"}, "elements": els})
single("sacrifice_altar"); item_block("sacrifice_altar")

# items
w(A("models/item/soul_essence.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/soul_essence"}})
item_flat("resonance_crystal", "item")

# particles / sounds
for p in ("soul_wisp", "blood_mote"):
    w(A(f"particles/{p}.json"), {"textures": [f"{NS}:{p}"]})
snd = ["altar_deposit", "altar_withdraw", "altar_tier_up", "altar_ambient", "altar_influence", "soul_extract"]
w(A("sounds.json"), {s: {"subtitle": f"subtitles.{NS}.{s}", "sounds": [f"{NS}:{s}"]} for s in snd})

# ------------------------------------------------------------------ loot tables
def loot_self(name, item=None):
    w(D(f"loot_tables/blocks/{name}.json"), {"type": "minecraft:block", "pools": [{
        "rolls": 1.0, "bonus_rolls": 0.0,
        "entries": [{"type": "minecraft:item", "name": f"{NS}:{item or name}"}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

for n in ("sacrifice_altar", "crystal_rock", "polished_crystal_rock", "ritual_rune_block", "distorted_earth",
          "energy_root", "astral_bloom", "veinwood_log", "veinwood_planks", "veinwood_sapling"):
    loot_self(n)
loot_self("attuned_crystal_rock", "crystal_rock")
loot_self("attuned_earth", "distorted_earth")

SILK = {"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}
SHEARS = {"condition": "minecraft:match_tool", "predicate": {"items": ["minecraft:shears"]}}
w(D("loot_tables/blocks/crystal_cluster.json"), {"type": "minecraft:block", "pools": [{
    "rolls": 1.0, "bonus_rolls": 0.0,
    "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": f"{NS}:crystal_cluster", "conditions": [SILK]},
        {"type": "minecraft:item", "name": f"{NS}:resonance_crystal", "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1.0, "max": 3.0}},
            {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
            {"function": "minecraft:explosion_decay"}]}]}]}]})
w(D("loot_tables/blocks/veinwood_leaves.json"), {"type": "minecraft:block", "pools": [
    {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": f"{NS}:veinwood_leaves", "conditions": [{"condition": "minecraft:alternative", "terms": [SHEARS, SILK]}]},
        {"type": "minecraft:item", "name": f"{NS}:veinwood_sapling", "conditions": [
            {"condition": "minecraft:survives_explosion"},
            {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune", "chances": [0.05, 0.0625, 0.083333336, 0.1]}]}]}]},
    {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:inverted", "term": {"condition": "minecraft:alternative", "terms": [SHEARS, SILK]}}],
     "entries": [{"type": "minecraft:item", "name": "minecraft:stick", "functions": [
         {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1.0, "max": 2.0}},
         {"function": "minecraft:explosion_decay"}],
         "conditions": [{"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune", "chances": [0.02, 0.022222223, 0.025, 0.033333335, 0.1]}]}]}]})

# ------------------------------------------------------------------ recipes
def item(n): return {"item": f"{NS}:{n}"}
w(D("recipes/veinwood_planks.json"), {"type": "minecraft:crafting_shapeless", "ingredients": [item("veinwood_log")], "result": {"item": f"{NS}:veinwood_planks", "count": 4}})
w(D("recipes/polished_crystal_rock.json"), {"type": "minecraft:crafting_shaped", "pattern": ["RR", "RR"], "key": {"R": item("crystal_rock")}, "result": {"item": f"{NS}:polished_crystal_rock", "count": 4}})
w(D("recipes/ritual_rune_block.json"), {"type": "minecraft:crafting_shaped", "pattern": ["PPP", "PCP", "PPP"], "key": {"P": item("polished_crystal_rock"), "C": item("resonance_crystal")}, "result": {"item": f"{NS}:ritual_rune_block", "count": 8}})
w(D("recipes/sacrifice_altar.json"), {"type": "minecraft:crafting_shaped", "pattern": ["CRC", "PPP", "PPP"], "key": {"C": item("resonance_crystal"), "R": item("ritual_rune_block"), "P": item("polished_crystal_rock")}, "result": {"item": f"{NS}:sacrifice_altar", "count": 1}})

# ------------------------------------------------------------------ tags
def tag(path, values, ns_dir="minecraft"):
    w(f"data/{ns_dir}/tags/{path}.json", {"replace": False, "values": values})

L = lambda *n: [f"{NS}:{x}" for x in n]
# NOTE: minecraft:mineable/pickaxe already exists in the base mod -> merged copy lives in patches/ (see INTEGRATION_GUIDE)
tag("blocks/mineable/pickaxe", L("sacrifice_altar", "crystal_rock", "polished_crystal_rock", "ritual_rune_block", "attuned_crystal_rock", "crystal_cluster"))
tag("blocks/mineable/shovel", L("distorted_earth", "attuned_earth"))
tag("blocks/mineable/axe", L("veinwood_log", "veinwood_planks"))
tag("blocks/mineable/hoe", L("veinwood_leaves"))
tag("blocks/logs", L("veinwood_log")); tag("items/logs", L("veinwood_log"))
tag("blocks/leaves", L("veinwood_leaves")); tag("items/leaves", L("veinwood_leaves"))
tag("blocks/saplings", L("veinwood_sapling")); tag("items/saplings", L("veinwood_sapling"))
tag("blocks/planks", L("veinwood_planks")); tag("items/planks", L("veinwood_planks"))
tag("blocks/altar_influence_ground", ["minecraft:end_stone"], NS)
for c in ("rock", "crystal", "flora", "earth", "ritual"):
    tag(f"blocks/altar_env/{c}", [], NS)
tag("items/soul_harvesters", [], NS)

# ------------------------------------------------------------------ worldgen
w(D("worldgen/configured_feature/crystal_rock_ore.json"), {"type": "minecraft:ore", "config": {
    "size": 28, "discard_chance_on_air_exposure": 0.0,
    "targets": [{"target": {"predicate_type": "minecraft:block_match", "block": "minecraft:end_stone"}, "state": {"Name": f"{NS}:crystal_rock"}}]}})
for n in ("distorted_soil", "crystal_outcrop", "astral_vegetation", "veinwood_tree"):
    w(D(f"worldgen/configured_feature/{n}.json"), {"type": f"{NS}:{n}", "config": {}})
BIOME = {"type": "minecraft:biome"}
SURF = [{"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, BIOME]
w(D("worldgen/placed_feature/crystal_rock_ore.json"), {"feature": f"{NS}:crystal_rock_ore", "placement": [
    {"type": "minecraft:count", "count": 16}, {"type": "minecraft:in_square"},
    {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": 0}, "max_inclusive": {"absolute": 100}}}, BIOME]})
w(D("worldgen/placed_feature/distorted_soil.json"), {"feature": f"{NS}:distorted_soil", "placement": [{"type": "minecraft:count", "count": 5}] + SURF})
w(D("worldgen/placed_feature/crystal_outcrop.json"), {"feature": f"{NS}:crystal_outcrop", "placement": [{"type": "minecraft:rarity_filter", "chance": 3}] + SURF})
w(D("worldgen/placed_feature/astral_vegetation.json"), {"feature": f"{NS}:astral_vegetation", "placement": [{"type": "minecraft:count", "count": 12}] + SURF})

# ------------------------------------------------------------------ lang (namespace learningbook_altar: keys are global, no clash with base lang files)
ru = {
    "block.learningbook.sacrifice_altar": "Алтарь жертвоприношения",
    "block.learningbook.crystal_rock": "Кристаллическая порода",
    "block.learningbook.polished_crystal_rock": "Полированная кристаллическая порода",
    "block.learningbook.ritual_rune_block": "Древний ритуальный блок",
    "block.learningbook.attuned_crystal_rock": "Пропитанная кристаллическая порода",
    "block.learningbook.distorted_earth": "Искажённая земля",
    "block.learningbook.attuned_earth": "Пропитанная земля",
    "block.learningbook.crystal_cluster": "Кристаллический нарост",
    "block.learningbook.energy_root": "Энергетический корень",
    "block.learningbook.astral_bloom": "Жильный цветок",
    "block.learningbook.veinwood_log": "Жильное бревно",
    "block.learningbook.veinwood_planks": "Жильные доски",
    "block.learningbook.veinwood_leaves": "Жильная листва",
    "block.learningbook.veinwood_sapling": "Жильный саженец",
    "item.learningbook.soul_essence": "Эссенция души",
    "item.learningbook.soul_essence.typed": "Эссенция: %s",
    "item.learningbook.resonance_crystal": "Резонансный кристалл",
    "tooltip.learningbook.soul_essence": "Нажмите ПКМ по алтарю жертвоприношения, чтобы отдать душу.",
    "tooltip.learningbook.soul_essence.value": "Ценность: %s",
    "soul.learningbook.ember": "Слабая душа",
    "soul.learningbook.fury": "Яростная душа",
    "soul.learningbook.veil": "Сумеречная душа",
    "soul.learningbook.titan": "Великая душа",
    "soul.learningbook.unknown": "Неведомая душа",
    "altar.learningbook.tier.0": "Не подготовлено",
    "altar.learningbook.tier.1": "Частично подготовлено",
    "altar.learningbook.tier.2": "Хорошо подготовлено",
    "altar.learningbook.tier.3": "Идеально подготовлено",
    "altar.learningbook.hud.title": "Алтарь жертвоприношения",
    "altar.learningbook.hud.place": "Место: %s (%s)",
    "altar.learningbook.hud.energy": "Энергия: %s / %s",
    "altar.learningbook.hud.souls": "Души:",
    "altar.learningbook.hud.no_souls": "Души: пусто",
    "altar.learningbook.hud.influence": "Влияние: %s / %s",
    "altar.learningbook.hud.saturated": "Влияние исчерпало себя",
    "altar.learningbook.hud.dormant": "Влияние спит (мало энергии)",
    "altar.learningbook.cat.rock": "Порода", "altar.learningbook.cat.crystal": "Кристаллы",
    "altar.learningbook.cat.flora": "Растения", "altar.learningbook.cat.earth": "Земля", "altar.learningbook.cat.ritual": "Ритуал",
    "message.learningbook.altar.deposit": "Алтарь принял души: %s × %s",
    "message.learningbook.altar.full": "Алтарь не вмещает больше таких душ.",
    "message.learningbook.altar.withdraw": "Вы забрали душу: %s",
    "message.learningbook.altar.empty": "В алтаре нет душ.",
    "message.learningbook.altar.tier_up": "Алтарь пробуждается: %s",
    "message.learningbook.altar.harvest": "Вы извлекли душу: %s",
    "subtitles.learningbook.altar_deposit": "Алтарь принимает душу",
    "subtitles.learningbook.altar_withdraw": "Алтарь отпускает душу",
    "subtitles.learningbook.altar_tier_up": "Алтарь пробуждается",
    "subtitles.learningbook.altar_ambient": "Алтарь гудит",
    "subtitles.learningbook.altar_influence": "Земля искажается",
    "subtitles.learningbook.soul_extract": "Душа извлечена",
    "command.learningbook.altar.no_altar": "Рядом нет алтаря жертвоприношения (радиус 10).",
    "command.learningbook.altar.given": "Выдано душ: %s × %s",
    "command.learningbook.altar.energy": "Энергия алтаря: %s",
    "command.learningbook.altar.scan": "Место: %s, очки: %s. Порода %s, кристаллы %s, растения %s, земля %s, ритуал %s",
    "command.learningbook.altar.bad_soul": "Неизвестный тип души: %s",
}
en = {
    "block.learningbook.sacrifice_altar": "Altar of Sacrifice",
    "block.learningbook.crystal_rock": "Crystal Rock",
    "block.learningbook.polished_crystal_rock": "Polished Crystal Rock",
    "block.learningbook.ritual_rune_block": "Ancient Ritual Block",
    "block.learningbook.attuned_crystal_rock": "Attuned Crystal Rock",
    "block.learningbook.distorted_earth": "Distorted Earth",
    "block.learningbook.attuned_earth": "Attuned Earth",
    "block.learningbook.crystal_cluster": "Crystal Growth",
    "block.learningbook.energy_root": "Energy Root",
    "block.learningbook.astral_bloom": "Vein Bloom",
    "block.learningbook.veinwood_log": "Veinwood Log",
    "block.learningbook.veinwood_planks": "Veinwood Planks",
    "block.learningbook.veinwood_leaves": "Veinwood Leaves",
    "block.learningbook.veinwood_sapling": "Veinwood Sapling",
    "item.learningbook.soul_essence": "Soul Essence",
    "item.learningbook.soul_essence.typed": "Essence: %s",
    "item.learningbook.resonance_crystal": "Resonance Crystal",
    "tooltip.learningbook.soul_essence": "Right-click an Altar of Sacrifice to offer the soul.",
    "tooltip.learningbook.soul_essence.value": "Value: %s",
    "soul.learningbook.ember": "Lesser Soul", "soul.learningbook.fury": "Furious Soul",
    "soul.learningbook.veil": "Twilight Soul", "soul.learningbook.titan": "Great Soul", "soul.learningbook.unknown": "Unknown Soul",
    "altar.learningbook.tier.0": "Unprepared", "altar.learningbook.tier.1": "Partially prepared",
    "altar.learningbook.tier.2": "Well prepared", "altar.learningbook.tier.3": "Perfectly prepared",
    "altar.learningbook.hud.title": "Altar of Sacrifice",
    "altar.learningbook.hud.place": "Site: %s (%s)",
    "altar.learningbook.hud.energy": "Energy: %s / %s",
    "altar.learningbook.hud.souls": "Souls:",
    "altar.learningbook.hud.no_souls": "Souls: none",
    "altar.learningbook.hud.influence": "Influence: %s / %s",
    "altar.learningbook.hud.saturated": "Influence has run its course",
    "altar.learningbook.hud.dormant": "Influence dormant (low energy)",
    "altar.learningbook.cat.rock": "Rock", "altar.learningbook.cat.crystal": "Crystals",
    "altar.learningbook.cat.flora": "Flora", "altar.learningbook.cat.earth": "Earth", "altar.learningbook.cat.ritual": "Ritual",
    "message.learningbook.altar.deposit": "The altar accepts souls: %s x %s",
    "message.learningbook.altar.full": "The altar cannot hold any more of these souls.",
    "message.learningbook.altar.withdraw": "You take back a soul: %s",
    "message.learningbook.altar.empty": "The altar holds no souls.",
    "message.learningbook.altar.tier_up": "The altar awakens: %s",
    "message.learningbook.altar.harvest": "You extract a soul: %s",
    "subtitles.learningbook.altar_deposit": "Altar accepts a soul",
    "subtitles.learningbook.altar_withdraw": "Altar releases a soul",
    "subtitles.learningbook.altar_tier_up": "Altar awakens",
    "subtitles.learningbook.altar_ambient": "Altar hums",
    "subtitles.learningbook.altar_influence": "Ground warps",
    "subtitles.learningbook.soul_extract": "Soul extracted",
    "command.learningbook.altar.no_altar": "No altar of sacrifice within 10 blocks.",
    "command.learningbook.altar.given": "Given souls: %s x %s",
    "command.learningbook.altar.energy": "Altar energy: %s",
    "command.learningbook.altar.scan": "Site: %s, score: %s. Rock %s, crystal %s, flora %s, earth %s, ritual %s",
    "command.learningbook.altar.bad_soul": "Unknown soul type: %s",
}
w("assets/learningbook_altar/lang/ru_ru.json", ru)
w("assets/learningbook_altar/lang/en_us.json", en)

w("fabric.mod.json", {
    "schemaVersion": 1, "id": "learningbook_altar", "version": "1.0.0", "name": "Learning Book: Altar of Sacrifice",
    "description": "Алтарь жертвоприношения, души, кристаллическая порода, жильные деревья и влияние на окружающий мир (модуль для интеграции).",
    "authors": [], "license": "All-Rights-Reserved", "environment": "*",
    "entrypoints": {"main": ["com.example.learningbook.altar.AltarModule"], "client": ["com.example.learningbook.altar.client.AltarClient"]},
    "depends": {"fabricloader": ">=0.14.21", "minecraft": "~1.20.1", "java": ">=17", "fabric-api": "*"},
})
print("data ok")
