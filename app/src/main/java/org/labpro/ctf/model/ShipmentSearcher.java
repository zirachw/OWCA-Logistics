package org.labpro.ctf.model;

import java.util.Collection;
import org.labpro.ctf.model.search.SearchCriteria;
import org.labpro.ctf.model.shipment.Shipment;

/**
 * Interface for shipment searching with criteria support. Uses wildcard generics for type-safe
 * results that can return different subtypes of Shipment (DomesticShipment, InternationalShipment)
 * without casting.
 *
 * <p>Follows Interface Segregation Principle by providing focused search functionality. Supports
 * Strategy pattern through SearchCriteria and pluggable search algorithms.
 */
public interface ShipmentSearcher<T extends Shipment> {

    /**
     * Search shipments based on criteria with composite filtering support. Supports 3 main filter
     * types from UI: 1. Text search (search bar) - searches across all fields 2. Type filter
     * (dropdown) - All/Domestic/International 3. Status filter (dropdown) - single ShipmentStatus
     * selection
     *
     * <p>All filters are applied with AND logic when multiple criteria are specified.
     *
     * @param criteria Search criteria containing filter parameters
     * @return Collection of shipments matching criteria, using wildcard for type flexibility - Can
     *     return Collection<DomesticShipment>, Collection<InternationalShipment>, or mixed
     *     Collection<Shipment> without requiring casting - Empty collection if no matches found -
     *     Never returns null
     */
    Collection<? extends T> search(SearchCriteria criteria);

    /**
     * Search all shipments without criteria (backward compatibility). Equivalent to calling
     * search(null) or search with empty criteria.
     *
     * @return All available shipments in the collection
     */
    default Collection<? extends T> search() {
        return search(null);
    }
}
