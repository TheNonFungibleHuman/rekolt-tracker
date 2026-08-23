public class CerealProduce extends Produce {
    public CerealProduce(String code, String name, double basePrice) {
        super(code, name, basePrice);
    }
    @Override public double getCategoryMultiplier() { return 1.00; }
    @Override public String getCategoryName() { return "Cereal"; }
}