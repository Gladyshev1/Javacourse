public class Room implements Comparable<Room> {
    private final int number;
    private double price;
    private final int capacity;   // вместимость (кол-во человек)
    private final int stars;      // количество звёзд (уровень комфорта)
    private RoomStatus status;

    public Room(int number, double price, int capacity, int stars) {
        this.number = number;
        this.price = price;
        this.capacity = capacity;
        this.stars = stars;
        this.status = RoomStatus.FREE;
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

    public int getStars() {
        return stars;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    // Естественный порядок (Comparable) - по цене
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
