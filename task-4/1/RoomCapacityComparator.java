import java.util.Comparator;

public class RoomCapacityComparator implements Comparator<Room> {
    @Override
    public int compare(Room r1, Room r2) {
        return Integer.compare(r1.getCapacity(), r2.getCapacity());
    }
}
