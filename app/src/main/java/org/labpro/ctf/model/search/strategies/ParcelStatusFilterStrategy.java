package org.labpro.ctf.model.search.strategies;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.search.ParcelSearchCriteria;
import org.labpro.ctf.model.search.ParcelSearchStrategy;

/**
 * Strategy for filtering parcels by status using dropdown selection. Supports: "All", "Registered",
 * "Unregistered" options.
 */
public class ParcelStatusFilterStrategy implements ParcelSearchStrategy {

    @Override
    public <T extends Parcel> Collection<T> apply(
            Collection<T> parcels, ParcelSearchCriteria criteria) {
        if (!isApplicable(criteria)) {
            return new ArrayList<>(parcels);
        }

        String statusFilter = criteria.getStatusFilter().toLowerCase();

        return parcels.stream()
                .filter(parcel -> matchesStatusFilter(parcel, statusFilter))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isApplicable(ParcelSearchCriteria criteria) {
        return criteria.hasStatusFilter();
    }

    private boolean matchesStatusFilter(Parcel parcel, String statusFilter) {
        // "All" means no filtering
        if ("all".equals(statusFilter)) {
            return true;
        }

        boolean isRegistered = parcel.getStatus();
        String parcelStatus = isRegistered ? "registered" : "unregistered";

        return parcelStatus.equals(statusFilter);
    }
}
