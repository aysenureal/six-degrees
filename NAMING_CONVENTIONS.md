# Naming Conventions

- Use English for all source names, comments, JavaDoc, UI strings, and documentation.
- Packages are lowercase (`edu.sixdegrees.graph`); types and records use `PascalCase`; methods and variables use `camelCase`; constants use `UPPER_SNAKE_CASE`.
- Preserve domain vocabulary: `actorId`, `actorName`, `movieId`, `movieTitle`, `year`, `billingOrder`, `sourceActorId`, `targetActorId`, `expandedNodes`, `elapsedNanos`, and `chainLength`.
- IDs from TMDB are `int`; graph edge counts are `long`; elapsed time is `long` nanoseconds; path lengths and expanded-node counts are `int`; years and billing order are `int`.
- Use `Path` for filesystem paths, `List<T>` for ordered results, `Collection<T>` for build inputs, and `ActorGraph`/`PathFinder` at module boundaries.
- Never use actor names as unique keys. Names can collide; use numeric actor IDs for graph identity and resolve names to IDs in the UI.
- Return immutable snapshots from public read APIs. Use empty lists for no neighbors and empty-path `ChainResult` for unreachable search targets; do not use `null` for these cases.
- Keep parameter names consistent across methods; an exclusive release cutoff is always `minimumYearExclusive`.
