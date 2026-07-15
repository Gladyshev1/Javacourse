// Tulip.java
public class Tulip extends Flower {
    public Tulip(double price) {
        super("Тюльпан", price);
    }

    @Override
    public String getDescription() {
        return name + ", цена: " + price + " руб.";
    }
}