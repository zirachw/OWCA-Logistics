package org.labpro.ctf.model;

import java.util.Collection;
import org.labpro.ctf.model.search.CourierSearchCriteria;
import org.labpro.ctf.model.user.Courier;

/**
 * Interface for courier searching with criteria support. Uses wildcard generics for type-safe
 * results. Follows Interface Segregation Principle by providing focused search functionality.
 */
public interface CourierSearcher<T extends Courier> {

    /**
     * Search couriers based on criteria with composite filtering support. Supports 2 main filter
     * types from UI: 1. Text search (search bar) - searches across all fields 2. Gender filter
     * (dropdown) - All/Male/Female/Other
     *
     * <p>All filters are applied with AND logic when multiple criteria are specified.
     *
     * @param criteria Search criteria containing filter parameters
     * @return Collection of couriers matching criteria, using wildcard for type flexibility
     */
    Collection<? extends T> search(CourierSearchCriteria criteria);

    /** Search all couriers without criteria (backward compatibility). */
    default Collection<? extends T> search() {
        return search(null);
    }
}
