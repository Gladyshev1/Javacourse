package hotel.model.comparator;

import hotel.model.Stay;
import java.util.Comparator;

public class StayAlphabeticalComparator implements Comparator<Stay> {
    @Override
    public int compare(Stay s1, Stay s2) {
        return s1.getGuestName().compareToIgnoreCase(s2.getGuestName());
    }
}
