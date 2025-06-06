package org.labpro.ctf.model.search;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.labpro.ctf.model.shipment.ShipmentStatus;

/**
 * Represents search criteria for shipment search operations. Follows Builder pattern for flexible
 * criteria construction. Supports UI-based filtering: text search, type filter, and status filter.
 */
public class SearchCriteria {
    private String textQuery; // Search by anything in search bar
    private String shipmentTypeFilter; // "All", "Domestic", "International"
    private ShipmentStatus statusFilter; // Single status from dropdown

    // Legacy support for complex criteria
    private List<String> shipmentTypes;
    private List<ShipmentStatus> statuses;
    private Date startDate;
    private Date endDate;
    private SearchField dateField;

    private SearchCriteria(Builder builder) {
        this.textQuery = builder.textQuery;
        this.shipmentTypeFilter = builder.shipmentTypeFilter;
        this.statusFilter = builder.statusFilter;
        this.shipmentTypes = new ArrayList<>(builder.shipmentTypes);
        this.statuses = new ArrayList<>(builder.statuses);
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
        this.dateField = builder.dateField;
    }

    // Primary getters for UI-based search
    public String getTextQuery() {
        return textQuery;
    }

    public String getShipmentTypeFilter() {
        return shipmentTypeFilter;
    }

    public ShipmentStatus getStatusFilter() {
        return statusFilter;
    }

    // Legacy getters for backward compatibility
    public List<String> getShipmentTypes() {
        return new ArrayList<>(shipmentTypes);
    }

    public List<ShipmentStatus> getStatuses() {
        return new ArrayList<>(statuses);
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public SearchField getDateField() {
        return dateField;
    }

    // Helper methods
    public boolean hasTextQuery() {
        return textQuery != null && !textQuery.trim().isEmpty();
    }

    public boolean hasTypeFilter() {
        return shipmentTypeFilter != null && !shipmentTypeFilter.equals("All");
    }

    public boolean hasStatusFilter() {
        return statusFilter != null;
    }

    // Builder pattern implementation
    public static class Builder {
        private String textQuery;
        private String shipmentTypeFilter = "All"; // Default to "All"
        private ShipmentStatus statusFilter;

        // Legacy fields
        private List<String> shipmentTypes = new ArrayList<>();
        private List<ShipmentStatus> statuses = new ArrayList<>();
        private Date startDate;
        private Date endDate;
        private SearchField dateField = SearchField.CREATED_DATE;

        public Builder withTextQuery(String textQuery) {
            this.textQuery = textQuery;
            return this;
        }

        public Builder withShipmentTypeFilter(String typeFilter) {
            this.shipmentTypeFilter = typeFilter;
            return this;
        }

        public Builder withStatusFilter(ShipmentStatus statusFilter) {
            this.statusFilter = statusFilter;
            return this;
        }

        // Legacy methods for backward compatibility
        public Builder withShipmentType(String type) {
            this.shipmentTypes.add(type);
            return this;
        }

        public Builder withShipmentTypes(List<String> types) {
            this.shipmentTypes.addAll(types);
            return this;
        }

        public Builder withStatus(ShipmentStatus status) {
            this.statuses.add(status);
            return this;
        }

        public Builder withStatuses(List<ShipmentStatus> statuses) {
            this.statuses.addAll(statuses);
            return this;
        }

        public Builder withDateRange(Date start, Date end, SearchField field) {
            this.startDate = start;
            this.endDate = end;
            this.dateField = field;
            return this;
        }

        public SearchCriteria build() {
            return new SearchCriteria(this);
        }
    }
}
