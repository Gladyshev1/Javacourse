public class Room {
    private final int number;
    private double price;
    private RoomStatus status;
    private String guestName;

    public Room(int number, double price) {
        this.number = number;
        this.price = price;
        this.status = RoomStatus.FREE;
        this.guestName = null;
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

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    @Override
    public String toString() {
        String info = "Номер " + number + " [цена: " + price + " руб., статус: " + status;
        if (guestName != null) {
            info += ", гость: " + guestName;
        }
        info += "]";
        return info;
    }
}
