public class Delivery {
    private String deliveryId;
    private String memberId;
    private String memberName;
    private String produceCode;
    private double mass;
    private int qualityScore;
    private int week;
    private double netPayable;

    public Delivery(String deliveryId, String memberId, String memberName,
                    String produceCode, double mass, int qualityScore, int week, double netPayable) {
        this.deliveryId = deliveryId;
        this.memberId = memberId;
        this.memberName = memberName;
        this.produceCode = produceCode;
        this.mass = mass;
        this.qualityScore = qualityScore;
        this.week = week;
        this.netPayable = netPayable;
    }

    public String getDeliveryId() { return deliveryId; }
    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public String getProduceCode() { return produceCode; }
    public double getMass() { return mass; }
    public int getQualityScore() { return qualityScore; }
    public int getWeek() { return week; }
    public double getNetPayable() { return netPayable; }
}

