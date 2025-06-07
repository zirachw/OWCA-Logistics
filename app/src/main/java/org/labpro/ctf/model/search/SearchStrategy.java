package org.labpro.ctf.model.search;

import java.util.Collection;
import org.labpro.ctf.model.shipment.Shipment;

/**
 * Strategy interface for different search algorithms. Follows Strategy pattern and Interface
 * Segregation Principle.
 */
public interface SearchStrategy {
    /**
     * Apply search strategy to filter shipments
     *
     * @param shipments Collection of shipments to filter
     * @param criteria Search criteria to apply
     * @return Filtered collection of shipments
     */
    <T extends Shipment> Collection<T> apply(Collection<T> shipments, SearchCriteria criteria);

    /**
     * Check if this strategy is applicable for the given criteria
     *
     * @param criteria Search criteria to check
     * @return true if strategy can be applied
     */
    boolean isApplicable(SearchCriteria criteria);
}
