// Bouquet.java
import java.util.ArrayList;
import java.util.List;

public class Bouquet {
    private List<Flower> flowers = new ArrayList<>();

    public void addFlower(Flower flower) {
        flowers.add(flower);
    }

    public double getTotalPrice() {
        double total = 0;
        for (Flower flower : flowers) {
            total += flower.getPrice();
        }
        return total;
    }

    public void printComposition() {
        System.out.println("Состав букета:");
        for (Flower flower : flowers) {
            System.out.println("- " + flower.getDescription());
        }
    }
}