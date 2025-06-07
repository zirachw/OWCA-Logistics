package org.labpro.ctf.model.search.factory;

import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.model.search.CourierSearchStrategy;
import org.labpro.ctf.model.search.strategies.*;

/**
 * Factory for creating courier search strategies. Follows Factory pattern and Open/Closed
 * Principle.
 */
public class CourierSearchStrategyFactory {
    private static final Map<String, CourierSearchStrategy> strategies = new HashMap<>();

    static {
        strategies.put("text", new CourierTextSearchStrategy());
        strategies.put("gender", new CourierGenderFilterStrategy());
        strategies.put("composite", new CourierCompositeSearchStrategy());
    }

    /**
     * Get strategy by type name
     *
     * @param type Strategy type name
     * @return CourierSearchStrategy instance
     * @throws IllegalArgumentException if strategy type is unknown
     */
    public static CourierSearchStrategy getStrategy(String type) {
        CourierSearchStrategy strategy = strategies.get(type.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown courier search strategy type: " + type);
        }
        return strategy;
    }

    /**
     * Register new strategy type
     *
     * @param type Strategy type name
     * @param strategy Strategy implementation
     */
    public static void registerStrategy(String type, CourierSearchStrategy strategy) {
        strategies.put(type.toLowerCase(), strategy);
    }

    /**
     * Create default composite strategy for UI usage Includes UI-relevant strategies: Text, Gender
     *
     * @return CourierCompositeSearchStrategy instance optimized for UI
     */
    public static CourierCompositeSearchStrategy createUICompositeStrategy() {
        return new CourierCompositeSearchStrategy();
    }

    /**
     * Create strategy optimized for specific use cases
     *
     * @param useCase "ui", "text-only", "gender-only", etc.
     * @return Appropriate CourierSearchStrategy
     */
    public static CourierSearchStrategy createStrategyForUseCase(String useCase) {
        switch (useCase.toLowerCase()) {
            case "ui":
                return createUICompositeStrategy();
            case "text-only":
                return getStrategy("text");
            case "gender-only":
                return getStrategy("gender");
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
