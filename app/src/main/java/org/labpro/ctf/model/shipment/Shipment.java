package org.labpro.ctf.model.shipment;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo.As;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.labpro.ctf.datastore.ParcelMapSerializer;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.Identifiable;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.user.Courier;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = As.PROPERTY, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = DomesticShipment.class, name = "Domestic"),
    @JsonSubTypes.Type(value = InternationalShipment.class, name = "International")
})
public abstract class Shipment implements Identifiable {
    private String id;
    private String trackingNumber;
    private Address sourceAddress;
    private Address destinationAddress;
    private ShipmentStatus status;
    private Date createdDate;
    private Date updatedDate;
    private String senderName;
    private String senderPhoneNumber;
    private String recipientName;
    private String recipientPhoneNumber;

    @JsonSerialize(using = ParcelMapSerializer.class)
    @JsonProperty("parcelID")
    @JsonTypeInfo(use = JsonTypeInfo.Id.NONE, include = As.PROPERTY)
    private Map<String, Parcel> parcels;

    private List<LogStatus> logStatusList;
    private Courier assignedCourier;
    private String assignedCourierName;

    // Default constructor for deserialization
    public Shipment() {
        this.parcels = new HashMap<>();
        this.logStatusList = new ArrayList<>();
    }

    public Shipment(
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
            String recipientPhoneNumber) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.sourceAddress = sourceAddress;
        this.destinationAddress = destinationAddress;
        this.status = status;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
        this.senderName = senderName;
        this.senderPhoneNumber = senderPhoneNumber;
        this.recipientName = recipientName;
        this.recipientPhoneNumber = recipientPhoneNumber;
        this.parcels = parcels != null ? parcels : new HashMap<>();
        this.logStatusList = logStatusList != null ? logStatusList : new ArrayList<>();
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public Address getSourceAddress() {
        return sourceAddress;
    }

    public void setSourceAddress(Address sourceAddress) {
        this.sourceAddress = sourceAddress;
    }

    public Address getDestinationAddress() {
        return destinationAddress;
    }

    public void setDestinationAddress(Address destinationAddress) {
        this.destinationAddress = destinationAddress;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public void setSenderPhoneNumber(String senderPhoneNumber) {
        this.senderPhoneNumber = senderPhoneNumber;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public void setRecipientPhoneNumber(String recipientPhoneNumber) {
        this.recipientPhoneNumber = recipientPhoneNumber;
    }

    public String getId() {
        return id;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public Date getUpdatedDate() {
        return updatedDate;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSenderPhoneNumber() {
        return senderPhoneNumber;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getRecipientPhoneNumber() {
        return recipientPhoneNumber;
    }

    public Map<String, Parcel> getParcels() {
        return parcels;
    }

    public void setParcels(Map<String, Parcel> parcels) {
        this.parcels = parcels != null ? parcels : new HashMap<>();
    }

    public void addParcel(Parcel parcel) {
        if (this.parcels == null) {
            this.parcels = new HashMap<>();
        }
        if (parcel != null) {
            this.parcels.put(parcel.getId(), parcel);
        }
    }

    public void removeParcel(String parcelId) {
        if (this.parcels != null) {
            this.parcels.remove(parcelId);
        }
    }

    public Parcel getParcel(String parcelId) {
        return this.parcels != null ? this.parcels.get(parcelId) : null;
    }

    public List<LogStatus> getLogStatusList() {
        if (logStatusList == null) {
            logStatusList = new ArrayList<>();
        }
        return logStatusList;
    }

    // Only for deserialization purpose
    // @JsonProperty("parcelID")
    // public void setParcelDs(List<String> parcelIDs) {
    //     if (this.parcels == null) {
    //         this.parcels = new HashMap<>();
    //     }

    //     this.parcels.clear();

    //     if (parcelIDs != null) {
    //         for (String id : parcelIDs) {
    //             this.parcels.put(id, null);
    //         }
    //     }
    // }

    public Courier getAssignedCourier() {
        return assignedCourier;
    }

    public void setAssignedCourier(Courier assignedCourier) {
        try {
            if (assignedCourier == null) {
                throw new IllegalArgumentException("Assigned courier cannot be null");
            }
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return;
        }
        this.assignedCourier = assignedCourier;
        this.assignedCourierName = assignedCourier.getName();
    }
}
