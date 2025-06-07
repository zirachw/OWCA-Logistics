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

    public Shipment build(
            String shipmentType,
            Address sourceAddress,
            Address destinationAddress,
            Map<String, Parcel> parcels,
            ShipmentStatus status,
            Date createdDate,
            Date updatedDate,
            String senderName,
            String senderPhoneNumber,
            String recipientName,
            String recipientPhoneNumber) {
        if ("DOMESTIC".equals(shipmentType)) {
            return new DomesticShipment(
                    createId(),
                    createTrackingNumber(),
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
                    createId(),
                    createTrackingNumber(),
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
            throw new IllegalArgumentException("Invalid shipment type: " + shipmentType);
        }
    }

    public void setCustomsInformation(CustomsInformation customsInformation) {
        this.customsInformation = customsInformation;
    }

    public String createId() {
        List<Shipment> allShipments = shipmentService.getAllShipmentsAsList();
        int maxId = 0;

        for (Shipment shipment : allShipments) {
            try {
                int currentId = Integer.parseInt(shipment.getId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                continue;
            }
        }

        return String.valueOf(maxId + 1);
    }

    public String createTrackingNumber() {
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
                    continue;
                }
            }
        }

        return "CTF" + String.valueOf(maxId + 1);
    }
}
