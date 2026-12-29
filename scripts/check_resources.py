import json, sys
from pathlib import Path

MOD = "butterflies"  # your mod ID
ROOTS = [Path("src/main/resources"), Path("src/generated/resources")]
IGNORE_LIST = ["block.butterflies.bottled_butterfly",
               "block.butterflies.bottled_caterpillar",
               "block.butterflies.bottled_caterpillar",
               "block.butterflies.bottled_larva",
               "block.butterflies.bottled_larva",
               "block.butterflies.bottled_moth",
               "block.butterflies.bottled_moth",
               "item.butterflies.butterfly_net_fireproof",
               "item.butterflies.butterfly_scroll",
               "item.butterflies.empty",
               "item.butterflies.moth_scroll"]

def exists(rel: str) -> bool:
    return any((r / rel).exists() for r in ROOTS)

lang = {}
for r in ROOTS:
    p = r / f"assets/{MOD}/lang/en_us.json"
    if p.exists():
        lang.update(json.loads(p.read_text(encoding="utf8")))

errors = []
for key in lang:
    if key in IGNORE_LIST:
        continue

    kind, _, rest = key.partition(".")
    ns, _, name = rest.partition(".")
    if ns != MOD or "." in name:
        continue
    if kind == "item" and not exists(f"assets/{MOD}/models/item/{name}.json"):
        errors.append(f"{key}: no item model")
    if kind == "block":
        if not exists(f"assets/{MOD}/blockstates/{name}.json"):
            errors.append(f"{key}: no blockstate")
        if not exists(f"data/{MOD}/loot_tables/blocks/{name}.json"):
            errors.append(f"{key}: no loot table")

for r in ROOTS:
    for model in (r / f"assets/{MOD}/models").rglob("*.json"):
        for tex in json.loads(model.read_text(encoding="utf8")).get("textures", {}).values():
            if tex.startswith("#"):
                continue
            ns, _, path = tex.rpartition(":")
            if (ns or "minecraft") == MOD and not exists(f"assets/{MOD}/textures/{path}.png"):
                errors.append(f"{model.name}: missing texture {tex}")

print("\n".join(errors) or "OK")
sys.exit(1 if errors else 0)
