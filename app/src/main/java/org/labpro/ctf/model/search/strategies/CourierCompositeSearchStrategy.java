package org.labpro.ctf.model.search.strategies;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import org.labpro.ctf.model.search.CourierSearchCriteria;
import org.labpro.ctf.model.search.CourierSearchStrategy;
import org.labpro.ctf.model.user.Courier;

/**
 * Composite strategy that applies UI-based search filters sequentially for couriers. Implements the
 * two main UI filters: Text Search, Gender Filter. All filters are applied simultaneously (AND
 * logic) as per UI specification.
 */
public class CourierCompositeSearchStrategy implements CourierSearchStrategy {
    private final List<CourierSearchStrategy> strategies;

    public CourierCompositeSearchStrategy() {
        this.strategies =
                Arrays.asList(
                        new CourierTextSearchStrategy(), // Search bar functionality
                        new CourierGenderFilterStrategy() // Gender dropdown
                        );
    }

    public CourierCompositeSearchStrategy(List<CourierSearchStrategy> strategies) {
        this.strategies = new ArrayList<>(strategies);
    }

    @Override
    public <T extends Courier> Collection<T> apply(
            Collection<T> couriers, CourierSearchCriteria criteria) {
        Collection<T> result = new ArrayList<>(couriers);

        // Apply each applicable strategy sequentially (AND logic)
        for (CourierSearchStrategy strategy : strategies) {
            if (strategy.isApplicable(criteria)) {
                result = strategy.apply(result, criteria);
            }
        }

        return result;
    }

    @Override
    public boolean isApplicable(CourierSearchCriteria criteria) {
        // Composite strategy is always applicable
        return true;
    }

    /** Add custom strategy (for extensibility) */
    public void addStrategy(CourierSearchStrategy strategy) {
        this.strategies.add(strategy);
    }

    /** Remove strategy (for extensibility) */
    public void removeStrategy(CourierSearchStrategy strategy) {
        this.strategies.remove(strategy);
    }

    /** Get current strategies */
    public List<CourierSearchStrategy> getStrategies() {
        return new ArrayList<>(strategies);
    }
}
