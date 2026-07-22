package hotel.model;

public class PricedItem {
    private final String name;
    private final PriceCategory category;
    private final double price;

    public PricedItem(String name, PriceCategory category, double price) {
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public String getName() {
        return name;
    }
    public PriceCategory getCategory() {
        return category;
    }
    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return "[" + category + "] " + name + " - " + price + " руб.";
    }
}
