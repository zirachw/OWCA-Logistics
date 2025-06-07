package org.labpro.ctf.model.search.strategies;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.search.ParcelSearchCriteria;
import org.labpro.ctf.model.search.ParcelSearchStrategy;

/**
 * Composite strategy that applies UI-based search filters sequentially for parcels. Implements the
 * two main UI filters: Text Search, Status Filter. All filters are applied simultaneously (AND
 * logic) as per UI specification.
 */
public class ParcelCompositeSearchStrategy implements ParcelSearchStrategy {
    private final List<ParcelSearchStrategy> strategies;

    public ParcelCompositeSearchStrategy() {
        this.strategies =
                Arrays.asList(
                        new ParcelTextSearchStrategy(), // Search bar functionality
                        new ParcelStatusFilterStrategy() // Status dropdown
                        );
    }

    public ParcelCompositeSearchStrategy(List<ParcelSearchStrategy> strategies) {
        this.strategies = new ArrayList<>(strategies);
    }

    @Override
    public <T extends Parcel> Collection<T> apply(
            Collection<T> parcels, ParcelSearchCriteria criteria) {
        Collection<T> result = new ArrayList<>(parcels);

        // Apply each applicable strategy sequentially (AND logic)
        for (ParcelSearchStrategy strategy : strategies) {
            if (strategy.isApplicable(criteria)) {
                result = strategy.apply(result, criteria);
            }
        }

        return result;
    }

    @Override
    public boolean isApplicable(ParcelSearchCriteria criteria) {
        // Composite strategy is always applicable
        return true;
    }

    /** Add custom strategy (for extensibility) */
    public void addStrategy(ParcelSearchStrategy strategy) {
        this.strategies.add(strategy);
    }

    /** Remove strategy (for extensibility) */
    public void removeStrategy(ParcelSearchStrategy strategy) {
        this.strategies.remove(strategy);
    }

    /** Get current strategies */
    public List<ParcelSearchStrategy> getStrategies() {
        return new ArrayList<>(strategies);
    }
}
