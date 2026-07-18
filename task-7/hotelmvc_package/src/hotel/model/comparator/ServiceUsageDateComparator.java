package hotel.model.comparator;

import hotel.model.ServiceUsage;
import java.util.Comparator;

public class ServiceUsageDateComparator implements Comparator<ServiceUsage> {
    @Override
    public int compare(ServiceUsage u1, ServiceUsage u2) {
        return u1.getDate().compareTo(u2.getDate());
    }
}
