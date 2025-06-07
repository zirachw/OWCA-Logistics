package org.labpro.ctf.model.search.strategies;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.stream.Collectors;
import org.labpro.ctf.model.search.SearchCriteria;
import org.labpro.ctf.model.search.SearchField;
import org.labpro.ctf.model.search.SearchStrategy;
import org.labpro.ctf.model.shipment.Shipment;

/** Strategy for filtering shipments by date range. */
public class DateRangeFilterStrategy implements SearchStrategy {

    @Override
    public <T extends Shipment> Collection<T> apply(
            Collection<T> shipments, SearchCriteria criteria) {
        if (!isApplicable(criteria)) {
            return new ArrayList<>(shipments);
        }

        return shipments.stream()
                .filter(shipment -> isWithinDateRange(shipment, criteria))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isApplicable(SearchCriteria criteria) {
        return (criteria.getStartDate() != null || criteria.getEndDate() != null)
                && criteria.getDateField() != null;
    }

    private boolean isWithinDateRange(Shipment shipment, SearchCriteria criteria) {
        Date shipmentDate = getDateByField(shipment, criteria.getDateField());
        if (shipmentDate == null) {
            return false;
        }

        if (criteria.getStartDate() != null && shipmentDate.before(criteria.getStartDate())) {
            return false;
        }

        if (criteria.getEndDate() != null && shipmentDate.after(criteria.getEndDate())) {
            return false;
        }

        return true;
    }

    private Date getDateByField(Shipment shipment, SearchField field) {
        switch (field) {
            case CREATED_DATE:
                return shipment.getCreatedDate();
            case UPDATED_DATE:
                return shipment.getUpdatedDate();
            default:
                return null;
        }
    }
}
