package org.labpro.ctf.model.impl;

import java.util.ArrayList;
import java.util.Collection;
import org.labpro.ctf.model.CourierSearcher;
import org.labpro.ctf.model.search.CourierSearchCriteria;
import org.labpro.ctf.model.search.CourierSearchStrategy;
import org.labpro.ctf.model.search.strategies.CourierCompositeSearchStrategy;
import org.labpro.ctf.model.user.Courier;

/**
 * Concrete implementation of CourierSearcher. Follows Dependency Inversion Principle by depending
 * on CourierSearchStrategy abstraction.
 */
public class CourierSearcherImpl<T extends Courier> implements CourierSearcher<T> {
    private final Collection<T> couriers;
    private final CourierSearchStrategy searchStrategy;

    /**
     * Constructor with dependency injection
     *
     * @param couriers Collection of couriers to search from (null will be converted to empty list)
     * @param searchStrategy Strategy to use for searching
     */
    public CourierSearcherImpl(Collection<T> couriers, CourierSearchStrategy searchStrategy) {
        this.couriers = couriers != null ? new ArrayList<>(couriers) : new ArrayList<>();
        this.searchStrategy = searchStrategy != null ? searchStrategy : createDefaultStrategy();
    }

    /**
     * Constructor with default composite strategy
     *
     * @param couriers Collection of couriers to search from (null will be converted to empty list)
     */
    public CourierSearcherImpl(Collection<T> couriers) {
        this(couriers, createDefaultStrategy());
    }

    @Override
    public Collection<? extends T> search(CourierSearchCriteria criteria) {
        if (criteria == null) {
            return new ArrayList<>(couriers);
        }

        return searchStrategy.apply(couriers, criteria);
    }

    /**
     * Update the couriers collection
     *
     * @param newCouriers New collection of couriers (null will be converted to empty list)
     */
    public void updateCouriers(Collection<T> newCouriers) {
        this.couriers.clear();
        if (newCouriers != null) {
            this.couriers.addAll(newCouriers);
        }
    }

    /**
     * Add courier to collection
     *
     * @param courier Courier to add (null will be ignored)
     */
    public void addCourier(T courier) {
        if (courier != null) {
            this.couriers.add(courier);
        }
    }

    /**
     * Remove courier from collection
     *
     * @param courier Courier to remove
     * @return true if courier was removed
     */
    public boolean removeCourier(T courier) {
        return this.couriers.remove(courier);
    }

    /**
     * Get the current search strategy
     *
     * @return Current search strategy
     */
    public CourierSearchStrategy getSearchStrategy() {
        return searchStrategy;
    }

    /**
     * Get total number of couriers
     *
     * @return Number of couriers in collection
     */
    public int getTotalCouriers() {
        return couriers.size();
    }

    /**
     * Get all couriers without filtering
     *
     * @return All couriers in collection
     */
    public Collection<T> getAllCouriers() {
        return new ArrayList<>(couriers);
    }

    /**
     * Check if collection is empty
     *
     * @return true if no couriers
     */
    public boolean isEmpty() {
        return couriers.isEmpty();
    }

    /**
     * Create default composite strategy
     *
     * @return CourierSearchStrategy instance
     */
    private static CourierSearchStrategy createDefaultStrategy() {
        return new CourierCompositeSearchStrategy();
    }

    /**
     * Search with different strategy temporarily
     *
     * @param criteria Search criteria
     * @param strategy Temporary strategy to use
     * @return Search results
     */
    public Collection<? extends T> searchWith(
            CourierSearchCriteria criteria, CourierSearchStrategy strategy) {
        if (criteria == null) {
            return new ArrayList<>(couriers);
        }

        return strategy.apply(couriers, criteria);
    }
}
