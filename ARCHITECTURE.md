# Architecture

## Shape

The application uses a small layered design: TSV data source -> shared records -> adjacency-list graph -> search strategies -> analysis services -> console UI. `Main` is the composition root. The graph exposes read-only query methods to searchers; analyzers depend on `PathFinder` or `ActorGraph` contracts rather than UI classes.

## Packages and relationships

- `model`: immutable `Actor`, `Movie`, `Credit`, `ActorPair`, and `ChainResult` values.
- `collections`: `IntObjectTable` and custom hash table for integer-key lookup; `Frontier` with circular FIFO and LIFO implementations; binary min-heap for ranking.
- `data`: `CreditDataSource` abstraction and TSV implementation.
- `graph`: `ActorGraph` read contract; `AdjacencyListActorGraph` builds vertices and movie-labelled neighbor links from credits.
- `search`: `PathFinder` with DFS, BFS, and bidirectional BFS implementations. Each returns a `ChainResult` containing actor IDs and one movie title per link.
- `analysis`: `TopActorsAnalyzer` computes average distances and ranks nearest actors; `ExperimentRunner` measures query runtime, expanded vertices, and path length.
- `ui`: console input/output only. It delegates search and analysis; it does not implement algorithms.

```mermaid
classDiagram
  Main --> TsvCreditDataSource
  Main --> AdjacencyListActorGraph
  Main --> ConsoleApplication
  CreditDataSource <|.. TsvCreditDataSource
  ActorGraph <|.. AdjacencyListActorGraph
  ConsoleApplication --> PathFinder
  ConsoleApplication --> ExperimentRunner
  ConsoleApplication --> TopActorsAnalyzer
  PathFinder <|.. BreadthFirstSearch
  PathFinder <|.. DepthFirstSearch
  PathFinder <|.. BidirectionalBreadthFirstSearch
  AdjacencyListActorGraph --> Credit
  ActorGraph --> ActorPair
  PathFinder --> ChainResult
```

## Graph and path semantics

Vertices are TMDB actor IDs. A movie with cast members creates an undirected relation for each distinct pair in that movie. The adjacency relation retains the shared movie ID/title so a path can be displayed. Multiple movies may connect the same pair; they represent one neighbor for graph distance, while the implementation must select a deterministic movie label (recommended: lowest movie ID). Neighbor enumeration is sorted by actor ID for reproducibility. This convention is a technical choice because the slide requires actor/movie paths but does not prescribe which shared film to show.

BFS uses a custom FIFO queue and marks actors when discovered. DFS uses a custom LIFO stack and deterministic neighbor order. Bidirectional BFS expands complete layers, preferentially from the smaller frontier, and reconstructs the minimum chain at the best meeting point. `expandedNodes` counts actors removed from a frontier. Runtime uses `System.nanoTime()` and is recorded per query. Missing paths have empty actor and movie lists; same-actor queries return that one actor and zero links.

## Dataset and scalability

Use the provided cleaned TSV with columns `movie_id`, `movie_title`, `year`, `actor_id`, `actor_name`, `billing_order`. The graph builder's cutoff is exclusive: `0` means all supplied rows; `2000` means years greater than 2000; `2010` means years greater than 2010. Dataset rows with missing required values should fail with a line-numbered parse error. Preserve original IDs; names are display values and may be duplicated.

The slide asks for experiments on at least 50 actor pairs across close, distant, and disconnected cases and three graph scales. Select a fixed, documented query set and reuse it across algorithms/scales where both endpoints exist. Record unavailable endpoints separately instead of silently counting them as disconnected. The report should include runtime per query and average runtime, expanded nodes, path length, scalability charts, and discussion.

## Decisions

Java 17, Maven-compatible layout, immutable records for shared values, adjacency lists for sparse graphs, and injected `ActorGraph`/`PathFinder` dependencies. Required custom structures have explicit contracts. All business logic remains TODO in this scaffold.
