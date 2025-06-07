package org.labpro.ctf.model.search;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.impl.ShipmentSearcherImpl;
import org.labpro.ctf.model.search.factory.SearchStrategyFactory;
import org.labpro.ctf.model.search.strategies.*;
import org.labpro.ctf.model.shipment.*;

class SearchFeatureTest {

    private List<Shipment> testShipments;
    private DomesticShipment domesticShipment1;
    private DomesticShipment domesticShipment2;
    private InternationalShipment internationalShipment1;
    private InternationalShipment internationalShipment2;

    @BeforeEach
    void setUp() {
        // Setup test data
        Address jakartaAddress =
                new Address("Jl. Sudirman No. 1", "Jakarta", "DKI Jakarta", "12190", "Indonesia");
        Address bandungAddress =
                new Address("Jl. Sekeloa No. 1", "Bandung", "Jawa Barat", "40132", "Indonesia");
        Address surabayaAddress =
                new Address("Jl. Pemuda No. 5", "Surabaya", "Jawa Timur", "60271", "Indonesia");
        Address singaporeAddress =
                new Address("Marina Bay Street 1", "Singapore", "", "018971", "Singapore");

        Date yesterday = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000);
        Date today = new Date();

        domesticShipment1 =
                new DomesticShipment(
                        "DOM001",
                        "SPX001",
                        jakartaAddress,
                        bandungAddress,
                        30.0,
                        20.0,
                        10.0,
                        2.5,
                        ShipmentStatus.SHIPPED,
                        yesterday,
                        today,
                        "John Doe",
                        "081234567890",
                        "Jane Smith",
                        "087654321098");

        domesticShipment2 =
                new DomesticShipment(
                        "DOM002",
                        "SPX002",
                        bandungAddress,
                        surabayaAddress,
                        25.0,
                        15.0,
                        8.0,
                        1.8,
                        ShipmentStatus.WAITING_CONFIRMATION,
                        yesterday,
                        today,
                        "Bob Wilson",
                        "082345678901",
                        "Alice Brown",
                        "088765432109");

        CustomsInformation customs1 = new CustomsInformation("TAX001", "/docs/tax1.pdf");
        internationalShipment1 =
                new InternationalShipment(
                        "INT001",
                        "SPX003",
                        jakartaAddress,
                        singaporeAddress,
                        40.0,
                        30.0,
                        20.0,
                        5.0,
                        ShipmentStatus.PROCESSING,
                        yesterday,
                        today,
                        "Mike Johnson",
                        "083456789012",
                        "Sarah Lee",
                        "089876543210",
                        customs1);

        CustomsInformation customs2 = new CustomsInformation("TAX002", "/docs/tax2.pdf");
        internationalShipment2 =
                new InternationalShipment(
                        "INT002",
                        "SPX004",
                        bandungAddress,
                        singaporeAddress,
                        35.0,
                        25.0,
                        15.0,
                        3.2,
                        ShipmentStatus.ARRIVED_AT_DESTINATION,
                        yesterday,
                        today,
                        "David Chen",
                        "084567890123",
                        "Lisa Wang",
                        "080987654321",
                        customs2);

        testShipments =
                Arrays.asList(
                        domesticShipment1, domesticShipment2,
                        internationalShipment1, internationalShipment2);
    }

    @Nested
    @DisplayName("SearchCriteria Tests")
    class SearchCriteriaTest {

        @Test
        @DisplayName("Should build criteria with text query only")
        void testBuildWithTextQueryOnly() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("Jakarta").build();

            assertEquals("Jakarta", criteria.getTextQuery());
            assertEquals("All", criteria.getShipmentTypeFilter());
            assertNull(criteria.getStatusFilter());
            assertTrue(criteria.hasTextQuery());
            assertFalse(criteria.hasTypeFilter());
            assertFalse(criteria.hasStatusFilter());
        }

        @Test
        @DisplayName("Should build criteria with type filter only")
        void testBuildWithTypeFilterOnly() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withShipmentTypeFilter("Domestic").build();

            assertNull(criteria.getTextQuery());
            assertEquals("Domestic", criteria.getShipmentTypeFilter());
            assertNull(criteria.getStatusFilter());
            assertFalse(criteria.hasTextQuery());
            assertTrue(criteria.hasTypeFilter());
            assertFalse(criteria.hasStatusFilter());
        }

        @Test
        @DisplayName("Should build criteria with status filter only")
        void testBuildWithStatusFilterOnly() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withStatusFilter(ShipmentStatus.SHIPPED).build();

            assertNull(criteria.getTextQuery());
            assertEquals("All", criteria.getShipmentTypeFilter());
            assertEquals(ShipmentStatus.SHIPPED, criteria.getStatusFilter());
            assertFalse(criteria.hasTextQuery());
            assertFalse(criteria.hasTypeFilter());
            assertTrue(criteria.hasStatusFilter());
        }

        @Test
        @DisplayName("Should build criteria with all filters")
        void testBuildWithAllFilters() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder()
                            .withTextQuery("Jakarta")
                            .withShipmentTypeFilter("International")
                            .withStatusFilter(ShipmentStatus.PROCESSING)
                            .build();

            assertEquals("Jakarta", criteria.getTextQuery());
            assertEquals("International", criteria.getShipmentTypeFilter());
            assertEquals(ShipmentStatus.PROCESSING, criteria.getStatusFilter());
            assertTrue(criteria.hasTextQuery());
            assertTrue(criteria.hasTypeFilter());
            assertTrue(criteria.hasStatusFilter());
        }

        @Test
        @DisplayName("Should handle empty text query")
        void testEmptyTextQuery() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("").build();

            assertFalse(criteria.hasTextQuery());
        }

        @Test
        @DisplayName("Should handle whitespace-only text query")
        void testWhitespaceTextQuery() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("   ").build();

            assertFalse(criteria.hasTextQuery());
        }
    }

    @Nested
    @DisplayName("TextSearchStrategy Tests")
    class TextSearchStrategyTest {

        private TextSearchStrategy strategy;

        @BeforeEach
        void setUp() {
            strategy = new TextSearchStrategy();
        }

        @Test
        @DisplayName("Should be applicable when text query exists")
        void testIsApplicableWithTextQuery() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("Jakarta").build();

            assertTrue(strategy.isApplicable(criteria));
        }

        @Test
        @DisplayName("Should not be applicable without text query")
        void testIsNotApplicableWithoutTextQuery() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withShipmentTypeFilter("Domestic").build();

            assertFalse(strategy.isApplicable(criteria));
        }

        @Test
        @DisplayName("Should find shipments by tracking number")
        void testSearchByTrackingNumber() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("SPX001").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(1, results.size());
            assertTrue(results.contains(domesticShipment1));
        }

        @Test
        @DisplayName("Should find shipments by destination city")
        void testSearchByDestinationCity() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("Bandung").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            // Bandung appears in:
            // 1. domesticShipment1 - destination city (Bandung)
            // 2. domesticShipment2 - source city (Bandung)
            // 3. internationalShipment2 - source city (Bandung)
            assertEquals(3, results.size());
            assertTrue(results.contains(domesticShipment1));
            assertTrue(results.contains(domesticShipment2));
            assertTrue(results.contains(internationalShipment2));
        }

        @Test
        @DisplayName("Should find shipments by sender name")
        void testSearchBySenderName() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withTextQuery("John Doe").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(1, results.size());
            assertTrue(results.contains(domesticShipment1));
        }

        @Test
        @DisplayName("Should find shipments by recipient phone")
        void testSearchByRecipientPhone() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withTextQuery("087654321098").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(1, results.size());
            assertTrue(results.contains(domesticShipment1));
        }

        @Test
        @DisplayName("Should find shipments by type")
        void testSearchByType() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withTextQuery("domestic").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(2, results.size());
            assertTrue(results.contains(domesticShipment1));
            assertTrue(results.contains(domesticShipment2));
        }

        @Test
        @DisplayName("Should find shipments by status")
        void testSearchByStatus() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("shipped").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(1, results.size());
            assertTrue(results.contains(domesticShipment1));
        }

        @Test
        @DisplayName("Should be case insensitive")
        void testCaseInsensitiveSearch() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("JAKARTA").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertTrue(results.size() > 0);
        }

        @Test
        @DisplayName("Should return empty when no matches")
        void testNoMatches() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withTextQuery("NonExistentText").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertTrue(results.isEmpty());
        }

        @Test
        @DisplayName("Should return all when not applicable")
        void testNotApplicable() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withShipmentTypeFilter("Domestic").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(testShipments.size(), results.size());
        }
    }

    @Nested
    @DisplayName("TypeFilterStrategy Tests")
    class TypeFilterStrategyTest {

        private TypeFilterStrategy strategy;

        @BeforeEach
        void setUp() {
            strategy = new TypeFilterStrategy();
        }

        @Test
        @DisplayName("Should be applicable with type filter")
        void testIsApplicableWithTypeFilter() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withShipmentTypeFilter("Domestic").build();

            assertTrue(strategy.isApplicable(criteria));
        }

        @Test
        @DisplayName("Should not be applicable with 'All' filter")
        void testIsNotApplicableWithAllFilter() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withShipmentTypeFilter("All").build();

            assertFalse(strategy.isApplicable(criteria));
        }

        @Test
        @DisplayName("Should filter domestic shipments")
        void testFilterDomesticShipments() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withShipmentTypeFilter("Domestic").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(2, results.size());
            assertTrue(results.contains(domesticShipment1));
            assertTrue(results.contains(domesticShipment2));
        }

        @Test
        @DisplayName("Should filter international shipments")
        void testFilterInternationalShipments() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withShipmentTypeFilter("International").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(2, results.size());
            assertTrue(results.contains(internationalShipment1));
            assertTrue(results.contains(internationalShipment2));
        }

        @Test
        @DisplayName("Should be case insensitive")
        void testCaseInsensitive() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withShipmentTypeFilter("DOMESTIC").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(2, results.size());
        }

        @Test
        @DisplayName("Should return all when not applicable")
        void testNotApplicable() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("test").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(testShipments.size(), results.size());
        }
    }

    @Nested
    @DisplayName("StatusFilterStrategy Tests")
    class StatusFilterStrategyTest {

        private StatusFilterStrategy strategy;

        @BeforeEach
        void setUp() {
            strategy = new StatusFilterStrategy();
        }

        @Test
        @DisplayName("Should be applicable with status filter")
        void testIsApplicableWithStatusFilter() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withStatusFilter(ShipmentStatus.SHIPPED).build();

            assertTrue(strategy.isApplicable(criteria));
        }

        @Test
        @DisplayName("Should not be applicable without status filter")
        void testIsNotApplicableWithoutStatusFilter() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("test").build();

            assertFalse(strategy.isApplicable(criteria));
        }

        @Test
        @DisplayName("Should filter by SHIPPED status")
        void testFilterByShippedStatus() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withStatusFilter(ShipmentStatus.SHIPPED).build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(1, results.size());
            assertTrue(results.contains(domesticShipment1));
        }

        @Test
        @DisplayName("Should filter by PROCESSING status")
        void testFilterByProcessingStatus() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder()
                            .withStatusFilter(ShipmentStatus.PROCESSING)
                            .build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(1, results.size());
            assertTrue(results.contains(internationalShipment1));
        }

        @Test
        @DisplayName("Should return empty for non-existent status")
        void testFilterByNonExistentStatus() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withStatusFilter(ShipmentStatus.FAILED).build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertTrue(results.isEmpty());
        }
    }

    @Nested
    @DisplayName("CompositeSearchStrategy Tests")
    class CompositeSearchStrategyTest {

        private CompositeSearchStrategy strategy;

        @BeforeEach
        void setUp() {
            strategy = new CompositeSearchStrategy();
        }

        @Test
        @DisplayName("Should always be applicable")
        void testIsAlwaysApplicable() {
            SearchCriteria criteria = new SearchCriteria.Builder().build();

            assertTrue(strategy.isApplicable(criteria));
        }

        @Test
        @DisplayName("Should apply text search only")
        void testTextSearchOnly() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("Jakarta").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            // Should find both shipments with Jakarta in source address
            assertEquals(2, results.size());
        }

        @Test
        @DisplayName("Should apply type filter only")
        void testTypeFilterOnly() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder().withShipmentTypeFilter("Domestic").build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(2, results.size());
            assertTrue(results.contains(domesticShipment1));
            assertTrue(results.contains(domesticShipment2));
        }

        @Test
        @DisplayName("Should apply composite filters with AND logic")
        void testCompositeFiltersWithAndLogic() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder()
                            .withTextQuery("Jakarta")
                            .withShipmentTypeFilter("International")
                            .withStatusFilter(ShipmentStatus.PROCESSING)
                            .build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(1, results.size());
            assertTrue(results.contains(internationalShipment1));
        }

        @Test
        @DisplayName("Should return empty when no matches with composite filter")
        void testCompositeFiltersNoMatches() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder()
                            .withTextQuery("Jakarta")
                            .withShipmentTypeFilter("Domestic")
                            .withStatusFilter(ShipmentStatus.FAILED)
                            .build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertTrue(results.isEmpty());
        }

        @Test
        @DisplayName("Should handle progressive filtering")
        void testProgressiveFiltering() {
            SearchCriteria criteria =
                    new SearchCriteria.Builder()
                            .withShipmentTypeFilter("Domestic")
                            .withStatusFilter(ShipmentStatus.SHIPPED)
                            .build();

            Collection<Shipment> results = strategy.apply(testShipments, criteria);

            assertEquals(1, results.size());
            assertTrue(results.contains(domesticShipment1));
        }
    }

    @Nested
    @DisplayName("ShipmentSearcherImpl Tests")
    class ShipmentSearcherImplTest {

        private ShipmentSearcherImpl<Shipment> searcher;

        @BeforeEach
        void setUp() {
            searcher = new ShipmentSearcherImpl<>(testShipments);
        }

        @Test
        @DisplayName("Should search with criteria")
        void testSearchWithCriteria() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("Jakarta").build();

            Collection<? extends Shipment> results = searcher.search(criteria);

            assertTrue(results.size() > 0);
        }

        @Test
        @DisplayName("Should return all when criteria is null")
        void testSearchWithNullCriteria() {
            Collection<? extends Shipment> results = searcher.search(null);

            assertEquals(testShipments.size(), results.size());
        }

        @Test
        @DisplayName("Should search without criteria")
        void testSearchWithoutCriteria() {
            Collection<? extends Shipment> results = searcher.search();

            assertEquals(testShipments.size(), results.size());
        }

        @Test
        @DisplayName("Should update shipments collection")
        void testUpdateShipments() {
            List<Shipment> newShipments = Arrays.asList(domesticShipment1);
            searcher.updateShipments(newShipments);

            assertEquals(1, searcher.getTotalShipments());
        }

        @Test
        @DisplayName("Should add shipment")
        void testAddShipment() {
            int initialSize = searcher.getTotalShipments();
            DomesticShipment newShipment =
                    new DomesticShipment(
                            "DOM003",
                            "SPX005",
                            new Address("Test St", "", "", "", ""),
                            new Address("Test St 2", "", "", "", ""),
                            10.0,
                            10.0,
                            10.0,
                            1.0,
                            ShipmentStatus.SHIPPED,
                            new Date(),
                            new Date(),
                            "Test Sender",
                            "123456789",
                            "Test Recipient",
                            "987654321");

            searcher.addShipment(newShipment);

            assertEquals(initialSize + 1, searcher.getTotalShipments());
        }

        @Test
        @DisplayName("Should remove shipment")
        void testRemoveShipment() {
            int initialSize = searcher.getTotalShipments();

            boolean removed = searcher.removeShipment(domesticShipment1);

            assertTrue(removed);
            assertEquals(initialSize - 1, searcher.getTotalShipments());
        }

        @Test
        @DisplayName("Should check if empty")
        void testIsEmpty() {
            assertFalse(searcher.isEmpty());

            searcher.updateShipments(Collections.emptyList());

            assertTrue(searcher.isEmpty());
        }

        @Test
        @DisplayName("Should search with different strategy")
        void testSearchWithDifferentStrategy() {
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("Jakarta").build();

            SearchStrategy textOnlyStrategy = new TextSearchStrategy();
            Collection<? extends Shipment> results =
                    searcher.searchWith(criteria, textOnlyStrategy);

            assertTrue(results.size() > 0);
        }
    }

    @Nested
    @DisplayName("SearchStrategyFactory Tests")
    class SearchStrategyFactoryTest {

        @Test
        @DisplayName("Should create UI composite strategy")
        void testCreateUICompositeStrategy() {
            SearchStrategy strategy = SearchStrategyFactory.createUICompositeStrategy();

            assertNotNull(strategy);
            assertTrue(strategy instanceof CompositeSearchStrategy);
        }

        @Test
        @DisplayName("Should create default composite strategy")
        void testCreateCompositeStrategy() {
            SearchStrategy strategy = SearchStrategyFactory.createCompositeStrategy();

            assertNotNull(strategy);
            assertTrue(strategy instanceof CompositeSearchStrategy);
        }

        @Test
        @DisplayName("Should get strategy by type")
        void testGetStrategyByType() {
            SearchStrategy textStrategy = SearchStrategyFactory.getStrategy("text");
            SearchStrategy typeStrategy = SearchStrategyFactory.getStrategy("type");
            SearchStrategy statusStrategy = SearchStrategyFactory.getStrategy("status");

            assertNotNull(textStrategy);
            assertNotNull(typeStrategy);
            assertNotNull(statusStrategy);
            assertTrue(textStrategy instanceof TextSearchStrategy);
            assertTrue(typeStrategy instanceof TypeFilterStrategy);
            assertTrue(statusStrategy instanceof StatusFilterStrategy);
        }

        @Test
        @DisplayName("Should throw exception for unknown strategy type")
        void testGetUnknownStrategyType() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> {
                        SearchStrategyFactory.getStrategy("unknown");
                    });
        }

        @Test
        @DisplayName("Should create strategy for use case")
        void testCreateStrategyForUseCase() {
            SearchStrategy uiStrategy = SearchStrategyFactory.createStrategyForUseCase("ui");
            SearchStrategy apiStrategy = SearchStrategyFactory.createStrategyForUseCase("api");
            SearchStrategy textOnlyStrategy =
                    SearchStrategyFactory.createStrategyForUseCase("text-only");

            assertNotNull(uiStrategy);
            assertNotNull(apiStrategy);
            assertNotNull(textOnlyStrategy);
        }

        @Test
        @DisplayName("Should check if strategy exists")
        void testHasStrategy() {
            assertTrue(SearchStrategyFactory.hasStrategy("text"));
            assertTrue(SearchStrategyFactory.hasStrategy("type"));
            assertFalse(SearchStrategyFactory.hasStrategy("unknown"));
        }

        @Test
        @DisplayName("Should get available strategy types")
        void testGetAvailableStrategyTypes() {
            Set<String> types = SearchStrategyFactory.getAvailableStrategyTypes();

            assertNotNull(types);
            assertTrue(types.contains("text"));
            assertTrue(types.contains("type"));
            assertTrue(types.contains("status"));
        }

        @Test
        @DisplayName("Should register new strategy")
        void testRegisterStrategy() {
            SearchStrategy customStrategy = new TextSearchStrategy();
            SearchStrategyFactory.registerStrategy("custom", customStrategy);

            assertTrue(SearchStrategyFactory.hasStrategy("custom"));
            assertEquals(customStrategy, SearchStrategyFactory.getStrategy("custom"));
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesTest {

        @Test
        @DisplayName("Should handle null shipments collection")
        void testNullShipmentsCollection() {
            // Now that the code is fixed, we can test null collection properly
            ShipmentSearcherImpl<Shipment> searcher = new ShipmentSearcherImpl<>(null);

            assertTrue(searcher.isEmpty());
            assertEquals(0, searcher.getTotalShipments());

            // Test search with null collection should return empty results
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("test").build();

            Collection<? extends Shipment> results = searcher.search(criteria);
            assertTrue(results.isEmpty());
        }

        @Test
        @DisplayName("Should handle empty shipments collection")
        void testEmptyShipmentsCollection() {
            ShipmentSearcherImpl<Shipment> searcher =
                    new ShipmentSearcherImpl<>(Collections.emptyList());

            assertTrue(searcher.isEmpty());
            assertEquals(0, searcher.getTotalShipments());
        }

        @Test
        @DisplayName("Should handle null text query gracefully")
        void testNullTextQuery() {
            TextSearchStrategy strategy = new TextSearchStrategy();
            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery(null).build();

            assertFalse(strategy.isApplicable(criteria));
            Collection<Shipment> results = strategy.apply(testShipments, criteria);
            assertEquals(testShipments.size(), results.size());
        }

        @Test
        @DisplayName("Should handle shipments with null fields")
        void testShipmentsWithNullFields() {
            Shipment shipmentWithNulls =
                    new DomesticShipment(
                            null, null, null, null, 10.0, 10.0, 10.0, 1.0, null, null, null, null,
                            null, null, null);

            List<Shipment> shipmentsWithNulls = Arrays.asList(shipmentWithNulls);
            ShipmentSearcherImpl<Shipment> searcher =
                    new ShipmentSearcherImpl<>(shipmentsWithNulls);

            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("test").build();

            Collection<? extends Shipment> results = searcher.search(criteria);
            assertTrue(results.isEmpty());
        }

        @Test
        @DisplayName("Should handle concurrent modifications")
        void testConcurrentModifications() {
            ShipmentSearcherImpl<Shipment> searcher =
                    new ShipmentSearcherImpl<>(new ArrayList<>(testShipments));

            // Simulate concurrent modification
            searcher.addShipment(domesticShipment1);
            searcher.removeShipment(domesticShipment2);

            SearchCriteria criteria = new SearchCriteria.Builder().withTextQuery("Jakarta").build();

            assertDoesNotThrow(
                    () -> {
                        Collection<? extends Shipment> results = searcher.search(criteria);
                        assertNotNull(results);
                    });
        }

        @Test
        @DisplayName("Should handle updateShipments with null")
        void testUpdateShipmentsWithNull() {
            ShipmentSearcherImpl<Shipment> searcher = new ShipmentSearcherImpl<>(testShipments);

            // Should not crash when updating with null
            assertDoesNotThrow(
                    () -> {
                        searcher.updateShipments(null);
                    });

            assertTrue(searcher.isEmpty());
            assertEquals(0, searcher.getTotalShipments());
        }

        @Test
        @DisplayName("Should handle addShipment with null")
        void testAddShipmentWithNull() {
            ShipmentSearcherImpl<Shipment> searcher = new ShipmentSearcherImpl<>(testShipments);
            int initialSize = searcher.getTotalShipments();

            // Should not crash when adding null
            assertDoesNotThrow(
                    () -> {
                        searcher.addShipment(null);
                    });

            // Size should remain the same
            assertEquals(initialSize, searcher.getTotalShipments());
        }
    }
}
