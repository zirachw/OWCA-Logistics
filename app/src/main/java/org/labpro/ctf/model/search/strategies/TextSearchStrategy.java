package org.labpro.ctf.model.search.strategies;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;
import org.labpro.ctf.model.search.SearchCriteria;
import org.labpro.ctf.model.search.SearchStrategy;
import org.labpro.ctf.model.shipment.DomesticShipment;
import org.labpro.ctf.model.shipment.Shipment;

/**
 * Strategy for text-based search across ALL shipment fields. Implements "Search by anything"
 * functionality as per UI specification. Searches in: tracking number, destination, type, status,
 * date created, date edited, sender, recipient.
 */
public class TextSearchStrategy implements SearchStrategy {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy");

    @Override
    public <T extends Shipment> Collection<T> apply(
            Collection<T> shipments, SearchCriteria criteria) {
        if (!isApplicable(criteria)) {
            return new ArrayList<>(shipments);
        }

        String query = criteria.getTextQuery().toLowerCase().trim();

        return shipments.stream()
                .filter(shipment -> matchesTextQuery(shipment, query))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isApplicable(SearchCriteria criteria) {
        return criteria.hasTextQuery();
    }

    private boolean matchesTextQuery(Shipment shipment, String query) {
        // Search in tracking number
        if (searchInField(shipment.getTrackingNumber(), query)) {
            return true;
        }

        // Search in destination address (using getDestinationAddress().getFullAddress())
        if (shipment.getDestinationAddress() != null
                && searchInField(shipment.getDestinationAddress().getFullAddress(), query)) {
            return true;
        }

        // Search in shipment type
        String type = (shipment instanceof DomesticShipment) ? "domestic" : "international";
        if (type.contains(query)) {
            return true;
        }

        // Search in status
        if (shipment.getStatus() != null
                && shipment.getStatus()
                        .toString()
                        .toLowerCase()
                        .replace("_", " ")
                        .contains(query)) {
            return true;
        }

        // Search in date created
        if (shipment.getCreatedDate() != null) {
            String dateStr = DATE_FORMAT.format(shipment.getCreatedDate()).toLowerCase();
            if (dateStr.contains(query)) {
                return true;
            }
        }

        // Search in date updated/edited
        if (shipment.getUpdatedDate() != null) {
            String dateStr = DATE_FORMAT.format(shipment.getUpdatedDate()).toLowerCase();
            if (dateStr.contains(query)) {
                return true;
            }
        }

        // Search in sender name
        if (searchInField(shipment.getSenderName(), query)) {
            return true;
        }

        // Search in recipient name
        if (searchInField(shipment.getRecipientName(), query)) {
            return true;
        }

        // Search in sender phone
        if (searchInField(shipment.getSenderPhoneNumber(), query)) {
            return true;
        }

        // Search in recipient phone
        if (searchInField(shipment.getRecipientPhoneNumber(), query)) {
            return true;
        }

        // Search in ID
        if (searchInField(shipment.getId(), query)) {
            return true;
        }

        // Search in source address as well
        if (shipment.getSourceAddress() != null
                && searchInField(shipment.getSourceAddress().getFullAddress(), query)) {
            return true;
        }

        return false;
    }

    /** Helper method to search in a string field safely */
    private boolean searchInField(String field, String query) {
        return field != null && field.toLowerCase().contains(query);
    }
}
