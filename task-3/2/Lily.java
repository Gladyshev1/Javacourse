// Lily.java
public class Lily extends Flower {
    public Lily(double price) {
        super("Лилия", price);
    }

    @Override
    public String getDescription() {
        return name + ", цена: " + price + " руб.";
    }
}