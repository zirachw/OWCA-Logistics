// SearchStrategyFactory.java
package org.labpro.ctf.model.search.factory;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.labpro.ctf.model.search.SearchStrategy;
import org.labpro.ctf.model.search.strategies.*;

/**
 * Factory for creating search strategies. Follows Factory pattern and Open/Closed Principle.
 * Updated to support UI-based search strategies.
 */
public class SearchStrategyFactory {
    private static final Map<String, SearchStrategy> strategies = new HashMap<>();

    static {
        strategies.put("text", new TextSearchStrategy());
        strategies.put("type", new TypeFilterStrategy());
        strategies.put("status", new StatusFilterStrategy());
        strategies.put("date", new DateRangeFilterStrategy());
        strategies.put("composite", new CompositeSearchStrategy());
        strategies.put("ui-composite", createUICompositeStrategy());
    }

    /**
     * Get strategy by type name
     *
     * @param type Strategy type name
     * @return SearchStrategy instance
     * @throws IllegalArgumentException if strategy type is unknown
     */
    public static SearchStrategy getStrategy(String type) {
        SearchStrategy strategy = strategies.get(type.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown strategy type: " + type);
        }
        return strategy;
    }

    /**
     * Register new strategy type
     *
     * @param type Strategy type name
     * @param strategy Strategy implementation
     */
    public static void registerStrategy(String type, SearchStrategy strategy) {
        strategies.put(type.toLowerCase(), strategy);
    }

    /**
     * Create default composite strategy for UI usage Includes only UI-relevant strategies: Text,
     * Type, Status
     *
     * @return CompositeSearchStrategy instance optimized for UI
     */
    public static CompositeSearchStrategy createUICompositeStrategy() {
        List<SearchStrategy> uiStrategies =
                Arrays.asList(
                        new TextSearchStrategy(),
                        new TypeFilterStrategy(),
                        new StatusFilterStrategy());
        return new CompositeSearchStrategy(uiStrategies);
    }

    /**
     * Create composite strategy with default strategies (legacy support)
     *
     * @return CompositeSearchStrategy instance
     */
    public static CompositeSearchStrategy createCompositeStrategy() {
        return new CompositeSearchStrategy();
    }

    /**
     * Create composite strategy with custom strategies
     *
     * @param strategyTypes Array of strategy type names
     * @return CompositeSearchStrategy instance
     */
    public static CompositeSearchStrategy createCompositeStrategy(String... strategyTypes) {
        List<SearchStrategy> customStrategies = new java.util.ArrayList<>();

        // Add requested strategies
        for (String type : strategyTypes) {
            customStrategies.add(getStrategy(type));
        }

        return new CompositeSearchStrategy(customStrategies);
    }

    /**
     * Create strategy optimized for specific use cases
     *
     * @param useCase "ui", "api", "batch", etc.
     * @return Appropriate SearchStrategy
     */
    public static SearchStrategy createStrategyForUseCase(String useCase) {
        switch (useCase.toLowerCase()) {
            case "ui":
                return createUICompositeStrategy();
            case "api":
                return createCompositeStrategy();
            case "text-only":
                return getStrategy("text");
            case "filter-only":
                return createCompositeStrategy("type", "status");
            default:
                return createCompositeStrategy();
        }
    }

    /**
     * Get all available strategy types
     *
     * @return Set of strategy type names
     */
    public static java.util.Set<String> getAvailableStrategyTypes() {
        return strategies.keySet();
    }

    /**
     * Check if strategy type exists
     *
     * @param type Strategy type name
     * @return true if strategy exists
     */
    public static boolean hasStrategy(String type) {
        return strategies.containsKey(type.toLowerCase());
    }
}
