import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Member ID: ");
        String member = scanner.next();
        System.out.print("Delivery Mass: ");
        double deliveryMass = scanner.nextDouble();
        System.out.print("Quality Score: ");
        int qualityScore = scanner.nextInt();
        System.out.printf("Member: %s | Mass: %.2f kg | Score: %d%n", member, deliveryMass, qualityScore);

    }
}