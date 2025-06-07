package org.labpro.ctf.model.shipment;

import java.time.LocalDateTime;

public class LogStatus {
    private LocalDateTime timestamp;
    private ShipmentStatus status;
    private String message;

    // Default constructor for deserialization
    public LogStatus() {}

    public LogStatus(LocalDateTime timestamp, ShipmentStatus status, String message) {
        this.timestamp = timestamp;
        this.status = status;
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "LogStatus{"
                + "timestamp="
                + timestamp
                + ", status="
                + status
                + ", message='"
                + message
                + '\''
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LogStatus)) return false;

        LogStatus logStatus = (LogStatus) o;

        if (!timestamp.equals(logStatus.timestamp)) return false;
        if (status != logStatus.status) return false;
        return message.equals(logStatus.message);
    }

    @Override
    public int hashCode() {
        int result = timestamp.hashCode();
        result = 31 * result + status.hashCode();
        result = 31 * result + message.hashCode();
        return result;
    }
}
