package org.labpro.ctf.model.shipment;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.util.Date;
import java.util.Map;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.parcel.Parcel;

@JsonTypeName("DOMESTIC")
public class DomesticShipment extends Shipment {

    // Default constructor for deserialization
    public DomesticShipment() {
        super();
    }

    public DomesticShipment(
            String id,
            String trackingNumber,
            Address sourceAddress,
            Address destinationAddress,
            Map<String, Parcel> parcels,
            ShipmentStatus status,
            Date createdDate,
            Date updatedDate,
            String senderName,
            String senderPhoneNumber,
            String recipientName,
            String recipientPhoneNumber)
            throws Exception {
        super(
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
    }

    @Override
    public String getShipmentType() {
        return "DOMESTIC";
    }
}
