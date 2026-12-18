# Team Assignments

The slide expects equal contribution. Workload estimates below are intended to be comparable in effort; Ayşenur owns the central graph model, but all members have substantial implementation and validation work. Each owner supplies unit tests and a short contribution summary for the report.

## Ayşenur — Data ingestion and graph core (25% target)

**Files/classes:** `data/CreditDataSource`, `TsvCreditDataSource`; `graph/ActorGraph`, `AdjacencyListActorGraph`; `collections/IntObjectTable`, `CustomHashTable`; `model/Actor`, `Movie`, `Credit`, `ActorPair`.

**Methods:** `load(Path)`; graph constructors, `build(Collection<Credit>)`, `build(Collection<Credit>, int minimumYearExclusive)`, `actor`, `neighbors`, `actors`, `vertexCount`, `edgeCount`; all custom table methods. Implement line-numbered TSV validation, actor ID indexing, undirected co-cast adjacency, duplicate handling, cutoff filtering, deterministic neighbors and shared-film selection.

**Dependencies:** shared records and JDK file APIs. Deliver graph/data packages and tests for parsing, cutoff, duplicate credits, repeated co-stars, and graph counts. Estimated effort: 25%.

## Tuna — Custom frontiers and path algorithms (25% target)

**Files/classes:** `collections/Frontier`, `CustomQueue`, `CustomStack`; `search/PathFinder`, `BreadthFirstSearch`, `DepthFirstSearch`, `BidirectionalBreadthFirstSearch`; `model/ChainResult`.

**Methods:** all frontier operations and `findPath` implementations. Implement source-equals-target, disconnected, invalid endpoint, deterministic traversal, predecessor/movie reconstruction, expanded-node counts, and complete-layer bidirectional meeting logic. BFS and bidirectional BFS must be shortest; DFS need not be shortest.

**Dependencies:** only `ActorGraph` and `ActorPair` query contract. Deliver algorithms and tests on small known graphs including multiple shortest paths. Estimated effort: 25%.

## Fatıma — Experiments and Kevin Bacon ranking (25% target)

**Files/classes:** `collections/CustomPriorityQueue`; `analysis/ActorQueryPair`, `SearchMetrics`, `ExperimentRunner`, `TopActorsAnalyzer` and nested `ActorDistance`.

**Methods:** heap operations, `run`, `summarize`, `topTen`, `averageDistance`. Implement a fixed reproducible set of at least 50 close/distant/disconnected pairs, all three strategies, per-query and average runtime, expanded nodes, found chain length, DFS-vs-optimal comparison, average reachable Kevin Bacon distance, and ranking of up to ten reachable actors by distance/name/ID. Keep benchmark setup identical between graph scales and handle missing vertices explicitly.

**Dependencies:** `ActorGraph`, `PathFinder`, result models. Deliver ranking and experiment results suitable for charts/report plus tests for tie ordering and summaries. Estimated effort: 25%.

## Yiğit — Console experience and integration (25% target)

**Files/classes:** `ui/ConsoleApplication`, `Main`; README, architecture and integration documentation ownership (all members review).

**Methods:** constructor, `run`, `datasetPath`, `main`. Implement algorithm selection, endpoint lookup by name, chain/no-chain output, top-ten view, experiment launch, input validation, clean exit, and wiring for cutoff-specific graphs. Coordinate final integration and ensure report presentation includes required outputs and contribution statement.

**Dependencies:** all public module contracts; no algorithm implementation inside UI. Deliver usable console flow, launch instructions, integration notes, and UI tests/manual scenarios. Estimated effort: 25%.

## Individual implementation checklists

### Ayşenur

- [ ] Parse the exact TSV header and report malformed rows with line numbers.
- [ ] Preserve numeric IDs; reject invalid records; support all/2000/2010 exclusive year modes.
- [ ] Implement custom integer hash table with collision handling, resizing, replacement, and removal.
- [ ] Build undirected adjacency with one neighbor per distinct actor ID and deterministic movie labels.
- [ ] Return immutable deterministic graph views and verify counts on a tiny fixture.

### Tuna

- [ ] Implement resizing circular FIFO queue and array-backed LIFO stack; reject null values.
- [ ] Implement BFS and DFS with deterministic traversal and predecessor reconstruction.
- [ ] Implement bidirectional BFS by complete layers and prove shortest chain behavior on fixtures.
- [ ] Define expanded-node count consistently and measure elapsed nanoseconds.
- [ ] Cover equal endpoints, unknown IDs, disconnected graphs, and multiple shortest paths.

### Fatıma

- [ ] Implement generic binary min-heap and comparator tie behavior.
- [ ] Produce and document at least 50 actor pairs across close, distant, disconnected categories.
- [ ] Run DFS, BFS, and bidirectional BFS on each comparable pair and each graph scale.
- [ ] Record individual and mean runtimes, expanded nodes, path lengths, and DFS optimality gap.
- [ ] Compute up to ten nearest Kevin Bacon actors with stable tie ordering.
- [ ] Prepare charts and explain observed performance differences in the report.

### Yiğit

- [ ] Implement a validated console menu and actor name-to-ID resolution.
- [ ] Display each algorithm's chain, connecting movies, length, expanded nodes, and runtime.
- [ ] Expose the nearest-actor list and experiment action with clear output.
- [ ] Wire the dataset path and three year-cutoff graph scales.
- [ ] Verify startup, invalid input, EOF, and graceful exit; coordinate report and contribution statement.
