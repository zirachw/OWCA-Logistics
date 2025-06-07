package org.labpro.ctf.model.search.strategies;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;
import org.labpro.ctf.model.search.CourierSearchCriteria;
import org.labpro.ctf.model.search.CourierSearchStrategy;
import org.labpro.ctf.model.user.Courier;

/**
 * Strategy for filtering couriers by gender using dropdown selection. Supports: "All", "Male",
 * "Female", "Other" options.
 */
public class CourierGenderFilterStrategy implements CourierSearchStrategy {

    @Override
    public <T extends Courier> Collection<T> apply(
            Collection<T> couriers, CourierSearchCriteria criteria) {
        if (!isApplicable(criteria)) {
            return new ArrayList<>(couriers);
        }

        String genderFilter = criteria.getGenderFilter().toLowerCase();

        return couriers.stream()
                .filter(courier -> matchesGenderFilter(courier, genderFilter))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isApplicable(CourierSearchCriteria criteria) {
        return criteria.hasGenderFilter();
    }

    private boolean matchesGenderFilter(Courier courier, String genderFilter) {
        // "All" means no filtering
        if ("all".equals(genderFilter)) {
            return true;
        }

        if (courier.getGender() == null) {
            return false;
        }

        String courierGender = courier.getGender().toString().toLowerCase();

        return courierGender.equals(genderFilter);
    }
}
