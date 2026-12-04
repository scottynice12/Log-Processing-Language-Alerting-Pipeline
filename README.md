# Log Processing & Alerting Pipeline

A lightweight Java CLI tool that parses server log files, tracks error rates and API latencies, groups duplicate error alerts, and exports incident reports.

---

## Features
* **Structured Log Parsing:** Categorizes `INFO`, `WARN`, and `ERROR` entries cleanly by line prefix without false positives from message text.
* **Latency Extraction:** Automatically parses response times (e.g., `45ms`) to report average and peak (`max`) API latency.
* **Duplicate Error Grouping & Threshold Alerts:** Groups repeated errors using a `HashMap` to reduce alert noise and triggers a threshold warning when the error rate reaches or exceeds **20%**.
* **Interactive Filtering & Report Export:** Filter logs by severity level directly in the terminal or export an incident summary to `alerts_report.txt`.

---

## Getting Started (Clone & Run)

### Prerequisites
* **Java (JDK 11 or newer)** installed (`java -version` and `javac -version`)
* **Git** installed (or download the repository as a ZIP from GitHub)

### 1. Clone the Repository
Open your terminal (Command Prompt, PowerShell, or Mac/Linux Terminal) and run:

```bash
git clone https://github.com/scottynice12/Log-Processing-Alerting-Pipeline.git
cd Log-Processing-Alerting-Pipeline
```

### 2. Compile the Java Source Files
```bash
javac *.java
```

### 3. Run the Application
Run with the included `server_logs.txt` file:
```bash
java Main
```

Or pass your own custom log file:
```bash
java Main path/to/your_logs.txt
```

### 4. Interactive Menu Options
Once the program starts, type a number and press **Enter**:
* **`1`** — Analyze the log file and print the telemetry dashboard & grouped error alerts.
* **`2`** — Filter and display logs by level (`INFO`, `WARN`, or `ERROR`).
* **`3`** — Export a formatted summary report to `alerts_report.txt`.
* **`4`** — Exit the program.

---

## Sample Output

```text
===== PIPELINE TELEMETRY DASHBOARD =====
Total Logs Processed : 6
Breakdown            : INFO=3 | WARN=1 | ERROR=2
System Error Rate    : 33.3%
API Latency          : avg=45.0ms | max=45ms
========================================
🚨 THRESHOLD ALERT: Error rate exceeded 20%!

Grouped Error Alerts:
  - [x1] Database connection timeout
  - [x1] Payment gateway unauthorized
```

---

## Real-World Application

In production software environments (such as e-commerce platforms, APIs, and cloud backends), servers generate thousands of log lines every minute. Engineering teams rely on automated observability pipelines to catch outages before customers complain.

This project models the core building blocks used by real-world monitoring tools like **Datadog**, **Splunk**, **ELK Stack**, and **Prometheus/Grafana**:

| Project Component | Real-World Production Equivalent | Why It Matters |
| :--- | :--- | :--- |
| **`server_logs.txt`** | Live application & API server logs | Records every user request, warning, and system failure. |
| **Level Parsing (`INFO`/`WARN`/`ERROR`)** | Log ingestion & indexing (Logstash / Fluent Bit) | Separates routine traffic from real failures without false alarms. |
| **Latency Extraction (`avg` / `max` ms)** | APM & performance dashboards | Detects slowdowns (e.g., API latency spiking from `45ms` to `3,500ms`) before pages time out. |
| **`HashMap` Error Grouping (`[xN]`)** | Alert deduplication (Sentry / Alertmanager) | Prevents **alert fatigue**—grouping 5,000 identical database crashes into one clean incident instead of spamming 5,000 notifications. |
| **20% Threshold Alert & Report Export** | Slack / PagerDuty incident routing | Automatically notifies on-call engineers when error rates spike past healthy limits so outages are resolved in minutes. |
