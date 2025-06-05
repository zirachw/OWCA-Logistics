package org.labpro.ctf.model.shipment;

import java.util.Date;
import org.labpro.ctf.model.Identifiable;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.Dimension;

public abstract class Shipment implements Identifiable {
    private String id;
    private String trackingNumber;
    private String destination;
    private Address sourceAddress;
    private Address destinationAddress;
    private Dimension dimension;
    private ShipmentStatus status;
    private Date createdDate;
    private Date updatedDate;
    private String senderName;
    private String senderPhoneNumber;
    private String recipientName;
    private String recipientPhoneNumber;

    public Shipment(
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
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.destinationAddress = destinationAddress;
        this.sourceAddress = sourceAddress;
        this.dimension = new Dimension(length, width, height);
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

    public void setDestination(String destination) {
        this.destination = destination;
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

    public String getDestination() {
        return destination;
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
