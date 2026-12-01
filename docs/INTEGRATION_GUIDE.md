# INTEGRATION_GUIDE — модуль «Алтарь жертвоприношения и окружающий мир»

Документ для сессии Claude, которая интегрирует модуль в основную версию мода `learningbook`.

## 0. Главное, что нужно знать сразу

1. **Модуль НЕ компилировался.** В среде разработки нет Gradle, Loom и jar'ов Minecraft (сеть отключена). Выполнены: парсинг всех 41 Java-файлов (синтаксис корректен), валидация всех JSON, проверка перекрёстных ссылок ресурсов ↔ код. Первая задача интегратора — собрать проект и исправить возможные расхождения API (список вероятных мест в §8).
2. **Имена в коде — Yarn 1.20.1** (`net.minecraft.block.Block`, `ServerWorld`…). Исходник основного мода декомпилирован в intermediary (`class_2248`). Если основной проект собирается с Mojang-маппингами — переименуйте импорты; логика от этого не зависит.
3. **В переданном архиве НЕТ**: кристаллов, оружия для извлечения душ, системы энергии, мобов, растительности (биом `astral` пуст: `features: [[],…]`, все `spawners` пусты, генератор — `minecraft:end`). Ничего из этого не выдумывалось. Модуль приносит собственные кристаллы/энергию/души и **точки подключения** к тому, чего нет (см. §4).
4. Глава V «Искусство жертвоприношения», прогрессия, квесты, существующие главы **не тронуты**.

## 1. Структура

```
src/main/java/com/example/learningbook/altar/
  AltarModule            точка входа, init() идемпотентен, порядок регистрации
  AltarConfig            config/learningbook_altar.json (все числа баланса и лимиты)
  AltarBlocks/Items/Tags/Sounds/Particles   регистрации
  altar/   SacrificeAltarBlock(+Entity)  сам алтарь; AltarApi  фасад; AltarRitual/AltarRituals/AltarContext  точка для ритуалов; AltarCommands  /altar
  soul/    SoulType(s) реестр типов; SoulStorage; SoulCarrier; SoulHarvester; SoulHarvest (убийство → душа); SoulSources (таблица мобов); SoulHarvestEvents; SoulEssenceItem
  env/     EnvironmentScanner/Tier/Report/Category — анализ места (4 уровня)
  influence/ WorldInfluence — постепенное изменение мира
  block/   EnergyRootBlock, AstralBloomBlock, VeinwoodSaplingBlock
  world/   VeinwoodTree + 4 Feature (почва, выступ породы, растительность, дерево) + AltarWorldgen (подключение к биому через Fabric API)
  client/  AltarClient, AltarRenderer (парящий кристалл + орбы душ), AltarHud (панель при взгляде на алтарь)
src/main/resources/  assets (модели, blockstates, текстуры 32×32, звуки .ogg, частицы), data (лут, рецепты, теги, worldgen)
tools/   gen_textures.py, gen_data.py, gen_sounds.sh — воспроизводимая генерация ВСЕХ ресурсов
patches/ правки существующих файлов (PATCHES.md, pickaxe.merged.json)
```

## 2. Что подключается напрямую (без адаптации)
Всё в `altar/`, `soul/`, `env/`, `influence/`, `block/`, `world/`, `client/` и все ресурсы. Идентификаторы в пространстве `learningbook` — совпадают со стилем основного мода (`MOD_ID = "learningbook"`).

## 3. Порядок интеграции
1. Скопировать `src/main/java/.../altar` в `src/com/example/learningbook/altar` и `src/main/resources/{assets,data}` в ресурсы мода. **Не копировать** `fabric.mod.json` модуля.
2. Применить `patches/PATCHES.md` (две строки `init()` + слияние `pickaxe.json`; удалить копию тега модуля).
3. Собрать; исправить ошибки API (§8). Зависимости те же: fabric-api (используются: biome, command v2, entity events, item group, particle, rendering/client, object builder не нужен).
4. Запустить клиент, пройти чек-лист §7.
5. Только затем связывать с главой V (§5) и оружием (§4).

## 4. Подключение недостающего: оружие душ, энергия, мобы
- **Оружие.** Любой из двух способов, без правок модуля:
  a) добавить предмет оружия в тег `data/learningbook/tags/items/soul_harvesters.json` (сейчас пуст);
  b) реализовать на классе предмета `soul.SoulHarvester` (множитель шанса, `onSoulsHarvested`).
  Убийство игроком с этим предметом в главной руке → бросок шанса по `SoulSources` → `soul_essence` в инвентарь. Если оружие уже копит души внутри себя — реализуйте `SoulCarrier`, и алтарь принимает их ПКМ.
  Если у оружия собственный алгоритм убийства — вызовите `SoulHarvest.harvest(world, player, victim, tool)`.
  Шанс никогда не 100 % (потолок 95 %), зависит от типа существа (таблица в `SoulSources`, переопределяется в конфиге `soulSources`/`excludedEntities`), +4 % за уровень Добычи, `SoulHarvestEvents.MODIFY` позволяет изменить тип/число или отменить.
- **Типы душ**: `ember` (слабые: животные), `fury` (враждебные), `veil` (элита), `titan` (боссы). Новые: `SoulTypes.register(id, color, depositEnergy)` + строка в `soul.learningbook.<id>` в lang + запись в конфиге/`SoulSources`.
- **Энергия.** Существующей нет; у алтаря своя (`getEnergy/addEnergy/consumeEnergy`, ёмкость 1000×{1,2,4,8} по уровню места). Источники: взнос души (4/10/30/150 × множитель уровня) и пассивный приток 0/1/3/6 в секунду. Если в основном моде появится общая система энергии — подключайтесь через `AltarApi`/методы BE.
- **Кристаллы.** Существующих нет, поэтому созданы `crystal_rock`, `crystal_cluster` (сине-красные), `resonance_crystal`. Если в основном моде есть свои кристаллы/блоки, добавьте их в блок-теги `learningbook:altar_env/{rock,crystal,flora,earth,ritual}` — каждый даст 1 очко категории.
- **Мобы Астрала.** Спавнеров нет и мобов мода нет. По умолчанию (`addAstralSpawns: true`) через Fabric API в биом добавлены эндермены (вес 10, группы 1–2), чтобы игровой цикл «охота в Астрале» работал. Отключается в конфиге; собственных мобов добавит другая сессия.

## 5. Точки подключения главы V и ритуалов
- `AltarRituals.register(AltarRitual)`: `id`, `minTier()` (UNPREPARED/PARTIAL/GOOD/PERFECT), `soulCost()`, `energyCost()`, `canStart(ctx)`, `perform(ctx)`. Атомарная проверка и списание — в `AltarRituals.attempt(id, altar, player)`. Конкретных ритуалов модуль **не содержит**.
- Открытие рецепта алтаря/чертежей через исследование: рецепт `sacrifice_altar` сейчас доступен всегда. Привязку к `Research`/advancements выполняет интегратор (например, условие в рецепте или advancement-ограничение).
- `AltarApi.at/near/souls/consumeSouls/consumeEnergy/tier` — для проверок глав/достижений.

## 6. Конфликты идентификаторов и ресурсов
- Новые id блоков: sacrifice_altar, crystal_rock, polished_crystal_rock, ritual_rune_block, attuned_crystal_rock, distorted_earth, attuned_earth, crystal_cluster, energy_root, astral_bloom, veinwood_{log,planks,leaves,sapling}; предметы soul_essence, resonance_crystal. С существующими (`research_book, portal_pedestal, meteorite, star_core, astral_*`) пересечений нет.
- Конфликтный путь ровно один: `data/minecraft/tags/blocks/mineable/pickaxe.json` (см. PATCHES.md). Остальные теги `minecraft:*` в основном моде отсутствуют (merge не нужен).
- Переводы лежат в `assets/learningbook_altar/lang/` (ключи глобальны, файлы основного мода не затрагиваются).
- Сохранение: данные живут в NBT блока-сущности (`Souls`, `Energy`, `Tier`, `Score`, `Cats`, `Converted`) — отдельной регистрации не нужно. Неизвестные типы душ сохраняются, не теряются.
- Рецепты: veinwood_planks, polished_crystal_rock, ritual_rune_block, sacrifice_altar (цепочка от добычи породы и кристаллов — без привязки к существующим предметам).

## 7. Чек-лист проверки после сборки
1. Запуск без ошибок регистрации; в творческой вкладке «Learning Book» появились блоки, `resonance_crystal`, 4 вида `soul_essence`.
2. `/altar souls fury 20` → ПКМ эссенцией по алтарю: души приняты, энергия выросла, HUD при взгляде на алтарь показывает запас; выход из мира/перезапуск — значения сохранились.
3. Пустая рука ПКМ — строка «Место/Энергия»; Shift+ПКМ пустой рукой — возврат души. Сломать алтарь — души выпали эссенцией.
4. Построить рядом породу/кристаллы/землю/растения/руну → `/altar scan`: уровни 0→3 (порог 6 / 20+3 категории / 40+4 категории из макс. 56).
5. `/altar energy 800` → вокруг постепенно появляются искажённая земля, корни, цветы, пропитанная порода, наросты; радиус ≤ 4/6/8/10 по уровню, не более 1–3 блоков за шаг; чужие/укрытые блоки не меняются; после 600 изменений — «влияние исчерпало себя».
6. Новый мир, `/execute in learningbook:astral run tp`: выступы породы, руда, почвенные пятна, цветы, корни, деревья (≈20 % попыток растительности — `treeChance`). Саженец растёт без света (случайный тик), костная мука работает.
7. Оружие: добавить предмет в тег, убить моба в Астрале — эссенция выпадает не каждый раз.

## 8. Вероятные места расхождений API (не проверено компиляцией)
`AbstractBlock.Settings.create()` (в 1.20.1 берётся из основного кода: `method_9637()` без аргументов; альтернатива `FabricBlockSettings.create()`), `Settings.offset(OffsetType)`, `ModelTransformationMode` в рендерере, `ChunkManager.isChunkLoaded(int,int)`, `ServerLivingEntityEvents.AFTER_DEATH`, `CommandRegistrationCallback` (v2), `FabricItemGroupEntries`, `PlayerInventory.offerOrDrop`, `SaplingGenerator.getTreeFeature(Random, boolean)`, `BlockEntityType.Builder.create(...).build(null)`, `PlantBlock.canPlantOnTop`. Все мелкие и локальные.

## 9. Известные ограничения
- Влияние меняет любой `end_stone`, открытый небу/воздуху в радиусе (игрок не может пометить свой end_stone как «неприкосновенный» — защита: нужен воздух сверху и ограничение радиуса/числа). При необходимости уберите `end_stone` из тега `altar_influence_ground`.
- Листва `veinwood_leaves` ставится с `persistent=true` (не опадает), чтобы не зависеть от пересчёта дистанции при генерации.
- Звуки синтезированы (ffmpeg), при желании замените файлы в `assets/learningbook/sounds/` с теми же именами.
- Энергия при разрушении алтаря теряется; души возвращаются.
