package org.labpro.ctf.model.search;

/**
 * Represents search criteria for parcel search operations. Follows Builder pattern for flexible
 * criteria construction. Supports UI-based filtering: text search and status filter.
 */
public class ParcelSearchCriteria {
    private String textQuery; // Search by anything in search bar
    private String statusFilter; // "All", "Registered", "Unregistered"

    private ParcelSearchCriteria(Builder builder) {
        this.textQuery = builder.textQuery;
        this.statusFilter = builder.statusFilter;
    }

    // Primary getters for UI-based search
    public String getTextQuery() {
        return textQuery;
    }

    public String getStatusFilter() {
        return statusFilter;
    }

    // Helper methods
    public boolean hasTextQuery() {
        return textQuery != null && !textQuery.trim().isEmpty();
    }

    public boolean hasStatusFilter() {
        return statusFilter != null && !statusFilter.equals("All");
    }

    // Builder pattern implementation
    public static class Builder {
        private String textQuery;
        private String statusFilter = "All"; // Default to "All"

        public Builder withTextQuery(String textQuery) {
            this.textQuery = textQuery;
            return this;
        }

        public Builder withStatusFilter(String statusFilter) {
            this.statusFilter = statusFilter;
            return this;
        }

        public ParcelSearchCriteria build() {
            return new ParcelSearchCriteria(this);
        }
    }
}
