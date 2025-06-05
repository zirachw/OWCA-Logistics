package org.labpro.ctf.model.shipment;

import java.util.Date;

import org.labpro.ctf.model.Address;

public class DomesticShipment extends Shipment {

    public DomesticShipment(
            String id,
            String trackingNumber,
            Address sourceAddress,
            Address destinationAddress,
            double length,
            double width,
            double height,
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
                sourceAddress,
                destinationAddress,
                length,
                width,
                height,
                status,
                createdDate,
                updatedDate,
                senderName,
                senderPhoneNumber,
                recipientName,
                recipientPhoneNumber);
    }
}
