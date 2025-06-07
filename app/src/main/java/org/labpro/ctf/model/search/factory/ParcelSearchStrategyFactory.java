package org.labpro.ctf.model.search.factory;

import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.model.search.ParcelSearchStrategy;
import org.labpro.ctf.model.search.strategies.*;

/**
 * Factory for creating parcel search strategies. Follows Factory pattern and Open/Closed Principle.
 */
public class ParcelSearchStrategyFactory {
    private static final Map<String, ParcelSearchStrategy> strategies = new HashMap<>();

    static {
        strategies.put("text", new ParcelTextSearchStrategy());
        strategies.put("status", new ParcelStatusFilterStrategy());
        strategies.put("composite", new ParcelCompositeSearchStrategy());
    }

    /**
     * Get strategy by type name
     *
     * @param type Strategy type name
     * @return ParcelSearchStrategy instance
     * @throws IllegalArgumentException if strategy type is unknown
     */
    public static ParcelSearchStrategy getStrategy(String type) {
        ParcelSearchStrategy strategy = strategies.get(type.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown parcel search strategy type: " + type);
        }
        return strategy;
    }

    /**
     * Register new strategy type
     *
     * @param type Strategy type name
     * @param strategy Strategy implementation
     */
    public static void registerStrategy(String type, ParcelSearchStrategy strategy) {
        strategies.put(type.toLowerCase(), strategy);
    }

    /**
     * Create default composite strategy for UI usage Includes UI-relevant strategies: Text, Status
     *
     * @return ParcelCompositeSearchStrategy instance optimized for UI
     */
    public static ParcelCompositeSearchStrategy createUICompositeStrategy() {
        return new ParcelCompositeSearchStrategy();
    }

    /**
     * Create strategy optimized for specific use cases
     *
     * @param useCase "ui", "text-only", "status-only", etc.
     * @return Appropriate ParcelSearchStrategy
     */
    public static ParcelSearchStrategy createStrategyForUseCase(String useCase) {
        switch (useCase.toLowerCase()) {
            case "ui":
                return createUICompositeStrategy();
            case "text-only":
                return getStrategy("text");
            case "status-only":
                return getStrategy("status");
            default:
                return createUICompositeStrategy();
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
