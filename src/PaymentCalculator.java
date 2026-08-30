import java.util.Scanner;

public class PaymentCalculator {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Member ID: ");
        String memberId = scanner.next();
        while (!memberId.matches("^M-\\d{4}$")) {
            System.out.println("  Member identifier must be the letter M, a hyphen, and 4 digits (e.g. M-0042). Please try again.");
            System.out.print("Member ID: ");
            memberId = scanner.next();
        }

        System.out.print("Produce code (MZE/BNS/POT/TEA): ");
        String code = scanner.next().toUpperCase();
        while (!code.equals("MZE") && !code.equals("BNS") && !code.equals("POT") && !code.equals("TEA")) {
            System.out.println("  Invalid code. Must be MZE, BNS, POT, or TEA.");
            System.out.print("Produce code (MZE/BNS/POT/TEA): ");
            code = scanner.next().toUpperCase();
        }

        System.out.print("Mass in kg: ");
        while (!scanner.hasNextDouble()) {
            System.out.println("  Mass must be a numeric value greater than 0 and not more than 5000. Please try again.");
            System.out.print("Mass in kg: ");
            scanner.next();
        }
        double mass = scanner.nextDouble();
        while (mass <= 0 || mass > 5000) {
            System.out.println("  Mass must be above 0 and not more than 5000. Please try again.");
            System.out.print("Mass in kg: ");
            while (!scanner.hasNextDouble()) {
                System.out.println("  Mass must be a numeric value greater than 0 and not more than 5000. Please try again.");
                System.out.print("Mass in kg: ");
                scanner.next();
            }
            mass = scanner.nextDouble();
        }

        System.out.print("Quality score (0-100): ");
        while (!scanner.hasNextInt()) {
            System.out.println("  Quality score must be a whole number from 0 to 100. Please try again.");
            System.out.print("Quality score (0-100): ");
            scanner.next();
        }
        int score = scanner.nextInt();
        while (score < 0 || score > 100) {
            System.out.println("  Quality score must be between 0 and 100. Please try again.");
            System.out.print("Quality score (0-100): ");
            while (!scanner.hasNextInt()) {
                System.out.println("  Quality score must be a whole number from 0 to 100. Please try again.");
                System.out.print("Quality score (0-100): ");
                scanner.next();
            }
            score = scanner.nextInt();
        }

        double basePrice = 0.0;
        double catMultiplier = 1.0;
        String produceName = "";

        switch (code) {
            case "MZE":
                basePrice = 30.0;
                catMultiplier = 1.00;
                produceName = "Maize (Cereal)";
                break;
            case "BNS":
                basePrice = 90.0;
                catMultiplier = 1.00;
                produceName = "Beans (Cereal)";
                break;
            case "POT":
                basePrice = 45.0;
                catMultiplier = 0.90;
                produceName = "Potatoes (Perishable)";
                break;
            case "TEA":
                basePrice = 25.0;
                catMultiplier = 1.10;
                produceName = "Tea (Cash Crop)";
                break;
        }

        String gradeLetter;
        double gradeMultiplier;

        if (score >= 85) {
            gradeLetter = "Grade A";
            gradeMultiplier = 1.15;
        } else if (score >= 70) {
            gradeLetter = "Grade B";
            gradeMultiplier = 1.00;
        } else if (score >= 50) {
            gradeLetter = "Grade C";
            gradeMultiplier = 0.85;
        } else {
            gradeLetter = "REJECT";
            gradeMultiplier = 0.00;
        }

        double step1 = mass * basePrice;
        double step2 = step1 * gradeMultiplier;
        double step3 = step2 * catMultiplier;
        double commission;
        double transport;
        double netPayable;

        if (score < 50) {
            step1 = 0.0;
            step2 = 0.0;
            step3 = 0.0;
            commission = 0.0;
            transport = 0.0;
            netPayable = 0.0;
        } else {
            commission = step3 * 0.05;
            transport = mass * 2.0;
            netPayable = step3 - commission - transport;
        }

        System.out.printf("%nDelivery Recorded: %s (%s)%n", memberId, produceName);
        System.out.printf("  Quality Grade:       %s%n", gradeLetter);
        System.out.printf("  Step 1 Base Value  = %10.2f MUR%n", step1);
        System.out.printf("  Step 2 Grade Value = %10.2f MUR%n", step2);
        System.out.printf("  Step 3 Cat Value   = %10.2f MUR%n", step3);
        System.out.printf("  Commission (5%%)   - %10.2f MUR%n", commission);
        System.out.printf("  Transport Levy     - %10.2f MUR%n", transport);
        System.out.printf("  NET PAYABLE        = %10.2f MUR%n%n", netPayable);
    }
}