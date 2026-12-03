# Design milestone: done when…

- [ ] The whole team has read `design-decisions.md`, and nobody objects to D2 (enemies only on FLOOR), D16 (strategy chosen at creation) or D17 (strategy interface in `model`).
- [ ] All 12 `.puml` files render with no syntax error (plantuml.com or the VS Code extension).
- [ ] Each diagram is exported to PNG (or one combined PDF) and placed next to its `.puml` in `/docs/uml`.
- [ ] The old error-sequence, state-machine and deployment diagrams are no longer in `/docs/uml`. They are kept elsewhere if you want them for the report.
- [ ] `catacomb-legacy.txt` plus at least two JSON mazes exist in `server/src/main/resources/mazes/`.
- [ ] Every member can explain, without notes: where a 4th level goes, why `GameRegistry` is a GoF Singleton **and** a Spring bean, and why the engine never touches the HUD.
- [ ] Every member can trace one turn on diagram 12, including the gem+enemy case (D1) and the loophole non-retrigger rule (D4).
- [ ] Code ownership is split by package (e.g. engine + events · strategy · creation + adapter + repository · api + facade · Angular client), and each owner has the diagrams for their package.
- [ ] The README skeleton contains a "Design decisions" section that links to `docs/uml/design-decisions.md`.
- [ ] The first commit is pushed: skeleton Spring Boot project plus the `domain.model` classes from diagram 06.
