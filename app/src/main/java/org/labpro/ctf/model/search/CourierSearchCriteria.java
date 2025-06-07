package org.labpro.ctf.model.search;

/**
 * Represents search criteria for courier search operations. Follows Builder pattern for flexible
 * criteria construction. Supports UI-based filtering: text search and gender filter.
 */
public class CourierSearchCriteria {
    private String textQuery; // Search by anything in search bar
    private String genderFilter; // "All", "Male", "Female", "Other"

    private CourierSearchCriteria(Builder builder) {
        this.textQuery = builder.textQuery;
        this.genderFilter = builder.genderFilter;
    }

    // Primary getters for UI-based search
    public String getTextQuery() {
        return textQuery;
    }

    public String getGenderFilter() {
        return genderFilter;
    }

    // Helper methods
    public boolean hasTextQuery() {
        return textQuery != null && !textQuery.trim().isEmpty();
    }

    public boolean hasGenderFilter() {
        return genderFilter != null && !genderFilter.equals("All");
    }

    // Builder pattern implementation
    public static class Builder {
        private String textQuery;
        private String genderFilter = "All"; // Default to "All"

        public Builder withTextQuery(String textQuery) {
            this.textQuery = textQuery;
            return this;
        }

        public Builder withGenderFilter(String genderFilter) {
            this.genderFilter = genderFilter;
            return this;
        }

        public CourierSearchCriteria build() {
            return new CourierSearchCriteria(this);
        }
    }
}
