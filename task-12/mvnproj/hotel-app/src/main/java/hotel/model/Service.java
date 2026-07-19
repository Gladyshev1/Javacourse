package hotel.model;

import java.io.Serializable;

public class Service implements Comparable<Service>, Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private String name;
    private double price;

    public Service(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public int compareTo(Service other) {
        return Double.compare(this.price, other.price);
    }

    @Override
    public String toString() {
        return "Услуга #" + id + " '" + name + "' [цена: " + price + " руб.]";
    }
}
