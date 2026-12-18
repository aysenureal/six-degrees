# Six Degrees Explorer

Java 17 console project scaffold for the Six Degrees of Kevin Bacon assignment. It models actors as vertices and shared movies as undirected, movie-labelled links. The scaffold declares contracts and TODO placeholders; search logic, graph construction, data parsing, custom collections, experiments, and UI behavior remain for the team to implement.

## Assignment scope

- Load the supplied cleaned tab-separated `credits_clean.tsv` data (one actor/movie credit per row).
- Find actor chains using DFS, BFS, and Bidirectional BFS. BFS variants must return shortest chains; DFS is not guaranteed to.
- Report chain movies, link count, expanded actors, and runtime. Treat source equal to target as a zero-link chain and disconnected pairs as not found.
- Compute Kevin Bacon numbers and show up to ten closest actors.
- For a sample of actors, compute average distance to all reachable actors and report Bacon numbers.
- Compare at least 50 actor pairs, including close, distant, and disconnected examples; report each runtime and average query runtime, expanded nodes, and chain length. Compare DFS chain lengths with the optimal BFS length.
- Repeat experiments on movies released after 2010, after 2000, and across the full dataset. Produce charts and discuss results in the final report.
- Submit commented Java source, a 10–15 page report (introduction/problem, algorithm and data-structure descriptions, complexity analysis, experimental results/charts, discussion, conclusion), reproducible sample output, and a 10-minute group presentation.
- Provide a simple interface to choose algorithms, enter actor names, and inspect chains and metrics.
- Implement the custom hash table, queue, stack, and priority queue required by the assignment. Do not use `HashMap`, `HashSet`, `LinkedList`, `ArrayDeque`, or `PriorityQueue` as replacements for those required structures.

## Build and run

Requires JDK 17 or newer. Maven is configured in `pom.xml` when available: `mvn package`. Without Maven, compile sources with `javac -d out $(find src/main/java -name '*.java')`. Place the cleaned TSV at `data/credits_clean.tsv` or pass its path as the only command-line argument. The current methods intentionally throw `UnsupportedOperationException` until implemented, so a successful compile does not mean the application is complete.

## Layout

`model` contains shared records; `collections` contains custom data-structure contracts; `data` loads credits; `graph` constructs adjacency lists; `search` contains the three algorithms; `analysis` runs comparisons and ranks Kevin Bacon numbers; `ui` owns console interaction; `Main` wires these modules.

## Team

Ayşenur owns graph and data ingestion; Tuna owns custom frontier structures and path search; Fatıma owns ranking and experiments; Yiğit owns console interaction and application composition. Responsibilities are designed to be comparable in scope to support the slide's equal-contribution expectation. See [TEAM_ASSIGNMENTS.md](TEAM_ASSIGNMENTS.md) and the four checklists.

## Collaboration

Implement only your assigned package, keep public signatures stable, and open a pull request against `main`. Agree on shared-contract changes before editing them. Follow [INTEGRATION_GUIDE.md](INTEGRATION_GUIDE.md), [NAMING_CONVENTIONS.md](NAMING_CONVENTIONS.md), and [TESTING_GUIDE.md](TESTING_GUIDE.md). Individual task lists are in the four `CHECKLIST_*.md` files.

For the initial upload, collaborator invitations, cloning, branches, and pull requests, follow [SETUP_AND_GITHUB_GUIDE.md](SETUP_AND_GITHUB_GUIDE.md).
