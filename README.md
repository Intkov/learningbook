# Learning Book (Fabric 1.20.1)

Сборка: `./gradlew build` (JDK 17+; подойдёт JDK 21). Готовый jar — в `build/libs/learningbook-<версия>.jar`.
Нужен Fabric API 0.92.2+1.20.1. История версий и правила: `CHANGELOG.md`.

## Проверка V главы без прохождения пустых глав (оператор)
```
/learningbook chapter5 ready      — считать условия V главы выполненными; откройте книгу → анимация
/learningbook unlock all          — открыть рецепты кристального оружия
/learningbook complete sacrifice  — пройти все изучения V главы
/learningbook chapter5 reset      — сбросить (достижение и тестовый флаг)
```
