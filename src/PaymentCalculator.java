import java.util.Scanner;

public class PaymentCalculator {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Member ID: ");
        String memberId = scanner.next();

        System.out.print("Mass in kg: ");
        double mass = scanner.nextDouble();

        System.out.print("Quality score (0-100): ");
        int score = scanner.nextInt();

        double basePrice       = 90.0;   // BNS beans
        double gradeMultiplier = 1.15;   // Grade A
        double catMultiplier   = 1.00;   // Cereal

        double step1      = mass * basePrice;
        double step2      = step1 * gradeMultiplier;
        double step3      = step2 * catMultiplier;
        double commission = step3 * 0.05;
        double transport  = mass * 2.0;
        double netPayable = step3 - commission - transport;

        System.out.printf("%nDelivery for member: %s%n", memberId);
        System.out.printf("  Step 1 base value    = %10.2f%n", step1);
        System.out.printf("  Step 2 grade A x1.15 = %10.2f%n", step2);
        System.out.printf("  Step 3 cereal x1.00  = %10.2f%n", step3);
        System.out.printf("  Commission 5%%        - %10.2f%n", commission);
        System.out.printf("  Transport levy       - %10.2f%n", transport);
        System.out.printf("  NET PAYABLE          = %10.2f MUR%n%n", netPayable);
    }
}