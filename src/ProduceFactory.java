public class ProduceFactory {
    public static Produce getProduce(String code) {
        switch (code.toUpperCase()) {
            case "MZE": return new CerealProduce("MZE", "Maize", 30.0);
            case "BNS": return new CerealProduce("BNS", "Beans", 90.0);
            case "POT": return new PerishableProduce("POT", "Potatoes", 45.0);
            case "TEA": return new CashCropProduce("TEA", "Tea", 25.0);
            default: return null;
        }
    }
}