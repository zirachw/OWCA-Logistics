package org.labpro.ctf.model.search.strategies;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import org.labpro.ctf.model.search.SearchCriteria;
import org.labpro.ctf.model.search.SearchStrategy;
import org.labpro.ctf.model.shipment.Shipment;

/**
 * Composite strategy that applies UI-based search filters sequentially. Implements the three main
 * UI filters: Text Search, Type Filter, Status Filter. All filters are applied simultaneously (AND
 * logic) as per UI specification.
 */
public class CompositeSearchStrategy implements SearchStrategy {
    private final List<SearchStrategy> strategies;

    public CompositeSearchStrategy() {
        this.strategies =
                Arrays.asList(
                        new TextSearchStrategy(), // Search bar functionality
                        new TypeFilterStrategy(), // Shipment Type dropdown
                        new StatusFilterStrategy() // Shipment Status dropdown
                        );
    }

    public CompositeSearchStrategy(List<SearchStrategy> strategies) {
        this.strategies = new ArrayList<>(strategies);
    }

    @Override
    public <T extends Shipment> Collection<T> apply(
            Collection<T> shipments, SearchCriteria criteria) {
        Collection<T> result = new ArrayList<>(shipments);

        // Apply each applicable strategy sequentially (AND logic)
        for (SearchStrategy strategy : strategies) {
            if (strategy.isApplicable(criteria)) {
                result = strategy.apply(result, criteria);
            }
        }

        return result;
    }

    @Override
    public boolean isApplicable(SearchCriteria criteria) {
        // Composite strategy is always applicable, individual strategies check their own
        // applicability
        return true;
    }

    /** Add custom strategy (for extensibility) */
    public void addStrategy(SearchStrategy strategy) {
        this.strategies.add(strategy);
    }

    /** Remove strategy (for extensibility) */
    public void removeStrategy(SearchStrategy strategy) {
        this.strategies.remove(strategy);
    }

    /** Get current strategies */
    public List<SearchStrategy> getStrategies() {
        return new ArrayList<>(strategies);
    }
}
