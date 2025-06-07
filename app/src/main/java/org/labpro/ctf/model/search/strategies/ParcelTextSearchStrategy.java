package org.labpro.ctf.model.search.strategies;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.search.ParcelSearchCriteria;
import org.labpro.ctf.model.search.ParcelSearchStrategy;

/**
 * Strategy for text-based search across ALL parcel fields. Implements "Search by anything"
 * functionality as per UI specification. Searches in: ID, status, dimension, weight, type.
 */
public class ParcelTextSearchStrategy implements ParcelSearchStrategy {

    @Override
    public <T extends Parcel> Collection<T> apply(
            Collection<T> parcels, ParcelSearchCriteria criteria) {
        if (!isApplicable(criteria)) {
            return new ArrayList<>(parcels);
        }

        String query = criteria.getTextQuery().toLowerCase().trim();

        return parcels.stream()
                .filter(parcel -> matchesTextQuery(parcel, query))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isApplicable(ParcelSearchCriteria criteria) {
        return criteria.hasTextQuery();
    }

    private boolean matchesTextQuery(Parcel parcel, String query) {
        // Search in ID
        if (searchInField(parcel.getId(), query)) {
            return true;
        }

        // Search in status
        String status = parcel.getStatus() ? "registered" : "unregistered";
        if (status.contains(query)) {
            return true;
        }

        // Search in type
        if (searchInField(parcel.getType(), query)) {
            return true;
        }

        // Search in weight
        String weightStr = String.valueOf(parcel.getWeight());
        if (weightStr.contains(query)) {
            return true;
        }

        // Search in dimensions
        if (parcel.getDimension() != null) {
            String dimensionStr = parcel.getDimension().toString().toLowerCase();
            if (dimensionStr.contains(query)) {
                return true;
            }

            // Also search individual dimension values
            String lengthStr = String.valueOf(parcel.getDimension().getLength());
            String widthStr = String.valueOf(parcel.getDimension().getWidth());
            String heightStr = String.valueOf(parcel.getDimension().getHeight());

            if (lengthStr.contains(query)
                    || widthStr.contains(query)
                    || heightStr.contains(query)) {
                return true;
            }
        }

        return false;
    }

    /** Helper method to search in a string field safely */
    private boolean searchInField(String field, String query) {
        return field != null && field.toLowerCase().contains(query);
    }
}
