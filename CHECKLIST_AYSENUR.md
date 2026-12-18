# Ayşenur — Implementation Checklist

- [ ] Parse `credits_clean.tsv` with exact required headers and clear line-numbered errors.
- [ ] Preserve TMDB numeric IDs and handle duplicate actor/movie rows safely.
- [ ] Implement the custom integer-key hash table, including collisions, resizing, updates, lookups, and removals.
- [ ] Build actor vertices and undirected co-star adjacency with deterministic movie labels and neighbor order.
- [ ] Implement full-dataset, `year > 2000`, and `year > 2010` construction modes.
- [ ] Return immutable public graph views and correct vertex/distinct-edge counts.
- [ ] Add fixture-based checks for parsing, filtering, duplicates, shared movies, and graph counts.
- [ ] Publish the graph/data package so the other modules can integrate against stable interfaces.
