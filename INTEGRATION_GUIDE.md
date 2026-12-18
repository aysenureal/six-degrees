# Integration Guide

## Contracts and call flow

`Main` loads rows with `CreditDataSource.load(Path)`, passes rows to `AdjacencyListActorGraph.build(rows, minimumYearExclusive)`, then injects the graph, three `PathFinder` implementations, `ExperimentRunner`, and `TopActorsAnalyzer` into `ConsoleApplication`. Search strategies only read `ActorGraph`; analysis invokes strategies or traverses the graph through its interface; UI delegates and formats results.

Shared types in `model` and public interfaces in `graph`, `search`, `data`, and `collections` are integration contracts. Do not rename or change return/parameter types without agreement from all affected owners. No module may import `ui`; graph and algorithms must not depend on each other’s concrete implementation types.

## Data passed between modules

The TSV source returns ordered `Credit` records. The graph builder filters rows by exclusive year cutoff, indexes actors by ID, and creates deterministic movie-labelled neighbor lists. Search returns `ChainResult`: `actorIds` has one more element than `movieTitles` for a found chain. Analysis returns `SearchMetrics` and `ActorDistance`. UI displays actor names by resolving IDs through `ActorGraph.actor(id)`.

## Merge and implementation sequence

1. Agree on model records and public interfaces (already scaffolded).
2. Implement custom table and graph/data loading; verify deterministic neighbors.
3. Implement custom queue/stack and BFS/DFS; verify path reconstruction.
4. Implement bidirectional layer expansion and shortest-path guarantees.
5. Implement ranking and experimental pair collection/measurement.
6. Implement UI and wire the complete app.
7. Integrate and run cross-module tests on small hand-built graphs before the full dataset.

Use feature branches named `feature/<module>-<short-task>` and small commits (`feat: ...`, `fix: ...`, `docs: ...`). Every PR should identify affected contracts and include tests for its module. Merge only after compilation and the relevant tests pass. Avoid conflicts by assigning package ownership; changes to shared records require coordinated review. Do not commit IDE output, `target/`, or generated charts unless the team chooses to version report artifacts.
