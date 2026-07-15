package hotel.model.comparator;

import hotel.model.PricedItem;
import java.util.Comparator;

public class PricedItemCategoryPriceComparator implements Comparator<PricedItem> {
    @Override
    public int compare(PricedItem i1, PricedItem i2) {
        int categoryCompare = i1.getCategory().compareTo(i2.getCategory());
        if (categoryCompare != 0) {
            return categoryCompare;
        }
        return Double.compare(i1.getPrice(), i2.getPrice());
    }
}
