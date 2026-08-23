public class Delivery implements Payable {
    private String deliveryId;
    private String memberId;
    private String memberName;
    private Produce produce;
    private double mass;
    private int qualityScore;
    private int week;
    private double netPayable;

    public Delivery(String deliveryId, String memberId, String memberName,
                    Produce produce, double mass, int qualityScore, int week, double netPayable) {
        this.deliveryId = deliveryId;
        this.memberId = memberId;
        this.memberName = memberName;
        this.produce = produce;
        this.mass = mass;
        this.qualityScore = qualityScore;
        this.week = week;
        this.netPayable = netPayable;
    }

    public String getDeliveryId() { return deliveryId; }
    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public Produce getProduce() { return produce; }
    public String getProduceCode() { return produce.getCode(); }
    public double getMass() { return mass; }
    public int getQualityScore() { return qualityScore; }
    public int getWeek() { return week; }

    @Override
    public double getNetPayable() { return netPayable; }

    @Override
    public String getPaymentSummary() {
        return String.format("%s | %s | %.1f kg %s | Net: %.2f MUR",
                deliveryId, memberId, mass, produce.getCode(), netPayable);
    }
}