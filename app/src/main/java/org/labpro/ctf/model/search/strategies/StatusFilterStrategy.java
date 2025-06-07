package org.labpro.ctf.model.search.strategies;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;
import org.labpro.ctf.model.search.SearchCriteria;
import org.labpro.ctf.model.search.SearchStrategy;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.shipment.ShipmentStatus;

/** Strategy for filtering shipments by single status selection from dropdown. */
public class StatusFilterStrategy implements SearchStrategy {

    @Override
    public <T extends Shipment> Collection<T> apply(
            Collection<T> shipments, SearchCriteria criteria) {
        if (!isApplicable(criteria)) {
            return new ArrayList<>(shipments);
        }

        ShipmentStatus statusFilter = criteria.getStatusFilter();

        return shipments.stream()
                .filter(shipment -> shipment.getStatus() == statusFilter)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isApplicable(SearchCriteria criteria) {
        return criteria.hasStatusFilter();
    }
}
