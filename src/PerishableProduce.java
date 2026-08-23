public class PerishableProduce extends Produce {
    public PerishableProduce(String code, String name, double basePrice) {
        super(code, name, basePrice);
    }
    @Override public double getCategoryMultiplier() { return 0.90; }
    @Override public String getCategoryName() { return "Perishable"; }
}