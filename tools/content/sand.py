"""Build sand resources from vanilla texture UVs and audited 1.21.1 recipes."""
from catalog import NS

SAND = "seaweed_sand"
HOLE = "seaweed_sand_with_air_hole"


def sand_resources(gen, catalog, put):
    data = gen / "data"
    assets = gen / "assets" / NS
    blocks = [NS + ":" + name for name in (SAND, HOLE)]
    for name in ("minecraft:block/sand", "minecraft:block/mineable/shovel", "minecraft:item/sand",
                 "minecraft:item/smelts_to_glass", "c:block/sands", "c:item/sands",
                 "c:block/sands/colorless", "c:item/sands/colorless"):
        namespace, path = name.split(":")
        values = blocks + [NS + ":seaweed_dirt", NS + ":seaweed_gravel", NS + ":seaweed_stone"] if path == "block/mineable/shovel" else blocks
        put(data / namespace / "tags" / (path + ".json"), {"values": values})

    put(data / NS / "tags/item/plain_sand.json", {"values": ["minecraft:sand", *blocks]})
    colors = "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black"
    for name in ["sandstone", "tnt", *(color + "_concrete_powder" for color in colors.split())]:
        recipe = catalog.recipes.get("minecraft:" + name)
        if not recipe:
            raise ValueError("Missing Minecraft recipe reference: " + name)
        def adapt(value):
            if value == {"item": "minecraft:sand"}:
                return {"tag": NS + ":plain_sand"}
            if isinstance(value, list):
                return [adapt(item) for item in value]
            if isinstance(value, dict):
                return {key: adapt(item) for key, item in value.items()}
            return value
        put(data / NS / "recipe" / ("seaweed_sand_" + name + ".json"), adapt(recipe))

    def layer(bottom, top, texture, ends):
        faces = {side: {"texture": texture, "cullface": side} for side in ("north", "south", "east", "west")}
        faces.update(ends)
        return {"from": [0, bottom, 0], "to": [16, top, 16], "faces": faces}

    for name in (SAND, HOLE):
        model = NS + ":block/" + name
        put(assets / "blockstates" / (name + ".json"), {"multipart": [
            {"apply": {"model": model}},
            {"when": {"film": "true"}, "apply": {"model": NS + ":block/sand_film"}}]})
        put(assets / "models/item" / (name + ".json"), {"parent": model})
        elements = [layer(0, 12, "#sand", {"down": {"texture": "#sand", "cullface": "down"}}),
                    layer(12, 16, "#edge", {"up": {"texture": "#green", "cullface": "up"}})]
        if name == HOLE:
            for x, z, size in [(5, 6, 2), (10, 9, 1), (7, 11, 1)]:
                elements.append({"from": [x, 16, z], "to": [x + size, 16.02, z + size],
                                 "faces": {"up": {"texture": "#hole", "cullface": "up"}}})
        put(assets / "models/block" / (name + ".json"), {
            "parent": "minecraft:block/block",
            "textures": {"particle": "minecraft:block/sand", "sand": "minecraft:block/sand",
                         "edge": NS + ":block/seaweed_sand_side",
                         "green": NS + ":block/seaweed_sand_top", "hole": "minecraft:block/black_concrete"},
            "elements": elements})
        put(data / NS / "loot_table/blocks" / (name + ".json"), {"type": "minecraft:block", "pools": [{
            "rolls": 1, "entries": [{"type": "minecraft:item", "name": blocks[0]}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    put(assets / "models/block/sand_film.json", {
        "render_type": "minecraft:translucent", "textures": {"water": "minecraft:block/light_blue_stained_glass"},
        "elements": [{"from": [0, 16, 0], "to": [16, 17, 16],
                      "faces": {"up": {"texture": "#water", "cullface": "up"}}}]})
