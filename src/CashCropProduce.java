public class CashCropProduce extends Produce {
    public CashCropProduce(String code, String name, double basePrice) {
        super(code, name, basePrice);
    }
    @Override public double getCategoryMultiplier() { return 1.10; }
    @Override public String getCategoryName() { return "Cash Crop"; }
}