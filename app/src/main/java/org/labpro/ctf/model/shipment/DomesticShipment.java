package org.labpro.ctf.model.shipment;

import java.util.Date;

public class DomesticShipment extends Shipment {

    public DomesticShipment(
            String id,
            String trackingNumber,
            String destination,
            ShipmentStatus status,
            Date createdDate,
            Date updatedDate,
            String senderName,
            String senderPhoneNumber,
            String recipientName,
            String recipientPhoneNumber) {
        super(
                id,
                trackingNumber,
                destination,
                status,
                createdDate,
                updatedDate,
                senderName,
                senderPhoneNumber,
                recipientName,
                recipientPhoneNumber);
    }
}
