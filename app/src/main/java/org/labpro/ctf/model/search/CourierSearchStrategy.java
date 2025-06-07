package org.labpro.ctf.model.search;

import java.util.Collection;
import org.labpro.ctf.model.user.Courier;

/**
 * Strategy interface for different courier search algorithms. Follows Strategy pattern and
 * Interface Segregation Principle.
 */
public interface CourierSearchStrategy {
    /**
     * Apply search strategy to filter couriers
     *
     * @param couriers Collection of couriers to filter
     * @param criteria Search criteria to apply
     * @return Filtered collection of couriers
     */
    <T extends Courier> Collection<T> apply(Collection<T> couriers, CourierSearchCriteria criteria);

    /**
     * Check if this strategy is applicable for the given criteria
     *
     * @param criteria Search criteria to check
     * @return true if strategy can be applied
     */
    boolean isApplicable(CourierSearchCriteria criteria);
}
