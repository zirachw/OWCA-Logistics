package org.labpro.ctf.model.impl;

import java.util.ArrayList;
import java.util.Collection;
import org.labpro.ctf.model.ParcelSearcher;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.search.ParcelSearchCriteria;
import org.labpro.ctf.model.search.ParcelSearchStrategy;
import org.labpro.ctf.model.search.strategies.ParcelCompositeSearchStrategy;

/**
 * Concrete implementation of ParcelSearcher. Follows Dependency Inversion Principle by depending on
 * ParcelSearchStrategy abstraction.
 */
public class ParcelSearcherImpl<T extends Parcel> implements ParcelSearcher<T> {
    private final Collection<T> parcels;
    private final ParcelSearchStrategy searchStrategy;

    /**
     * Constructor with dependency injection
     *
     * @param parcels Collection of parcels to search from (null will be converted to empty list)
     * @param searchStrategy Strategy to use for searching
     */
    public ParcelSearcherImpl(Collection<T> parcels, ParcelSearchStrategy searchStrategy) {
        this.parcels = parcels != null ? new ArrayList<>(parcels) : new ArrayList<>();
        this.searchStrategy = searchStrategy != null ? searchStrategy : createDefaultStrategy();
    }

    /**
     * Constructor with default composite strategy
     *
     * @param parcels Collection of parcels to search from (null will be converted to empty list)
     */
    public ParcelSearcherImpl(Collection<T> parcels) {
        this(parcels, createDefaultStrategy());
    }

    @Override
    public Collection<? extends T> search(ParcelSearchCriteria criteria) {
        if (criteria == null) {
            return new ArrayList<>(parcels);
        }

        return searchStrategy.apply(parcels, criteria);
    }

    /**
     * Update the parcels collection
     *
     * @param newParcels New collection of parcels (null will be converted to empty list)
     */
    public void updateParcels(Collection<T> newParcels) {
        this.parcels.clear();
        if (newParcels != null) {
            this.parcels.addAll(newParcels);
        }
    }

    /**
     * Add parcel to collection
     *
     * @param parcel Parcel to add (null will be ignored)
     */
    public void addParcel(T parcel) {
        if (parcel != null) {
            this.parcels.add(parcel);
        }
    }

    /**
     * Remove parcel from collection
     *
     * @param parcel Parcel to remove
     * @return true if parcel was removed
     */
    public boolean removeParcel(T parcel) {
        return this.parcels.remove(parcel);
    }

    /**
     * Get the current search strategy
     *
     * @return Current search strategy
     */
    public ParcelSearchStrategy getSearchStrategy() {
        return searchStrategy;
    }

    /**
     * Get total number of parcels
     *
     * @return Number of parcels in collection
     */
    public int getTotalParcels() {
        return parcels.size();
    }

    /**
     * Get all parcels without filtering
     *
     * @return All parcels in collection
     */
    public Collection<T> getAllParcels() {
        return new ArrayList<>(parcels);
    }

    /**
     * Check if collection is empty
     *
     * @return true if no parcels
     */
    public boolean isEmpty() {
        return parcels.isEmpty();
    }

    /**
     * Create default composite strategy
     *
     * @return ParcelSearchStrategy instance
     */
    private static ParcelSearchStrategy createDefaultStrategy() {
        return new ParcelCompositeSearchStrategy();
    }

    /**
     * Search with different strategy temporarily
     *
     * @param criteria Search criteria
     * @param strategy Temporary strategy to use
     * @return Search results
     */
    public Collection<? extends T> searchWith(
            ParcelSearchCriteria criteria, ParcelSearchStrategy strategy) {
        if (criteria == null) {
            return new ArrayList<>(parcels);
        }

        return strategy.apply(parcels, criteria);
    }
}
