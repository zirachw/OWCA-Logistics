package org.labpro.ctf.model.shipment;

import java.util.Date;

public class InternationalShipment extends Shipment {
    private CustomsInformation customsInformation;

    public InternationalShipment(
            String id,
            String trackingNumber,
            String destination,
            ShipmentStatus status,
            Date createdDate,
            Date updatedDate,
            String senderName,
            String senderPhoneNumber,
            String recipientName,
            String recipientPhoneNumber,
            CustomsInformation customsInformation) {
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
        this.customsInformation = customsInformation;
    }

    public CustomsInformation getCustomsInformation() {
        return customsInformation;
    }

    public void setCustomsInformation(CustomsInformation customsInformation) {
        this.customsInformation = customsInformation;
    }
}
