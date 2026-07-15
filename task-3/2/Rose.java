// Rose.java
public class Rose extends Flower {
    private String color;

    public Rose(String color, double price) {
        super("Роза", price);
        this.color = color;
    }

    @Override
    public String getDescription() {
        return name + " (" + color + "), цена: " + price + " руб.";
    }
}