# UML: The Labyrinth of Alexandria

Every diagram has an editable PlantUML source (`.puml`) and an exported image (`.png`) with the same name.

## Required (spec, section 6)

| # | Diagram | Source | Image |
|---|---|---|---|
| 01 | Use-case diagram | [01_use_case.puml](01_use_case.puml) | ![](uml-png/01_use_case.png) |
| — | Main scenario "Play Turn" + alternative flows | [scenario-play-turn.md](scenario-play-turn.md) | |
| 02 | Sequence: start a game | [02_seq_start_game.puml](02_seq_start_game.puml) | ![](uml-png/02_seq_start_game.png) |
| 03 | Sequence: move with enemy contact → life lost → HUD update | [03_seq_life_loss.puml](03_seq_life_loss.puml) | ![](uml-png/03_seq_life_loss.png) |
| 04 | Sequence: move that collects a gem, gem spawn | [04_seq_gem.puml](04_seq_gem.puml) | ![](uml-png/04_seq_gem.png) |

## Recommended

| # | Diagram | Source |
|---|---|---|
| 05 | Class: domain model | [05_class_domain.puml](05_class_domain.puml) |
| 06 | Class: Strategy (enemy movement) | [06_class_strategy.puml](06_class_strategy.puml) |
| 07 | Class: Builder, Factory, Adapter | [07_class_creational.puml](07_class_creational.puml) |
| 08 | Class: Observer (events, HUD) | [08_class_observer.puml](08_class_observer.puml) |
| 09 | Class: API layer, DTOs, errors | [09_class_api.puml](09_class_api.puml) |
| 10 | Class: Facade, engine, Singleton, wiring | [10_class_facade.puml](10_class_facade.puml) |
| 11 | Package diagram: three layers, acyclic | [11_package.puml](11_package.puml) |
| 12 | Activity: one turn | [12_activity.puml](12_activity.puml) |

## Design documents

- [design-decisions.md](design-decisions.md): every decision the spec leaves open (D1–D25)
- [pattern-table.md](pattern-table.md): the 7 patterns, with class names and the change each one makes cheap
- [traceability.md](traceability.md): spec requirements → diagrams, with the open gaps
