# Performance Plan

## Capacity objective
The platform has a target of 1,000,000 concurrent connections. This is not a 1,000,000 RPS target.

## Workload model required
Define passenger/driver/admin connection proportions, driver GPS update interval, active-trip ratio, geographic distribution, connection lifetime, reconnect storm behavior, message fanout, peak-to-average ratio, payload sizes, and device/network mix.

## Illustrative GPS arrival rate
R_location = N_online_drivers / update_interval_seconds.

Examples are scenarios, not measured results:
- 100,000 connected users, 10% drivers, 3-second update interval: approximately 3,333 location events/second.
- 500,000 connected users, 15% drivers, 3-second interval: approximately 25,000 events/second.
- 1,000,000 connected users, 20% drivers, 2-second interval: approximately 100,000 events/second.
- 1,000,000 connected users, 30% drivers, 1-second interval: approximately 300,000 events/second.

## Benchmark stages
1. Connection establishment and steady-state connection capacity.
2. GPS ingestion and validation.
3. Redis GEO/latest-location operations.
4. Durable history write throughput.
5. Event streaming and consumer lag.
6. WebSocket fanout and reconnect behavior.
7. Nearby discovery and routing adapter latency.
8. Dispatch contention and transactional correctness.
9. End-to-end mixed workload.

## Reporting
Capture throughput, p50/p95/p99 latency, error rate, dropped messages, reconnect time, CPU, memory, network, database pool saturation, Redis latency, Kafka lag, and cost/resource footprint. Separate model estimates, local benchmark results, and production observations.
