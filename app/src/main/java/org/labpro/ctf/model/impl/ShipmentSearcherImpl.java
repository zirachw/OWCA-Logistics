// ShipmentSearcherImpl.java
package org.labpro.ctf.model.impl;

import java.util.ArrayList;
import java.util.Collection;
import org.labpro.ctf.model.ShipmentSearcher;
import org.labpro.ctf.model.search.SearchCriteria;
import org.labpro.ctf.model.search.SearchStrategy;
import org.labpro.ctf.model.search.factory.SearchStrategyFactory;
import org.labpro.ctf.model.shipment.Shipment;

/**
 * Concrete implementation of ShipmentSearcher. Follows Dependency Inversion Principle by depending
 * on SearchStrategy abstraction. Updated to use UI-optimized strategies by default.
 */
public class ShipmentSearcherImpl<T extends Shipment> implements ShipmentSearcher<T> {
    private final Collection<T> shipments;
    private final SearchStrategy searchStrategy;

    /**
     * Constructor with dependency injection
     *
     * @param shipments Collection of shipments to search from (null will be converted to empty
     *     list)
     * @param searchStrategy Strategy to use for searching
     */
    public ShipmentSearcherImpl(Collection<T> shipments, SearchStrategy searchStrategy) {
        // Handle null collection gracefully - this is the main fix
        this.shipments = shipments != null ? new ArrayList<>(shipments) : new ArrayList<>();
        this.searchStrategy = searchStrategy != null ? searchStrategy : createDefaultStrategy();
    }

    /**
     * Constructor with default UI-optimized strategy
     *
     * @param shipments Collection of shipments to search from (null will be converted to empty
     *     list)
     */
    public ShipmentSearcherImpl(Collection<T> shipments) {
        this(shipments, createDefaultStrategy());
    }

    /**
     * Constructor with strategy type specification
     *
     * @param shipments Collection of shipments to search from (null will be converted to empty
     *     list)
     * @param strategyType Type of strategy ("ui", "api", "text-only", etc.)
     */
    public ShipmentSearcherImpl(Collection<T> shipments, String strategyType) {
        this(shipments, SearchStrategyFactory.createStrategyForUseCase(strategyType));
    }

    @Override
    public Collection<? extends T> search(SearchCriteria criteria) {
        if (criteria == null) {
            return new ArrayList<>(shipments);
        }

        return searchStrategy.apply(shipments, criteria);
    }

    /**
     * Update the shipments collection
     *
     * @param newShipments New collection of shipments (null will be converted to empty list)
     */
    public void updateShipments(Collection<T> newShipments) {
        this.shipments.clear();
        if (newShipments != null) {
            this.shipments.addAll(newShipments);
        }
    }

    /**
     * Add shipment to collection
     *
     * @param shipment Shipment to add (null will be ignored)
     */
    public void addShipment(T shipment) {
        if (shipment != null) {
            this.shipments.add(shipment);
        }
    }

    /**
     * Remove shipment from collection
     *
     * @param shipment Shipment to remove
     * @return true if shipment was removed
     */
    public boolean removeShipment(T shipment) {
        return this.shipments.remove(shipment);
    }

    /**
     * Get the current search strategy
     *
     * @return Current search strategy
     */
    public SearchStrategy getSearchStrategy() {
        return searchStrategy;
    }

    /**
     * Get total number of shipments
     *
     * @return Number of shipments in collection
     */
    public int getTotalShipments() {
        return shipments.size();
    }

    /**
     * Get all shipments without filtering
     *
     * @return All shipments in collection
     */
    public Collection<T> getAllShipments() {
        return new ArrayList<>(shipments);
    }

    /**
     * Check if collection is empty
     *
     * @return true if no shipments
     */
    public boolean isEmpty() {
        return shipments.isEmpty();
    }

    /**
     * Create default UI-optimized strategy
     *
     * @return SearchStrategy instance
     */
    private static SearchStrategy createDefaultStrategy() {
        return SearchStrategyFactory.createUICompositeStrategy();
    }

    /**
     * Search with different strategy temporarily
     *
     * @param criteria Search criteria
     * @param strategy Temporary strategy to use
     * @return Search results
     */
    public Collection<? extends T> searchWith(SearchCriteria criteria, SearchStrategy strategy) {
        if (criteria == null) {
            return new ArrayList<>(shipments);
        }

        return strategy.apply(shipments, criteria);
    }
}
