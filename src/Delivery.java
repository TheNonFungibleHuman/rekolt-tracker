public class Delivery implements Payable, Comparable<Delivery> {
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
    public String getProduceCode() { return (produce != null) ? produce.getCode() : ""; }
    public double getMass() { return mass; }
    public int getQualityScore() { return qualityScore; }
    public int getWeek() { return week; }

    public double getGradeMultiplier() {
        if (qualityScore >= 85) return 1.15;
        if (qualityScore >= 70) return 1.00;
        if (qualityScore >= 50) return 0.85;
        return 0.00;
    }

    public String getGradeLetter() {
        if (qualityScore >= 85) return "Grade A";
        if (qualityScore >= 70) return "Grade B";
        if (qualityScore >= 50) return "Grade C";
        return "REJECT";
    }

    public double getGrossValue() {
        if (qualityScore < 50 || produce == null) return 0.0;
        return mass * produce.getBasePrice() * getGradeMultiplier() * produce.getCategoryMultiplier();
    }

    public double getCommission() {
        return (qualityScore < 50) ? 0.0 : (getGrossValue() * 0.05);
    }

    public double getTransportLevy() {
        return (qualityScore < 50) ? 0.0 : (mass * 2.0);
    }

    @Override
    public double getNetPayable() { return netPayable; }

    @Override
    public String getPaymentSummary() {
        return String.format("%s | %s | %.1f kg %s | Net: %.2f MUR",
                deliveryId, memberId, mass, getProduceCode(), netPayable);
    }

    @Override
    public int compareTo(Delivery other) {
        if (other == null) return 1;
        // Primary ordering: Net payable descending (highest value first)
        int cmp = Double.compare(other.netPayable, this.netPayable);
        if (cmp != 0) return cmp;
        // Secondary ordering: Delivery ID ascending
        return this.deliveryId.compareTo(other.deliveryId);
    }
}