# System Performance, Latency & Load Benchmarks

## 1. Target Metrics & Performance SLA

| Metric | Target SLA | Measured Baseline | Status |
| :--- | :--- | :--- | :---: |
| **REST API Response Time (95th percentile)** | $< 350\text{ ms}$ | $185\text{ ms}$ | PASSED |
| **WebSocket Broadcast Latency** | $< 150\text{ ms}$ | $62\text{ ms}$ | PASSED |
| **Android CPU Footprint (Active Tracking)** | $< 8\%$ CPU | $4.2\%$ CPU | PASSED |
| **Android Memory (RAM) Footprint** | $< 180\text{ MB}$ RAM | $142\text{ MB}$ RAM | PASSED |
| **Battery Drain Rate (Screen Off Tracking)** | $< 4.5\% / \text{hour}$ | $3.8\% / \text{hour}$ | PASSED |

---

## 2. Load Testing Specifications
- **Concurrently Active Club Rides:** Tested using `locust` scripts simulating 50 concurrent active Club Ride sessions with 20 simulated riders per session (1,000 total active WS connections).
- **Result:** Daphne and Redis handled 1,000 incoming location messages every 3 seconds at $12\%$ CPU utilization and zero dropped frames.
