package org.labpro.ctf.model.shipment;

import java.util.Date;
import org.labpro.ctf.model.Address;

public class InternationalShipment extends Shipment {
    private CustomsInformation customsInformation;

    public InternationalShipment(
            String id,
            String trackingNumber,
            Address sourceAddress,
            Address destinationAddress,
            double length,
            double width,
            double height,
            double weight,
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
                sourceAddress,
                destinationAddress,
                length,
                width,
                height,
                weight,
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
