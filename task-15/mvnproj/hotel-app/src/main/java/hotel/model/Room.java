package hotel.model;

import java.io.Serializable;

public class Room implements Comparable<Room>, Serializable {

    private static final long serialVersionUID = 1L;

    // Номер комнаты уникален и одновременно играет роль идентификатора сущности (ID)
    // для импорта/экспорта - отдельное поле id избыточно.
    private final int number;
    private double price;
    private int capacity;
    private int stars;
    private RoomStatus status;

    public Room(int number, double price, int capacity, int stars) {
        this.number = number;
        this.price = price;
        this.capacity = capacity;
        this.stars = stars;
        this.status = RoomStatus.FREE;
    }

    /** Идентификатор сущности для импорта/экспорта (совпадает с номером комнаты). */
    public int getId() {
        return number;
    }
    public int getNumber() {
        return number;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    public int getStars() {
        return stars;
    }
    public void setStars(int stars) {
        this.stars = stars;
    }
    public RoomStatus getStatus() {
        return status;
    }
    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    @Override
    public int compareTo(Room other) {
        return Double.compare(this.price, other.price);
    }

    @Override
    public String toString() {
        return "Номер " + number + " [цена: " + price + " руб., вместимость: " + capacity
                + " чел., звёзд: " + stars + ", статус: " + status + "]";
    }
}
