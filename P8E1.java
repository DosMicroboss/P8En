import java.util.*;

interface IReport {
    String generate();
}

class SalesReport implements IReport {
    @Override
    public String generate() {
        return "Sales Data:\n2026-01-01 | 100\n2026-01-02 | 200\n2026-01-03 | 150";
    }
}

class UserReport implements IReport {
    @Override
    public String generate() {
        return "User Data:\nAlice | Active\nBob | Inactive\nCharlie | Active";
    }
}

abstract class ReportDecorator implements IReport {
    protected IReport report;

    public ReportDecorator(IReport report) {
        this.report = report;
    }

    public String generate() {
        return report.generate();
    }
}

class DateFilterDecorator extends ReportDecorator {
    private String date;

    public DateFilterDecorator(IReport report, String date) {
        super(report);
        this.date = date;
    }

    @Override
    public String generate() {
        String data = super.generate();
        StringBuilder result = new StringBuilder("Filtered by date (" + date + "):\n");

        for (String line : data.split("\n")) {
            if (line.contains(date) || line.startsWith("Sales")) {
                result.append(line).append("\n");
            }
        }
        return result.toString();
    }
}

class SortingDecorator extends ReportDecorator {
    public SortingDecorator(IReport report) {
        super(report);
    }

    @Override
    public String generate() {
        String data = super.generate();
        List<String> lines = new ArrayList<>(Arrays.asList(data.split("\n")));

        if (lines.size() > 1) {
            String header = lines.remove(0);
            Collections.sort(lines);
            lines.add(0, header);
        }

        return "Sorted Data:\n" + String.join("\n", lines);
    }
}

class CsvExportDecorator extends ReportDecorator {
    public CsvExportDecorator(IReport report) {
        super(report);
    }

    @Override
    public String generate() {
        String data = super.generate();
        return "CSV Export:\n" + data.replace(" | ", ",");
    }
}

class PdfExportDecorator extends ReportDecorator {
    public PdfExportDecorator(IReport report) {
        super(report);
    }

    @Override
    public String generate() {
        return "PDF Export:\n" + super.generate();
    }
}

class AmountFilterDecorator extends ReportDecorator {
    private int minAmount;

    public AmountFilterDecorator(IReport report, int minAmount) {
        super(report);
        this.minAmount = minAmount;
    }

    @Override
    public String generate() {
        String data = super.generate();
        StringBuilder result = new StringBuilder("Filtered by amount > " + minAmount + ":\n");

        for (String line : data.split("\n")) {
            if (line.matches(".*\\d+")) {
                String[] parts = line.split("\\|");
                if (parts.length > 1) {
                    int amount = Integer.parseInt(parts[1].trim());
                    if (amount > minAmount) {
                        result.append(line).append("\n");
                    }
                }
            } else {
                result.append(line).append("\n");
            }
        }
        return result.toString();
    }
}

public class P8E1 {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Choose report: 1 - Sales, 2 - Users");
        int choice = scanner.nextInt();

        IReport report;
        if (choice == 1) {
            report = new SalesReport();
        } else {
            report = new UserReport();
        }

        System.out.println("Add date filter? (y/n)");
        if (scanner.next().equalsIgnoreCase("y")) {
            System.out.println("Enter date (e.g. 2026-01-02):");
            String date = scanner.next();
            report = new DateFilterDecorator(report, date);
        }

        System.out.println("Add amount filter? (y/n)");
        if (scanner.next().equalsIgnoreCase("y")) {
            System.out.println("Enter min amount:");
            int amount = scanner.nextInt();
            report = new AmountFilterDecorator(report, amount);
        }

        System.out.println("Add sorting? (y/n)");
        if (scanner.next().equalsIgnoreCase("y")) {
            report = new SortingDecorator(report);
        }

        System.out.println("Export to CSV? (y/n)");
        if (scanner.next().equalsIgnoreCase("y")) {
            report = new CsvExportDecorator(report);
        }

        System.out.println("Export to PDF? (y/n)");
        if (scanner.next().equalsIgnoreCase("y")) {
            report = new PdfExportDecorator(report);
        }

        System.out.println("\n=== FINAL REPORT ===");
        System.out.println(report.generate());
    }
}