# DTracker UI/UX Improvements Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Сделать заметный редизайн приложения без поломки базовой архитектуры экранов, улучшив скорость действий в бою, доступность и визуальную целостность.

**Architecture:** Реализация идет волнами: сначала фундамент и навигация, затем боевой экран, затем формы/обратная связь/a11y, после этого полировка и отдельная волна адаптации UI-тестов. Ключевая стратегия: минимально инвазивные изменения структуры, максимальная стандартизация UI-паттернов через токены и переиспользуемые компоненты.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Android UI Tests (androidTest), Navigation Compose.

---

## File Structure

### Existing files to modify
- `app/src/main/java/com/example/dtracker/MainActivity.kt`
- `app/src/main/java/com/example/dtracker/presentation/navigation/AppNavHost.kt`
- `app/src/main/java/com/example/dtracker/presentation/currentbattle/CurrentBattleScreen.kt`
- `app/src/main/java/com/example/dtracker/presentation/allbattles/AllBattlesScreen.kt`
- `app/src/main/java/com/example/dtracker/presentation/players/PlayersScreen.kt`
- `app/src/main/java/com/example/dtracker/presentation/bestiary/NpcsScreen.kt`
- `app/src/main/java/com/example/dtracker/presentation/players/CreatePlayerScreen.kt`
- `app/src/main/java/com/example/dtracker/presentation/bestiary/CreateNpcScreen.kt`
- `app/src/main/java/com/example/dtracker/ui/theme/Theme.kt`
- `app/src/main/java/com/example/dtracker/ui/theme/Type.kt`
- `app/src/main/java/com/example/dtracker/ui/theme/Color.kt`
- `app/src/main/res/values/strings.xml`

### New files to create
- `app/src/main/java/com/example/dtracker/ui/theme/Tokens.kt`
- `app/src/main/java/com/example/dtracker/ui/components/DTrackerTopBar.kt`
- `app/src/main/java/com/example/dtracker/ui/components/AppListItem.kt`
- `app/src/main/java/com/example/dtracker/ui/components/EmptyState.kt`
- `app/src/main/java/com/example/dtracker/ui/components/NumberField.kt`
- `app/src/main/java/com/example/dtracker/ui/components/BattleParticipantRow.kt`
- `docs/superpowers/specs/2026-04-27-ui-ux-improvements-design.md`

---

## Master Plan by Waves

### Wave 1: Foundation + Navigation

**Outcome:** Единая визуальная база, безопасные отступы, понятная нижняя навигация с иконками и семантикой.

- [ ] **Step 1: Create and validate design spec**
  - Create: `docs/superpowers/specs/2026-04-27-ui-ux-improvements-design.md`
  - Add concise sections: scope, non-goals, wave boundaries, a11y baseline, acceptance criteria.
  - Run: `./gradlew :app:tasks`
  - Expected: Gradle project tasks list, no config errors.

- [ ] **Step 2: Add UI tokens foundation**
  - Create: `app/src/main/java/com/example/dtracker/ui/theme/Tokens.kt`
  - Include: spacing scale, corner radii, elevations, content paddings.
  - Modify: `Theme.kt` to expose tokens via composition local or static object.
  - Run: `./gradlew :app:compileDebugKotlin`
  - Expected: compile success.

- [ ] **Step 3: Expand typography and color roles**
  - Modify: `Type.kt`, `Color.kt`, `Theme.kt`
  - Add explicit hierarchy for title/subtitle/body/supporting/error text.
  - Preserve readability for dark and dynamic color scenarios.
  - Run: `./gradlew :app:lintDebug`
  - Expected: no new critical lint issues.

- [ ] **Step 4: Add navigation icons and semantics**
  - Modify: `AppNavHost.kt`
  - Add `icon` for each `NavigationBarItem`.
  - Add stable `contentDescription` and selection semantics.
  - Keep existing routes and existing `testTag` behavior intact where possible.
  - Run: `./gradlew :app:compileDebugKotlin`
  - Expected: compile success.

- [ ] **Step 5: Introduce insets policy**
  - Modify: `MainActivity.kt`, `AppNavHost.kt`, list screens.
  - Ensure `Scaffold` content and IME/navigation bar paddings are consistently applied.
  - Run: `./gradlew :app:connectedDebugAndroidTest`
  - Expected: no crash related to insets/system bars.

- [ ] **Step 6: Commit wave**
  - Run:
    - `git add docs/superpowers/specs/2026-04-27-ui-ux-improvements-design.md`
    - `git add app/src/main/java/com/example/dtracker/ui/theme/Tokens.kt`
    - `git add app/src/main/java/com/example/dtracker/ui/theme/Theme.kt app/src/main/java/com/example/dtracker/ui/theme/Type.kt app/src/main/java/com/example/dtracker/ui/theme/Color.kt`
    - `git add app/src/main/java/com/example/dtracker/presentation/navigation/AppNavHost.kt app/src/main/java/com/example/dtracker/MainActivity.kt`
    - `git commit -m "feat(ui): add foundation tokens and navigation semantics"`

---

### Wave 2: Battle UX Core

**Outcome:** Боевые действия быстрее и безопаснее, визуальная иерархия ясная, активный ход и HP считываются мгновенно.

- [ ] **Step 1: Add reusable battle row component**
  - Create: `app/src/main/java/com/example/dtracker/ui/components/BattleParticipantRow.kt`
  - Include: highlighted active turn, concise HP presentation, state badge/chip.
  - Add hooks for action callbacks and semantics labels.
  - Run: `./gradlew :app:compileDebugKotlin`
  - Expected: compile success.

- [ ] **Step 2: Refactor CurrentBattleScreen hierarchy**
  - Modify: `CurrentBattleScreen.kt`
  - Move repeated row UI into `BattleParticipantRow`.
  - Reorder actions: primary combat actions near participants, secondary actions less prominent.
  - Add stronger visual distinction for destructive/secondary actions.
  - Run: `./gradlew :app:lintDebug`
  - Expected: no new severe accessibility warnings.

- [ ] **Step 3: Improve participant selection flows**
  - Modify: `CurrentBattleScreen.kt`
  - Make selection model explicit: selected item visible before confirmation.
  - Normalize dialog action hierarchy: dismiss as `TextButton`, confirm as primary.
  - Run: `./gradlew :app:compileDebugKotlin`
  - Expected: compile success.

- [ ] **Step 4: Add user feedback on combat actions**
  - Modify: `CurrentBattleScreen.kt`
  - Show concise feedback after apply damage/heal/next turn.
  - Ensure messages are readable and localizable.
  - Run: `./gradlew :app:connectedDebugAndroidTest`
  - Expected: combat flow remains stable in instrumentation run.

- [ ] **Step 5: Commit wave**
  - Run:
    - `git add app/src/main/java/com/example/dtracker/ui/components/BattleParticipantRow.kt`
    - `git add app/src/main/java/com/example/dtracker/presentation/currentbattle/CurrentBattleScreen.kt`
    - `git commit -m "feat(battle-ui): redesign combat flow hierarchy and participant rows"`

---

### Wave 3: Forms + Feedback + A11y

**Outcome:** Формы быстрее заполняются, сообщения об ошибках и состоянии становятся предсказуемыми, базовая доступность закрыта.

- [ ] **Step 1: Extract reusable number field**
  - Create: `app/src/main/java/com/example/dtracker/ui/components/NumberField.kt`
  - Configure numeric keyboard, ime action, filtering invalid characters.
  - Add optional supporting/error text API.
  - Run: `./gradlew :app:compileDebugKotlin`
  - Expected: compile success.

- [ ] **Step 2: Unify player/NPC forms**
  - Modify: `CreatePlayerScreen.kt`, `CreateNpcScreen.kt`
  - Replace duplicated numeric field patterns with `NumberField`.
  - Keep existing creation logic and validation contract.
  - Run: `./gradlew :app:lintDebug`
  - Expected: no new input-related lint regressions.

- [ ] **Step 3: Add reusable empty/list item components**
  - Create: `AppListItem.kt`, `EmptyState.kt`, `DTrackerTopBar.kt`
  - Modify: `AllBattlesScreen.kt`, `PlayersScreen.kt`, `NpcsScreen.kt`
  - Standardize list row press states, empty messages, and top bars.
  - Run: `./gradlew :app:compileDebugKotlin`
  - Expected: compile success.

- [ ] **Step 4: Add semantics and accessibility metadata**
  - Modify: battle and list/form screens touched in Waves 2-3.
  - Add `contentDescription`, `stateDescription`, and meaningful labels for dynamic controls.
  - Validate large font compatibility manually on emulator/device.
  - Run: `./gradlew :app:connectedDebugAndroidTest`
  - Expected: no crashes and no blocked UI interaction flows.

- [ ] **Step 5: Localize and normalize microcopy**
  - Modify: `app/src/main/res/values/strings.xml`
  - Standardize terminology for HP/temp HP/initiative and action labels.
  - Ensure newly added messages use resources, not hardcoded strings.
  - Run: `./gradlew :app:lintDebug`
  - Expected: no new hardcoded-string warnings in touched files.

- [ ] **Step 6: Commit wave**
  - Run:
    - `git add app/src/main/java/com/example/dtracker/ui/components/NumberField.kt`
    - `git add app/src/main/java/com/example/dtracker/ui/components/AppListItem.kt app/src/main/java/com/example/dtracker/ui/components/EmptyState.kt app/src/main/java/com/example/dtracker/ui/components/DTrackerTopBar.kt`
    - `git add app/src/main/java/com/example/dtracker/presentation/players/CreatePlayerScreen.kt app/src/main/java/com/example/dtracker/presentation/bestiary/CreateNpcScreen.kt`
    - `git add app/src/main/java/com/example/dtracker/presentation/allbattles/AllBattlesScreen.kt app/src/main/java/com/example/dtracker/presentation/players/PlayersScreen.kt app/src/main/java/com/example/dtracker/presentation/bestiary/NpcsScreen.kt`
    - `git add app/src/main/res/values/strings.xml`
    - `git commit -m "feat(forms-a11y): unify inputs, empty states, and accessibility semantics"`

---

### Wave 4: Polish + Performance + Dedicated UI Test Update

**Outcome:** Интерфейс выглядит законченным, поведение стабильно, UI-тесты официально подогнаны под новый UX.

- [ ] **Step 1: Polish visual consistency**
  - Modify touched screens for spacing rhythm, button hierarchy consistency, and card/list balance.
  - Ensure token usage replaces ad-hoc dp values where practical.
  - Run: `./gradlew :app:compileDebugKotlin`
  - Expected: compile success.

- [ ] **Step 2: Perceived performance cleanup**
  - Modify heavy list/battle composables to reduce unnecessary recompositions.
  - Extract stable row composables where needed and use stable keys.
  - Run: `./gradlew :app:profileableRelease` (or debug profiling setup if release not configured)
  - Expected: project builds; no functional regressions.

- [ ] **Step 3: Dedicated UI tests adaptation (separate wave by decision)**
  - Modify: `app/src/androidTest/...` Stage tests impacted by UX changes.
  - Update selectors/assertions to new text/hierarchy while preserving business behavior intent.
  - Run: `./gradlew :app:connectedDebugAndroidTest`
  - Expected: Stage suite green on target emulator/device.

- [ ] **Step 4: Regression sanity pass**
  - Run:
    - `./gradlew :app:testDebugUnitTest`
    - `./gradlew :app:lintDebug`
    - `./gradlew :app:connectedDebugAndroidTest`
  - Expected: no new failing checks relative to baseline.

- [ ] **Step 5: Commit wave**
  - Run:
    - `git add app/src/main/java/com/example/dtracker app/src/main/res/values/strings.xml app/src/androidTest`
    - `git commit -m "test(ui): align stage tests with redesigned UI and polish pass"`

---

## Cross-Wave Acceptance Criteria

- [ ] Нижняя навигация имеет иконки, читаемые подписи и корректную семантику выбора.
- [ ] `CurrentBattleScreen` визуально разделяет первичные и вторичные действия.
- [ ] Ввод чисел в формах предсказуемый: numeric keyboard + корректные IME сценарии.
- [ ] Пустые состояния направляют пользователя к следующему действию.
- [ ] Основные элементы интерфейса доступны для TalkBack и не ломаются на увеличенном шрифте.
- [ ] Тесты Stage-волны адаптированы отдельным этапом после UX-изменений.

---

## Risks and Mitigations

- **Risk:** регрессия UI-тестов после редизайна.  
  **Mitigation:** не чинить тесты “по ходу”, а выделить отдельную Wave 4, как согласовано.

- **Risk:** размытие визуальной консистентности между экранами.  
  **Mitigation:** сначала токены/компоненты (Wave 1), потом массовые экранные правки.

- **Risk:** ухудшение скорости боевых действий при усложнении UI.  
  **Mitigation:** приоритизировать action hierarchy и сканируемость в Wave 2, проверять вручную на реальном сценарии боя.

---

## Definition of Done

- [ ] Все 4 волны закрыты и закоммичены отдельными логическими коммитами.
- [ ] Проверки `test`, `lint`, `connectedDebugAndroidTest` выполнены на финальной версии.
- [ ] Документация по дизайну и реализации находится в `docs/superpowers/specs/` и `docs/superpowers/plans/`.
- [ ] Команда может продолжать изменения через стандартные переиспользуемые компоненты и токены без дублирования.

---

Plan complete and saved to `docs/superpowers/plans/2026-04-27-ui-ux-improvements-master-plan.md`. Two execution options:

1. **Subagent-Driven (recommended)** - I dispatch a fresh subagent per task, review between tasks, fast iteration.
2. **Inline Execution** - Execute tasks in this session using executing-plans, batch execution with checkpoints.

Which approach?
