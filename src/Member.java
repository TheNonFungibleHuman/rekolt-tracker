import java.util.ArrayList;
import java.util.List;

public class Member implements Payable {
    private String memberId;
    private String memberName;
    private List<Delivery> deliveries;

    public Member(String memberId, String memberName) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.deliveries = new ArrayList<>();
    }

    public void addDelivery(Delivery d) {
        deliveries.add(d);
    }

    public List<Delivery> getDeliveries() { return deliveries; }
    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }

    @Override
    public double getNetPayable() {
        double sum = 0.0;
        for (Delivery d : deliveries) {
            sum += d.getNetPayable();
        }
        return sum;
    }

    @Override
    public String getPaymentSummary() {
        return String.format("Member %s (%s) — %d deliveries — Total Payout: %.2f MUR",
                memberId, memberName, deliveries.size(), getNetPayable());
    }
}