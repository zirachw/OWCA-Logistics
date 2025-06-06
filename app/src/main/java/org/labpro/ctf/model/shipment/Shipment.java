package org.labpro.ctf.model.shipment;

import java.util.Date;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.Dimension;
import org.labpro.ctf.model.Identifiable;

public abstract class Shipment implements Identifiable {
    private String id;
    private String trackingNumber;
    private Address sourceAddress;
    private Address destinationAddress;
    private Dimension dimension;
    private double weightKg; // Added missing field
    private ShipmentStatus status;
    private Date createdDate;
    private Date updatedDate;
    private String senderName;
    private String senderPhoneNumber;
    private String recipientName;
    private String recipientPhoneNumber;

    // Default constructor buat deserialization
    public Shipment() {}

    public Shipment(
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
            String recipientPhoneNumber) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.sourceAddress = sourceAddress;
        this.destinationAddress = destinationAddress;
        this.dimension = new Dimension(length, width, height);
        this.weightKg = weight;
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

    public Dimension getDimension() {
        return dimension;
    }

    public void setDimension(Dimension dimension) {
        this.dimension = dimension;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero");
        }
        this.weightKg = weightKg;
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
