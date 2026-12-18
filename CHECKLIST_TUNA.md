# Tuna — Implementation Checklist

- [ ] Implement a resizing array-backed FIFO `CustomQueue` with wrap-around behavior.
- [ ] Implement a resizing array-backed LIFO `CustomStack`.
- [ ] Implement BFS with discovery-time visited marking and predecessor actor/movie tracking.
- [ ] Implement DFS with deterministic neighbor traversal and path reconstruction.
- [ ] Implement Bidirectional BFS by expanding complete layers and joining the best meeting point.
- [ ] Guarantee shortest chains for BFS variants; do not claim shortest-path guarantees for DFS.
- [ ] Apply consistent endpoint errors, same-actor behavior, disconnected-path behavior, expanded-node counts, and elapsed-time measurement.
- [ ] Verify all algorithms against small graphs, multiple shortest paths, and disconnected cases.
