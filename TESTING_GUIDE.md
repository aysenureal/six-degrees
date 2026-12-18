# Testing Guide

Use JUnit 5 when adding the team's test dependency; no framework is imposed in this scaffold. Keep fixtures small and deterministic, then run the complete dataset only for integration and experiments. Check both correctness and assignment-specific custom-structure requirements.

## Suggested order and cases

1. **Models/custom collections:** validate record constraints; table collisions, updates, removal, resize; queue FIFO and wrap-around; stack LIFO; heap ordering and ties; empty removal exceptions.
2. **TSV reader:** exact header, tabs, Unicode names, blank/malformed rows, invalid numbers, missing file, and line-numbered errors.
3. **Graph:** one cast creates all undirected pairs; no self edges; duplicate credit handling; repeated shared films; deterministic neighbor order; year cutoff includes only `year > cutoff`; isolated/unknown IDs; vertex and distinct-edge counts.
4. **Search:** source equals target (zero links), direct link, multi-hop chain, disconnected vertices, unknown endpoint, multiple shortest paths, stable movie labels. Assert BFS and bidirectional BFS path lengths match; do not require DFS to be shortest.
5. **Analysis:** ranking excludes center and unreachable actors, returns at most ten, sorts distance/name/ID; average Bacon distance excludes center and unreachable vertices; at least 50 documented experiment pairs include close, distant, disconnected cases; metrics report correct path lengths and average calculations.
6. **UI/integration:** select all algorithms, enter valid and invalid names, show a chain and no-chain result, load a custom path, run ranking and experiments, exit on command and EOF.

## Full experiment validation

Reuse the same fixed query pairs for each applicable graph cutoff. Explicitly report pairs whose endpoints are absent from a filtered graph. Record elapsed nanoseconds for each query and average per query; include expanded nodes and returned chain length. For connected pairs compare DFS length against BFS optimal length. Run repeated measurements or warm-up consistently and document the method. Generate labeled charts for the three strategies and discuss scale effects. Never claim an implementation passes because it compiles alone.

## Compile check

`javac -d out $(find src/main/java -name '*.java')` should compile the scaffold. Runtime methods marked TODO are expected to throw until implemented.
