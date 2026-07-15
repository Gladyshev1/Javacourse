package hotel.model.comparator;

import hotel.model.ServiceUsage;
import java.util.Comparator;

public class ServiceUsagePriceComparator implements Comparator<ServiceUsage> {
    @Override
    public int compare(ServiceUsage u1, ServiceUsage u2) {
        return Double.compare(u1.getService().getPrice(), u2.getService().getPrice());
    }
}
