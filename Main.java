import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        String logFile = args.length > 0 ? args[0] : "server_logs.txt";
        PipelineEngine engine = new PipelineEngine();
        Scanner scanner = new Scanner(System.in);

        System.out.println("==========================================");
        System.out.println("   LOG PROCESSING & ALERTING PIPELINE     ");
        System.out.println("==========================================");
        System.out.println("Target file: " + logFile + "\n");

        while (true) {
            System.out.println("Select Action:");
            System.out.println("1) Analyze log file & view dashboard");
            System.out.println("2) Filter logs by level (INFO / WARN / ERROR)");
            System.out.println("3) Export alert report to 'alerts_report.txt'");
            System.out.println("4) Exit");
            System.out.print("Action > ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    engine.processLogStream(logFile);
                    engine.printDashboardMetrics();
                }
                case "2" -> {
                    System.out.print("Enter level (INFO, WARN, ERROR): ");
                    String level = scanner.nextLine().trim();
                    engine.filterByLevel(level);
                }
                case "3" -> engine.exportAlertReport("alerts_report.txt");
                case "4", "exit" -> {
                    scanner.close();
                    System.out.println("Pipeline shutdown complete.");
                    return;
                }
                default -> System.out.println("Invalid selection. Try again.\n");
            }
        }
    }
}
