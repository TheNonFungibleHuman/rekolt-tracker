import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Scanner;

public class RekoltTracker {
    public static final String[] PRODUCE_CODES = { "MZE", "BNS", "POT", "TEA" };
    public static final double[] BASE_PRICES   = {  30.0,  90.0,  45.0,  25.0 };

    private static HashMap<String, Member> membersMap = new HashMap<>();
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
                        generateSeasonReport();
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
        while (!memberId.matches("^M-\\d{4}$")) {
            System.out.println("    Member identifier must be the letter M, a hyphen, and 4 digits (e.g. M-0042). Please try again.");
            System.out.print("  Member identifier              : ");
            memberId = scanner.next();
        }

        System.out.print("  Member name                    : ");
        scanner.nextLine();
        String memberName = scanner.nextLine();
        while (memberName.trim().isEmpty()) {
            System.out.print("    Member name cannot be empty. Re-enter: ");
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
        while (!scanner.hasNextDouble()) {
            System.out.println("    Mass must be a numeric value greater than 0 and not more than 5000. Please try again.");
            System.out.print("  Mass in kg                     : ");
            scanner.next();
        }
        double mass = scanner.nextDouble();
        while (mass <= 0 || mass > 5000) {
            System.out.println("    Mass must be above 0 and not more than 5000. Please try again.");
            System.out.print("  Mass in kg                     : ");
            while (!scanner.hasNextDouble()) {
                System.out.println("    Mass must be a numeric value greater than 0 and not more than 5000. Please try again.");
                System.out.print("  Mass in kg                     : ");
                scanner.next();
            }
            mass = scanner.nextDouble();
        }

        System.out.print("  Quality score (0-100)          : ");
        while (!scanner.hasNextInt()) {
            System.out.println("    Quality score must be a whole number from 0 to 100. Please try again.");
            System.out.print("  Quality score (0-100)          : ");
            scanner.next();
        }
        int score = scanner.nextInt();
        while (score < 0 || score > 100) {
            System.out.println("    Quality score must be between 0 and 100. Please try again.");
            System.out.print("  Quality score (0-100)          : ");
            while (!scanner.hasNextInt()) {
                System.out.println("    Quality score must be a whole number from 0 to 100. Please try again.");
                System.out.print("  Quality score (0-100)          : ");
                scanner.next();
            }
            score = scanner.nextInt();
        }

        System.out.print("  Week of delivery (1-20)        : ");
        while (!scanner.hasNextInt()) {
            System.out.println("    Week must be a whole number between 1 and 20. Please try again.");
            System.out.print("  Week of delivery (1-20)        : ");
            scanner.next();
        }
        int week = scanner.nextInt();
        while (week < 1 || week > 20) {
            System.out.print("    Week must be between 1 and 20. Re-enter: ");
            while (!scanner.hasNextInt()) {
                System.out.println("    Week must be a whole number between 1 and 20. Please try again.");
                System.out.print("    Week must be between 1 and 20. Re-enter: ");
                scanner.next();
            }
            week = scanner.nextInt();
        }

        // Polymorphic Produce object lookup
        Produce crop = ProduceFactory.getProduce(code);
        double basePrice = crop.getBasePrice();
        double gradeMult = getGradeMultiplier(score);
        double catMult = crop.getCategoryMultiplier();
        String gradeLetter = getGradeLetter(score);
        double step1 = mass * basePrice;
        double step2 = step1 * gradeMult;
        double step3 = step2 * catMult;
        double commission = (score < 50) ? 0.0 : (step3 * 0.05);
        double transport  = (score < 50) ? 0.0 : (mass * 2.0);
        double netPayable = (score < 50) ? 0.0 : (step3 - commission - transport);
        // Update member aggregations
        memberTotals.put(memberId, memberTotals.getOrDefault(memberId, 0.0) + netPayable);
        memberNames.put(memberId, memberName);
        distinctMembers.add(memberId);
        // Create delivery record & add to collection
        String deliveryId = String.format("D-%d", 1001 + deliveries.size());
        Delivery d = new Delivery(deliveryId, memberId, memberName, crop, mass, score, week, netPayable);
        deliveries.add(d);

        // Group delivery into Member domain object
        Member member = membersMap.get(memberId);
        if (member == null) {
            member = new Member(memberId, memberName);
            membersMap.put(memberId, member);
        }
        member.addDelivery(d);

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

    public static void generateSeasonReport() {
        if (deliveries.isEmpty()) {
            System.out.println("\n  No deliveries recorded yet this season. Record deliveries first.");
            return;
        }

        String outputPath = "output/season-report.docx";
        try {
            System.out.printf("\n  Writing %s ... %d member sections, done.%n", outputPath, membersMap.size());
            WordReportGenerator.generateReport(outputPath, deliveries, membersMap, weeklyVolume);
            System.out.println("  Report generated successfully: " + outputPath);
        } catch (java.io.FileNotFoundException e) {
            System.out.println("\n  ERROR: Cannot write to " + outputPath + ".");
            System.out.println("  " + e.getMessage());
        } catch (java.nio.file.AccessDeniedException e) {
            System.out.println("\n  ERROR: Permission denied creating " + outputPath + ".");
            System.out.println("  " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n  ERROR: Failed to generate season report: " + e.getMessage());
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
        Produce p = ProduceFactory.getProduce(code);
        return (p != null) ? p.getBasePrice() : 0.0;
    }
    public static double getCatMultiplier(String code) {
        Produce p = ProduceFactory.getProduce(code);
        return (p != null) ? p.getCategoryMultiplier() : 1.0;
    }
    public static int getCropIndex(String code) {
        for (int i = 0; i < PRODUCE_CODES.length; i++) {
            if (PRODUCE_CODES[i].equalsIgnoreCase(code)) {
                return i;
            }
        }
        return -1;
    }
    public static double calculatePayment(double mass, Produce crop, int score) {
        if (score < 50) return 0.0;
        double step3 = mass * crop.getBasePrice() * getGradeMultiplier(score) * crop.getCategoryMultiplier();
        double commission = step3 * 0.05;
        double transport = mass * 2.0;
        return step3 - commission - transport;
    }
    public static double calculatePayment(double mass, String code, int score) {
        Produce crop = ProduceFactory.getProduce(code);
        return calculatePayment(mass, crop, score);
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