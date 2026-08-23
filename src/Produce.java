public abstract class Produce {
    private String code;
    private String name;
    private double basePrice;

    public Produce(String code, String name, double basePrice) {
        this.code = code;
        this.name = name;
        this.basePrice = basePrice;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public double getBasePrice() { return basePrice; }

    public abstract double getCategoryMultiplier();
    public abstract String getCategoryName();
}
