package hotel.model.comparator;

import hotel.model.Stay;
import java.util.Comparator;

public class StayCheckoutDateComparator implements Comparator<Stay> {
    @Override
    public int compare(Stay s1, Stay s2) {
        return s1.getPlannedCheckoutDate().compareTo(s2.getPlannedCheckoutDate());
    }
}
