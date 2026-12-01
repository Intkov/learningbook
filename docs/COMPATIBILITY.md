# COMPATIBILITY

| Параметр | Значение | Источник |
|---|---|---|
| Minecraft | 1.20.1 (`~1.20.1`) | fabric.mod.json основного мода |
| Java | 17+ (`compatibilityLevel JAVA_17`) | основной мод; в среде разработки только JRE 21 без javac-JDK |
| Загрузчик | Fabric Loader ≥ 0.14.21 | основной мод |
| Зависимости | Fabric API (модули: biome v1, command v2, entity events v1, item group v1, particle v1, rendering v1, block render layer v1, item v1) | код модуля |
| Маппинги кода модуля | Yarn 1.20.1+build.10 | исходник основного мода — intermediary, см. INTEGRATION_GUIDE §0 |
| Миксины | не используются | — |

## Точки интеграции с основным модом
- `LearningBookMod.onInitialize()` и `LearningBookClient.onInitializeClient()` — по одной строке.
- Творческая вкладка `learningbook:main` — через событие, без правок.
- Биом `learningbook:astral` — Fabric Biome API (JSON биома не меняется). Измерение/тип измерения не меняются.
- Тег `minecraft:mineable/pickaxe` — единственный слияемый файл.
- Оружие душ — тег предметов `learningbook:soul_harvesters` / интерфейсы `SoulHarvester`, `SoulCarrier`.

## Потенциальные конфликты
- Пустой биом Астрала не имел фич; если другая сессия добавит растительность в JSON биома, тип/плотность деревьев регулируется `treeChance` и placed-feature `astral_vegetation` (12 попыток на чанк).
- Арена прибытия (`AstralRealm.ensureArrival`) очищает 11×9×11 над `PortalTravel.ARRIVAL` и ставит метеорит; фичи модуля работают только на end_stone/своих блоках, метеорит и портал не затрагивают.
- Влияние алтаря не затрагивает `meteorite`, `star_core`, портал, пьедестал и любые блоки с BlockEntity.
- Деревья/выступы генерируются только внутри региона 3×3 чанка (смещение ≤ 7 блоков).

## Известные ограничения
См. INTEGRATION_GUIDE §8–9. Главное: модуль не собирался и не запускался в Minecraft.
