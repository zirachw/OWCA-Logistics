package org.labpro.ctf.model.builder;

import java.util.Date;
import java.util.List;
import java.util.Map;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.CustomsInformation;
import org.labpro.ctf.model.shipment.DomesticShipment;
import org.labpro.ctf.model.shipment.InternationalShipment;
import org.labpro.ctf.model.shipment.Shipment;
import org.labpro.ctf.model.shipment.ShipmentStatus;
import org.labpro.ctf.services.ShipmentService;

public class ShipmentBuilder implements Builder<Shipment> {
    private ShipmentService shipmentService;
    private CustomsInformation customsInformation = null;

    public ShipmentBuilder(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    /**
     * Build a new Shipment with the given parameters.
     *
     * @param shipmentType the type of shipment (e.g., "DOMESTIC", "INTERNATIONAL")
     * @param sourceAddress the address from which the shipment originates
     * @param destinationAddress the address to which the shipment is going
     * @param parcels a map of parcel IDs to Parcel objects
     * @param createdDate the date when the shipment was created
     * @param updatedDate the date when the shipment was last updated
     * @param senderName the name of the sender
     * @param senderPhoneNumber the phone number of the sender
     * @param recipientName the name of the recipient
     * @param recipientPhoneNumber the phone number of the recipient
     * @return a new Shipment instance with a unique ID and tracking number and default status
     *     WAITING_CONFIRMATION
     */
    public Shipment build(
            String shipmentType,
            Address sourceAddress,
            Address destinationAddress,
            Date createdDate,
            Date updatedDate,
            String senderName,
            String senderPhoneNumber,
            String recipientName,
            String recipientPhoneNumber)
            throws Exception {
        if ("DOMESTIC".equals(shipmentType)) {
            return new DomesticShipment(
                    createId(),
                    createTrackingNumber(),
                    sourceAddress,
                    destinationAddress,
                    null,
                    ShipmentStatus.WAITING_CONFIRMATION,
                    createdDate,
                    updatedDate,
                    senderName,
                    senderPhoneNumber,
                    recipientName,
                    recipientPhoneNumber);
        } else if ("INTERNATIONAL".equals(shipmentType)) {
            return new InternationalShipment(
                    createId(),
                    createTrackingNumber(),
                    sourceAddress,
                    destinationAddress,
                    null,
                    ShipmentStatus.WAITING_CONFIRMATION,
                    createdDate,
                    updatedDate,
                    senderName,
                    senderPhoneNumber,
                    recipientName,
                    recipientPhoneNumber,
                    customsInformation);
        } else {
            throw new Exception("[Shipment Error] - Invalid shipment type: " + shipmentType);
        }
    }

    /**
     * Build a new Shipment with the given id, tracking number, status, and other parameters.
     *
     * @param id the unique ID for the shipment
     * @param trackingNumber the tracking number for the shipment
     * @param status the status of the shipment (e.g., "WAITING_CONFIRMATION")
     * @param shipmentType the type of shipment (e.g., "DOMESTIC", "INTERNATIONAL")
     * @param sourceAddress the address from which the shipment originates
     * @param destinationAddress the address to which the shipment is going
     * @param parcels a map of parcel IDs to Parcel objects
     * @param createdDate the date when the shipment was created
     * @param updatedDate the date when the shipment was last updated
     * @param senderName the name of the sender
     * @param senderPhoneNumber the phone number of the sender
     * @param recipientName the name of the recipient
     * @param recipientPhoneNumber the phone number of the recipient
     * @return a new Shipment instance with a unique ID and tracking number and default status
     *     WAITING_CONFIRMATION
     */
    public Shipment build(
            String id,
            String trackingNumber,
            ShipmentStatus status,
            String shipmentType,
            Address sourceAddress,
            Address destinationAddress,
            Map<String, Parcel> parcels,
            Date createdDate,
            Date updatedDate,
            String senderName,
            String senderPhoneNumber,
            String recipientName,
            String recipientPhoneNumber)
            throws Exception {
        if ("DOMESTIC".equals(shipmentType)) {
            return new DomesticShipment(
                    id,
                    trackingNumber,
                    sourceAddress,
                    destinationAddress,
                    parcels,
                    status,
                    createdDate,
                    updatedDate,
                    senderName,
                    senderPhoneNumber,
                    recipientName,
                    recipientPhoneNumber);
        } else if ("INTERNATIONAL".equals(shipmentType)) {
            return new InternationalShipment(
                    id,
                    trackingNumber,
                    sourceAddress,
                    destinationAddress,
                    parcels,
                    status,
                    createdDate,
                    updatedDate,
                    senderName,
                    senderPhoneNumber,
                    recipientName,
                    recipientPhoneNumber,
                    customsInformation);
        } else {
            throw new Exception("[Shipment Error] - Invalid shipment type: " + shipmentType);
        }
    }

    public void setCustomsInformation(CustomsInformation customsInformation) {
        this.customsInformation = customsInformation;
    }

    public String createId() throws Exception {
        List<Shipment> allShipments = shipmentService.getAllShipmentsAsList();
        int maxId = 0;

        for (Shipment shipment : allShipments) {
            try {
                int currentId = Integer.parseInt(shipment.getId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                throw new RuntimeException(
                        "[Shipment Error] - Invalid ID format for shipment: " + shipment.getId(),
                        e);
            }
        }

        return String.valueOf(maxId + 1);
    }

    public String createTrackingNumber() throws Exception {
        List<Shipment> allShipments = shipmentService.getAllShipmentsAsList();
        int maxId = 0;

        for (Shipment shipment : allShipments) {
            String trackingNumber = shipment.getTrackingNumber();
            if (trackingNumber != null && trackingNumber.startsWith("CTF")) {
                try {
                    String numberPart = trackingNumber.substring(3);
                    int currentId = Integer.parseInt(numberPart);
                    if (currentId > maxId) {
                        maxId = currentId;
                    }
                } catch (NumberFormatException e) {
                    throw new Exception(
                            "[Shipment Error] - Invalid tracking number format for shipment: "
                                    + trackingNumber);
                }
            }
        }

        return "CTF" + String.valueOf(maxId + 1);
    }
}
