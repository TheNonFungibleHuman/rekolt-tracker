import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        double mass = 100.0;
        int score = 56;
        double step1, step2, step3, commission, transport, netPayable;

        if(score < 50){
            step1 = 0.0;
            step2 = 0.0;
            step3 = 0.0;
            commission = 0.0;
            transport = 0.0;
            netPayable = 0.0;
            System.out.println("Delivery REJECTED — 0 value, 0 deductions.");
        } else {
            step1 = mass * 90.0;
            step2 = step1 * 1.15;
            step3 = step2;
            commission = step3 * 0.05;
            transport = mass * 2.0;
            netPayable = step3 - commission - transport;
        }
        System.out.printf("NetPayable: %.2f MUR%n", netPayable);
    }
}