# Log Processing & Alerting Pipeline

A lightweight Java CLI tool that parses server log files, tracks error rates and API latencies, groups duplicate error alerts, and exports incident reports.

## Features
* **Structured Log Parsing:** Categorizes `INFO`, `WARN`, and `ERROR` entries cleanly without false positives from message text.
* **Latency Extraction:** Automatically parses response times (e.g., `45ms`) to report average and peak latency.
* **Duplicate Error Grouping & Threshold Alerts:** Groups repeated errors using a `HashMap` to reduce noise and triggers a threshold warning when the error rate exceeds 20%.
* **Interactive Filtering & Report Export:** Filter logs by severity level in the terminal or export a summary report to `alerts_report.txt`.

## How to Run

Compile the source files:
```bash
javac *.java
