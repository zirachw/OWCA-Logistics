package org.labpro.ctf.model.shipment;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.labpro.ctf.datastore.serializers.ParcelMapDeserializer;
import org.labpro.ctf.datastore.serializers.ParcelMapSerializer;
import org.labpro.ctf.model.Address;
import org.labpro.ctf.model.Identifiable;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.user.Courier;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "shipmentType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = DomesticShipment.class, name = "DOMESTIC"),
    @JsonSubTypes.Type(value = InternationalShipment.class, name = "INTERNATIONAL")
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
    @JsonDeserialize(using = ParcelMapDeserializer.class)
    @JsonProperty("parcelID")
    private Map<String, Parcel> parcels;

    private List<LogStatus> logStatusList;

    @JsonProperty("assignedCourier")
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
            String recipientPhoneNumber)
            throws Exception {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.sourceAddress =
                validateText(sourceAddress, "Source address must not be null or empty");
        this.destinationAddress =
                validateText(destinationAddress, "Destination address must not be null or empty");
        this.status = status;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
        this.senderName = validateText(senderName, "Sender name must not be null or empty");
        this.senderPhoneNumber = validatePhoneNumber(senderPhoneNumber);
        this.recipientName = validateText(recipientName, "Sender name must not be null or empty");
        ;
        this.recipientPhoneNumber = validatePhoneNumber(recipientPhoneNumber);
        this.parcels = parcels != null ? parcels : new HashMap<>();
        this.logStatusList = logStatusList != null ? logStatusList : new ArrayList<>();
    }

    // Methods for XML serialization support (used by mixin)
    public List<Parcel> getParcelsList() {
        return parcels != null ? new ArrayList<>(parcels.values()) : new ArrayList<>();
    }

    public void setParcelsList(List<Parcel> parcelsList) {
        this.parcels = new HashMap<>();
        if (parcelsList != null) {
            for (Parcel parcel : parcelsList) {
                if (parcel != null) {
                    this.parcels.put(parcel.getId(), parcel);
                }
            }
        }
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
        if (this.status != null) {
            logStatusList.add(
                    new LogStatus(LocalDateTime.now(), this.status, getStatusMessage(this.status)));
        }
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

    public void setLogStatusList(List<LogStatus> logStatusList) {
        this.logStatusList = logStatusList;
    }

    @JsonProperty("shipmentType")
    public abstract String getShipmentType();

    public Courier getAssignedCourier() {
        return assignedCourier;
    }

    public void setAssignedCourier(Courier assignedCourier) {
        this.assignedCourier = assignedCourier != null ? new Courier(assignedCourier) : null;
        if (assignedCourier != null) {
            this.assignedCourierName = assignedCourier.getName();
        }
    }

    public String getAssignedCourierName() {
        return assignedCourierName;
    }

    public void setAssignedCourierName(String assignedCourierName) {
        this.assignedCourierName = assignedCourierName;
    }

    private String validatePhoneNumber(String phoneNumber) throws Exception {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            throw new Exception("Phone number must not be null or empty");
        }

        // Simple validation: check if the phone number contains only digits and has a length of 12
        if (!phoneNumber.matches("\\d{12}")) {
            throw new Exception("Phone number must be a 12-digit number");
        }
        return phoneNumber;
    }

    private String validateText(String text, String errorMessage) throws Exception {
        if (text == null || text.trim().isEmpty()) {
            throw new Exception(errorMessage);
        }
        return text;
    }

    private Address validateText(Address address, String errorMessage) throws Exception {
        if (address == null || address.getFullAddress().trim().isEmpty()) {
            throw new Exception(errorMessage);
        }
        return address;
    }

    private String getStatusMessage(ShipmentStatus status) {
        switch (status) {
            case WAITING_CONFIRMATION:
                return "Waiting for courier confirmation.";
            case PROCESSING:
                return "Confirmed by courier but not yet picked up.";
            case WAITING_COURIER:
                return "About to be picked up by courier.";
            case SHIPPED:
                return "On the way to destination.";
            case ARRIVED_AT_DESTINATION:
                return "Arrived at destination.";
            default:
                return "Shipment failed.";
        }
    }
}
