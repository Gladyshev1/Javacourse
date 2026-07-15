public class Task2 {
    public static void main(String[] args) {
        Bouquet bouquet = new Bouquet();

        bouquet.addFlower(new Rose("красная", 150));
        bouquet.addFlower(new Rose("белая", 140));
        bouquet.addFlower(new Tulip(80));
        bouquet.addFlower(new Lily(200));

        bouquet.printComposition();

        System.out.println("Итоговая стоимость букета: " + bouquet.getTotalPrice() + " руб.");
    }
}