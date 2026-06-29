# TournamentManager

A desktop application for managing esports tournaments - from team registration and roster validation through automatic playoff bracket generation. Built in **Java + Swing** with a **hand-written persistence layer** and a custom class-extent mechanism, using **zero external libraries**.

> Originally developed as a final project for the *Modeling and Analysis of Information Systems* course at the Polish-Japanese Academy of Information Technology (PJATK). The full design documentation (Polish) lives in [`docs/dokumentacja-projektowa.pdf`](docs/dokumentacja-projektowa.pdf).

---

## Overview

Existing tournament platforms tend to be either too generic (built for traditional sports) or too limited - they don't handle roster rotation, multi-stage formats, or the dynamically changing readiness status of players. TournamentManager targets esports organizers and team owners, covering the full lifecycle of a tournament: team registration, stage and match planning, and result archival.

The application is intentionally built **without frameworks or external dependencies** - the JSON serialization, the object-extent registry, and the persistence layer are all implemented by hand. This makes it a compact, self-contained study in object-oriented design and manual object-relational mapping.

## Features

- **Team registration flow** - the documented core use case, implemented end-to-end across five screens (tournament list -> roster verification -> substitute selection -> confirmation), including exceptional paths.
- **Live roster validation** - the register button enables only when the active roster matches the required size and every player is `Ready`; `NotReady` players must be replaced from the reserve list.
- **Substitute selection** - reserves filtered by availability and sorted by role; substitutions are recorded on the registration, not on the team's active roster, preserving historical accuracy.
- **Automatic playoff bracket generation** - number of rounds computed as `ceil(log2(teams))`, with BYE-slot handling for non-power-of-two team counts.
- **Transactional persistence** - state is written to a temporary file and swapped in atomically, so an interrupted write cannot corrupt the data file; up to three rolling backups are kept.

## Architecture

The project is layered, with the domain model fully independent of both the UI and the persistence mechanism.

```
mas/
├── model/        Domain classes (ObjectPlus base, ClubMember hierarchy,
│                 Tournament, Team, Stage, Match, Score, Registration, enums, Restorer)
├── persistence/  Storage - save/load of the object extent to JSON
├── util/         Json (hand-written serializer/parser), Validator
├── gui/          MainFrame (CardLayout coordinator) + 5 Swing panels
├── Main.java     Entry point - loads state or seeds sample data, then shows the UI
└── SampleData.java
```

- **`ObjectPlus`** is the base class for every domain object. It assigns a unique id and registers each instance into a per-class **extent** (a static map of all live objects), giving every object identity and discoverability.
- **The GUI is a thin layer over the model.** Panels only present data and collect clicks; they never make business decisions. `MainFrame` is a coordinator (not a screen - it holds no buttons of its own) that owns the `CardLayout` navigation and the registration-session state, and delegates business logic down to the model. All validation lives in `Tournament.register()`.

## Persistence design

State is persisted as a single human-readable JSON file (`extent.json`), with no database and no serialization library:

- **Save** flattens each object in the extent into a plain map, replacing object references with their ids (the same idea as foreign keys), then serializes the whole graph via the hand-written `Json` writer.
- **Load** is **two-phase**: first all objects are recreated (the graph's nodes), then references are resolved from id→object maps (the edges). Reverse links are not stored on disk - they are rebuilt by the domain methods themselves during load, which avoids redundancy and inconsistency.

This is essentially a manual object-relational mapping onto JSON, written from scratch to demonstrate the underlying mechanism rather than hide it behind a framework.

## Object-oriented constructs

The model is a deliberate showcase of UML/OOP constructs: class extents with persistence, plain associations with automatic reverse links, an **association class** (`Registration`), composition (`Tournament ◆ Stage ◆ Match ◆ Score`), a self-association (`Stage.nextStage`), an abstract `{disjoint, complete}` inheritance hierarchy (`ClubMember`), derived attributes (`Score.winner`, `Score.status`), enumerations, and more. A full catalog with code locations is in the design documentation.

## Tech stack

- **Java 17+** (uses switch expressions; developed and tested on JDK 21)
- **Swing** for the GUI
- No build tool, no runtime dependencies - plain `.java` sources

## Build & run

**From the command line:**

```bash
# compile all sources into ./out
javac -d out $(find mas -name "*.java")

# run
java -cp out mas.Main
```

On first launch the app seeds sample data and writes `extent.json`; subsequent launches load from that file.

**From an IDE** (IntelliJ IDEA, Eclipse, NetBeans): open the project, mark the source root, and run `mas.Main`.

## Documentation

The complete design documentation - user story, use-case and class diagrams, activity and state diagrams, GUI mockups, and a discussion of design decisions - is available (in Polish) at [`docs/dokumentacja-projektowa.pdf`](docs/dokumentacja-projektowa.pdf).

## Screenshots

<!-- Add screenshots of the running app here, e.g.: -->
<!-- ![Tournament list](docs/screenshots/tournament-list.png) -->
<!-- ![Roster verification](docs/screenshots/roster-verification.png) -->

*(Coming soon - GUI mockups are available in the documentation PDF.)*

## License

Released under the MIT License - see [`LICENSE`](LICENSE).
