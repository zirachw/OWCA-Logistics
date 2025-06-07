package org.labpro.ctf.model;

import java.util.Collection;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.search.ParcelSearchCriteria;

/**
 * Interface for parcel searching with criteria support. Uses wildcard generics for type-safe
 * results. Follows Interface Segregation Principle by providing focused search functionality.
 */
public interface ParcelSearcher<T extends Parcel> {

    /**
     * Search parcels based on criteria with composite filtering support. Supports 2 main filter
     * types from UI: 1. Text search (search bar) - searches across all fields 2. Status filter
     * (dropdown) - All/Registered/Unregistered
     *
     * <p>All filters are applied with AND logic when multiple criteria are specified.
     *
     * @param criteria Search criteria containing filter parameters
     * @return Collection of parcels matching criteria, using wildcard for type flexibility
     */
    Collection<? extends T> search(ParcelSearchCriteria criteria);

    /** Search all parcels without criteria (backward compatibility). */
    default Collection<? extends T> search() {
        return search(null);
    }
}
