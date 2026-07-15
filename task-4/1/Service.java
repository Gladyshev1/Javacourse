public class Service implements Comparable<Service> {
    private final String name;
    private double price;

    public Service(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    // Естественный порядок (Comparable) - по цене
    @Override
    public int compareTo(Service other) {
        return Double.compare(this.price, other.price);
    }

    @Override
    public String toString() {
        return "Услуга '" + name + "' [цена: " + price + " руб.]";
    }
}
