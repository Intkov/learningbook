# Required edits of existing base-mod files (everything else is additive)

The base project is obfuscated (intermediary names, e.g. `class_2378`), so patches are described, not given as diffs.

## 1. `LearningBookMod.onInitialize()` (src/com/example/learningbook/LearningBookMod.java)
Add as the LAST statement (after `Research.init();`):
```java
com.example.learningbook.altar.AltarModule.init();   // idempotent
```
No other change: the module adds its own entries to the existing creative tab `learningbook:main` through
`ItemGroupEvents.modifyEntriesEvent`.

## 2. `LearningBookClient.onInitializeClient()` (client/LearningBookClient.java)
Add at the end:
```java
com.example.learningbook.altar.client.AltarClient.init();   // idempotent
```

## 3. `data/minecraft/tags/blocks/mineable/pickaxe.json`
This path already exists in the base mod and cannot be merged automatically. Overwrite it with
`patches/pickaxe.merged.json` (= the 3 original entries + the module's pickaxe blocks), then DELETE the module's own
copy `src/main/resources/data/minecraft/tags/blocks/mineable/pickaxe.json` so the two do not collide.

## 4. NOT copied into the base mod
`src/main/resources/fabric.mod.json` of the module (the base mod has its own; keep the base one).
Entry points of the module (`AltarModule`, `AltarClient`) are called from the base entry points, so do not add them
to the base `fabric.mod.json`, or remove the two `init()` calls above and register them there instead (init is idempotent either way).

## 5. Files that did NOT need to change (verified against the base sources)
- `data/learningbook/worldgen/biome/astral.json` - features/spawns are attached through the Fabric biome API (`AltarWorldgen`).
- `lang/en_us.json`, `lang/ru_ru.json` of the base mod - module translations are in `assets/learningbook_altar/lang/` (translation keys are global).
- `learningbook.mixins.json` - no mixins are used.
- `sounds.json` - the base mod has none; the module's `assets/learningbook/sounds.json` is new (merge if the base ever adds one).
