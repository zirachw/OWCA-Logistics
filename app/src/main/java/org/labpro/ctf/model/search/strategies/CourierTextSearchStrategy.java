package org.labpro.ctf.model.search.strategies;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;
import org.labpro.ctf.model.search.CourierSearchCriteria;
import org.labpro.ctf.model.search.CourierSearchStrategy;
import org.labpro.ctf.model.user.Courier;

/**
 * Strategy for text-based search across ALL courier fields. Implements "Search by anything"
 * functionality as per UI specification. Searches in: name, username, gender, birth date.
 */
public class CourierTextSearchStrategy implements CourierSearchStrategy {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy");

    @Override
    public <T extends Courier> Collection<T> apply(
            Collection<T> couriers, CourierSearchCriteria criteria) {
        if (!isApplicable(criteria)) {
            return new ArrayList<>(couriers);
        }

        String query = criteria.getTextQuery().toLowerCase().trim();

        return couriers.stream()
                .filter(courier -> matchesTextQuery(courier, query))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isApplicable(CourierSearchCriteria criteria) {
        return criteria.hasTextQuery();
    }

    private boolean matchesTextQuery(Courier courier, String query) {
        // Search in name
        if (searchInField(courier.getName(), query)) {
            return true;
        }

        // Search in username
        if (searchInField(courier.getUsername(), query)) {
            return true;
        }

        // Search in ID
        if (searchInField(courier.getId(), query)) {
            return true;
        }

        // Search in gender
        if (courier.getGender() != null
                && courier.getGender().toString().toLowerCase().contains(query)) {
            return true;
        }

        // Search in birth date
        if (courier.getBirthDate() != null) {
            String dateStr = DATE_FORMAT.format(courier.getBirthDate()).toLowerCase();
            if (dateStr.contains(query)) {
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
