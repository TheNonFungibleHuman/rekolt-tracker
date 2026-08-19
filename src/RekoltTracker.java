import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Scanner;

public class RekoltTracker {
    public static final String[] PRODUCE_CODES = { "MZE", "BNS", "POT", "TEA" };
    public static final double[] BASE_PRICES   = {  30.0,  90.0,  45.0,  25.0 };

    private static ArrayList<Delivery> deliveries = new ArrayList<>();
    private static double[][] weeklyVolume = new double[20][4];
    private static HashMap<String, Double> memberTotals = new HashMap<>();
    private static HashMap<String, String> memberNames = new HashMap<>();
    private static HashSet<String> distinctMembers = new HashSet<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int option = 0;
        do {
            System.out.println("\n  REKOLT PRODUCE TRACKER - season 2026");
            System.out.println("  1. Record a delivery          3. Generate the season report");
            System.out.println("  2. Season figures on screen   4. Exit");
            System.out.print("\n  Choose an option: ");

            if (scanner.hasNextInt()) {
                option = scanner.nextInt();
                switch (option) {
                    case 1:
                        recordDelivery(scanner);
                        break;
                    case 2:
                        showSeasonFigures();
                        break;
                    case 3:
                        System.out.println("  (Season report generation is coming in Objective 6)");
                        break;
                    case 4:
                        System.out.println("  Goodbye.");
                        break;
                    default:
                        System.out.println("  Please choose an option between 1 and 4.");
                }
            } else {
                System.out.println("  Invalid input. Enter a number 1 to 4.");
                scanner.next();
            }
        } while (option != 4);
    }

    public static void recordDelivery(Scanner scanner) {
        System.out.print("  Member identifier              : ");
        String memberId = scanner.next();

        System.out.print("  Member name                    : ");
        scanner.nextLine();
        String memberName = scanner.nextLine();
        while (memberName.trim().isEmpty()) {
            System.out.print("  Member name cannot be empty. Re-enter: ");
            memberName = scanner.nextLine();
        }

        System.out.print("  Produce code (MZE/BNS/POT/TEA) : ");
        String code = scanner.next().toUpperCase();
        while (!code.equals("MZE") && !code.equals("BNS") && !code.equals("POT") && !code.equals("TEA")) {
            System.out.println("    Invalid code. Must be MZE, BNS, POT, or TEA.");
            System.out.print("  Produce code (MZE/BNS/POT/TEA) : ");
            code = scanner.next().toUpperCase();
        }

        System.out.print("  Mass in kg                     : ");
        double mass = scanner.nextDouble();
        while (mass <= 0 || mass > 5000) {
            System.out.println("    Mass must be above 0 and not more than 5000. Please try again.");
            System.out.print("  Mass in kg                     : ");
            mass = scanner.nextDouble();
        }

        System.out.print("  Quality score (0-100)          : ");
        int score = scanner.nextInt();
        while (score < 0 || score > 100) {
            System.out.println("    Quality score must be between 0 and 100. Please try again.");
            System.out.print("  Quality score (0-100)          : ");
            score = scanner.nextInt();
        }

        System.out.print("  Week of delivery (1-20)        : ");
        int week = scanner.nextInt();
        while (week < 1 || week > 20) {
            System.out.print("  Week must be between 1 and 20. Re-enter: ");
            week = scanner.nextInt();
        }

        double basePrice = getBasePrice(code);
        double gradeMult = getGradeMultiplier(score);
        double catMult = getCatMultiplier(code);
        String gradeLetter = getGradeLetter(score);

        double step1 = mass * basePrice;
        double step2 = step1 * gradeMult;
        double step3 = step2 * catMult;
        double commission = (score < 50) ? 0.0 : (step3 * 0.05);
        double transport  = (score < 50) ? 0.0 : (mass * 2.0);
        double netPayable = (score < 50) ? 0.0 : (step3 - commission - transport);

        // Update member aggregations after netPayable is calculated
        memberTotals.put(memberId, memberTotals.getOrDefault(memberId, 0.0) + netPayable);
        memberNames.put(memberId, memberName);
        distinctMembers.add(memberId);

        // Create delivery record & add to collection
        String deliveryId = String.format("D-%d", 1001 + deliveries.size());
        Delivery d = new Delivery(deliveryId, memberId, memberName, code, mass, score, week, netPayable);
        deliveries.add(d);

        // Update weekly matrix
        int cropIdx = getCropIndex(code);
        if (cropIdx != -1) {
            weeklyVolume[week - 1][cropIdx] += mass;
        }

        System.out.printf("%n  Delivery %s recorded. %s%n", deliveryId, gradeLetter);
        System.out.printf("    Base value        %7.1f x %5.2f        =   %10.2f%n", mass, basePrice, step1);
        System.out.printf("    %-17s       x %5.2f        =   %10.2f%n", gradeLetter, gradeMult, step2);
        System.out.printf("    Category Multiplier       x %5.2f        =   %10.2f%n", catMult, step3);
        System.out.printf("    Commission 5%%                            -   %10.2f%n", commission);
        System.out.printf("    Transport levy    %7.1f x  2.00        -   %10.2f%n", mass, transport);
        System.out.printf("    NET PAYABLE                              =   %10.2f MUR%n", netPayable);
    }

    public static void showSeasonFigures() {
        if (deliveries.isEmpty()) {
            System.out.println("\n  No deliveries recorded yet this season.");
            return;
        }

        // 1. Total payment per member
        System.out.println("\n  Total payment per member (MUR)");
        for (String id : distinctMembers) {
            String name = memberNames.getOrDefault(id, "Unknown");
            double total = memberTotals.getOrDefault(id, 0.0);
            System.out.printf("    %-7s %-20s %10.2f%n", id, name, total);
        }

        // 2. Weekly volume grid
        printWeeklyVolumeGrid(weeklyVolume);

        // 3. Top five deliveries by value
        System.out.println("\n  Top five deliveries by value");
        ArrayList<Delivery> sortedDeliveries = new ArrayList<>(deliveries);
        sortedDeliveries.sort((d1, d2) -> Double.compare(d2.getNetPayable(), d1.getNetPayable()));
        int limit = Math.min(5, sortedDeliveries.size());
        for (int i = 0; i < limit; i++) {
            Delivery d = sortedDeliveries.get(i);
            String grade = getGradeLetter(d.getQualityScore());
            System.out.printf("    %d. %-6s %-7s %-4s %6.1f kg  %-7s %10.2f%n",
                    (i + 1), d.getDeliveryId(), d.getMemberId(), d.getProduceCode(),
                    d.getMass(), grade, d.getNetPayable());
        }
    }

    public static double getGradeMultiplier(int score) {
        if (score >= 85) return 1.15;
        else if (score >= 70) return 1.00;
        else if (score >= 50) return 0.85;
        else return 0.00;
    }

    public static String getGradeLetter(int score) {
        if (score >= 85) return "Grade A";
        else if (score >= 70) return "Grade B";
        else if (score >= 50) return "Grade C";
        else return "REJECT";
    }

    public static double getBasePrice(String code) {
        switch (code.toUpperCase()) {
            case "MZE": return 30.0;
            case "BNS": return 90.0;
            case "POT": return 45.0;
            case "TEA": return 25.0;
            default: return 0.0;
        }
    }

    public static double getCatMultiplier(String code) {
        switch (code.toUpperCase()) {
            case "POT": return 0.90;
            case "TEA": return 1.10;
            default: return 1.00;
        }
    }

    public static int getCropIndex(String code) {
        for (int i = 0; i < PRODUCE_CODES.length; i++) {
            if (PRODUCE_CODES[i].equalsIgnoreCase(code)) {
                return i;
            }
        }
        return -1;
    }

    public static double calculatePayment(double mass, double basePrice, double gradeMult, double catMult, int score) {
        if (score < 50) return 0.0;
        double step3 = mass * basePrice * gradeMult * catMult;
        double commission = step3 * 0.05;
        double transport = mass * 2.0;
        return step3 - commission - transport;
    }

    public static double calculatePayment(double mass, String code, int score) {
        double basePrice = getBasePrice(code);
        double gradeMult = getGradeMultiplier(score);
        double catMult = getCatMultiplier(code);
        return calculatePayment(mass, basePrice, gradeMult, catMult, score);
    }

    public static void printWeeklyVolumeGrid(double[][] weeklyData) {
        System.out.println("\n  Weekly volume grid (kg)");
        System.out.println("    Week     MZE      BNS      POT      TEA     Total");
        for (int w = 0; w < weeklyData.length; w++) {
            double weekTotal = 0.0;
            System.out.printf("    %4d", (w + 1));
            for (int crop = 0; crop < 4; crop++) {
                double kg = weeklyData[w][crop];
                System.out.printf(" %8.1f", kg);
                weekTotal += kg;
            }
            System.out.printf(" %9.1f%n", weekTotal);
        }
    }
}