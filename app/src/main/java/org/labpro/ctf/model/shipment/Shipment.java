package org.labpro.ctf.model.shipment;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.Identifiable;
import org.labpro.ctf.model.parcel.Parcel;

public abstract class Shipment implements Identifiable {
    private String id;
    private String trackingNumber;
    private Address sourceAddress;
    private Address destinationAddress;
    private Map<String, Parcel> parcels; // Map of parcels by ID instead of list of IDs
    private ShipmentStatus status;
    private Date createdDate;
    private Date updatedDate;
    private String senderName;
    private String senderPhoneNumber;
    private String recipientName;
    private String recipientPhoneNumber;

    // Default constructor for deserialization
    public Shipment() {
        this.parcels = new HashMap<>();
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
        this.parcels = parcels != null ? parcels : new HashMap<>();
        this.status = status;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
        this.senderName = senderName;
        this.senderPhoneNumber = senderPhoneNumber;
        this.recipientName = recipientName;
        this.recipientPhoneNumber = recipientPhoneNumber;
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
}
