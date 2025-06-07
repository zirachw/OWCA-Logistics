package org.labpro.ctf.model.search.strategies;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;
import org.labpro.ctf.model.search.SearchCriteria;
import org.labpro.ctf.model.search.SearchStrategy;
import org.labpro.ctf.model.shipment.DomesticShipment;
import org.labpro.ctf.model.shipment.Shipment;

/**
 * Strategy for filtering shipments by type using dropdown selection. Supports: "All", "Domestic",
 * "International" options.
 */
public class TypeFilterStrategy implements SearchStrategy {

    @Override
    public <T extends Shipment> Collection<T> apply(
            Collection<T> shipments, SearchCriteria criteria) {
        if (!isApplicable(criteria)) {
            return new ArrayList<>(shipments);
        }

        String typeFilter = criteria.getShipmentTypeFilter().toLowerCase();

        return shipments.stream()
                .filter(shipment -> matchesTypeFilter(shipment, typeFilter))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isApplicable(SearchCriteria criteria) {
        return criteria.hasTypeFilter();
    }

    private boolean matchesTypeFilter(Shipment shipment, String typeFilter) {
        // "All" means no filtering
        if ("all".equals(typeFilter)) {
            return true;
        }

        String shipmentType = (shipment instanceof DomesticShipment) ? "domestic" : "international";

        return shipmentType.equals(typeFilter);
    }
}
