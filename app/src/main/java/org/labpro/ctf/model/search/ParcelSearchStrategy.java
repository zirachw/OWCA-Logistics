package org.labpro.ctf.model.search;

import java.util.Collection;
import org.labpro.ctf.model.parcel.Parcel;

/**
 * Strategy interface for different parcel search algorithms. Follows Strategy pattern and Interface
 * Segregation Principle.
 */
public interface ParcelSearchStrategy {
    /**
     * Apply search strategy to filter parcels
     *
     * @param parcels Collection of parcels to filter
     * @param criteria Search criteria to apply
     * @return Filtered collection of parcels
     */
    <T extends Parcel> Collection<T> apply(Collection<T> parcels, ParcelSearchCriteria criteria);

    /**
     * Check if this strategy is applicable for the given criteria
     *
     * @param criteria Search criteria to check
     * @return true if strategy can be applied
     */
    boolean isApplicable(ParcelSearchCriteria criteria);
}
