import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PipelineEngine {
    private static final Pattern LATENCY_PATTERN = Pattern.compile("(\\d+)ms");

    private int totalLogs = 0;
    private int infoCount = 0;
    private int warnCount = 0;
    private int errorCount = 0;

    private long totalLatencyMs = 0;
    private int latencySamples = 0;
    private long maxLatencyMs = 0;

    private final List<String> allLogs = new ArrayList<>();
    private final Map<String, Integer> groupedErrors = new LinkedHashMap<>();

    public void processLogStream(String filePath) {
        // Reset state for each run
        totalLogs = 0;
        infoCount = 0;
        warnCount = 0;
        errorCount = 0;
        totalLatencyMs = 0;
        latencySamples = 0;
        maxLatencyMs = 0;
        allLogs.clear();
        groupedErrors.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;

                totalLogs++;
                allLogs.add(trimmed);

                // Stage 1: Parse log level cleanly
                if (trimmed.startsWith("ERROR:")) {
                    errorCount++;
                    String errorMsg = trimmed.substring(6).trim();
                    groupedErrors.merge(errorMsg, 1, Integer::sum);
                } else if (trimmed.startsWith("WARN:")) {
                    warnCount++;
                } else if (trimmed.startsWith("INFO:")) {
                    infoCount++;
                }

                // Stage 2: Extract latency if present (e.g., "45ms")
                Matcher matcher = LATENCY_PATTERN.matcher(trimmed);
                if (matcher.find()) {
                    long ms = Long.parseLong(matcher.group(1));
                    totalLatencyMs += ms;
                    latencySamples++;
                    if (ms > maxLatencyMs) {
                        maxLatencyMs = ms;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading log file (" + filePath + "): " + e.getMessage());
        }
    }

    public void printDashboardMetrics() {
        double errorRate = totalLogs > 0 ? ((double) errorCount / totalLogs) * 100 : 0.0;
        double avgLatency = latencySamples > 0 ? (double) totalLatencyMs / latencySamples : 0.0;

        System.out.println("\n===== PIPELINE TELEMETRY DASHBOARD =====");
        System.out.println("Total Logs Processed : " + totalLogs);
        System.out.printf("Breakdown            : INFO=%d | WARN=%d | ERROR=%d%n", infoCount, warnCount, errorCount);
        System.out.printf("System Error Rate    : %.1f%%%n", errorRate);
        if (latencySamples > 0) {
            System.out.printf("API Latency          : avg=%.1fms | max=%dms%n", avgLatency, maxLatencyMs);
        }
        System.out.println("========================================");

        if (errorRate >= 20.0) {
            System.out.println("🚨 THRESHOLD ALERT: Error rate exceeded 20%!");
        }

        if (!groupedErrors.isEmpty()) {
            System.out.println("\nGrouped Error Alerts:");
            for (Map.Entry<String, Integer> entry : groupedErrors.entrySet()) {
                System.out.printf("  - [x%d] %s%n", entry.getValue(), entry.getKey());
            }
        }
        System.out.println();
    }

    public void filterByLevel(String level) {
        String prefix = level.toUpperCase() + ":";
        System.out.println("\n--- Filtered Logs (" + level.toUpperCase() + ") ---");
        int matches = 0;

        for (String log : allLogs) {
            if (log.startsWith(prefix)) {
                System.out.println("  " + log);
                matches++;
            }
        }

        if (matches == 0) {
            System.out.println("  No logs found for level: " + level.toUpperCase());
        }
        System.out.println();
    }

    public void exportAlertReport(String outputPath) {
        if (totalLogs == 0) {
            System.out.println("No processed logs yet. Run option 1 first.\n");
            return;
        }

        double errorRate = ((double) errorCount / totalLogs) * 100;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            writer.write("LOG PIPELINE ALERT REPORT\n");
            writer.write("=========================\n");
            writer.write("Total Logs : " + totalLogs + "\n");
            writer.write("Errors     : " + errorCount + "\n");
            writer.write(String.format("Error Rate : %.1f%%%n", errorRate));
            writer.write("\nDetected Errors:\n");

            if (groupedErrors.isEmpty()) {
                writer.write("  None\n");
            } else {
                for (Map.Entry<String, Integer> entry : groupedErrors.entrySet()) {
                    writer.write(String.format("  - [x%d] %s%n", entry.getValue(), entry.getKey()));
                }
            }

            System.out.println("Report exported to '" + outputPath + "'.\n");
        } catch (IOException e) {
            System.err.println("Failed to write report: " + e.getMessage());
        }
    }
}
