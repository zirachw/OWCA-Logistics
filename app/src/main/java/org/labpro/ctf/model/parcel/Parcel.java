package org.labpro.ctf.model.parcel;

import org.labpro.ctf.model.Dimension;
import org.labpro.ctf.model.Identifiable;

public class Parcel implements Identifiable {

    private static final boolean REGISTERED = true;
    private static final boolean UNREGISTERED = false;

    private String id;
    private boolean status;
    private Dimension dimension;
    private double weight;
    private String type;

    public Parcel() {
        this.id = "999";
        this.status = UNREGISTERED;
        this.dimension = new Dimension();
        this.weight = 0.0;
        this.type = "Null";
    }

    public Parcel(
            String id,
            boolean status,
            double length,
            double width,
            double height,
            double weight,
            String type)
            throws Exception {
        this.id = id;
        this.status = status;
        this.dimension = new Dimension(length, width, height);
        this.weight = validateWeight(weight);
        this.type = validateType(type);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public void setRegistered() {
        this.status = REGISTERED;
    }

    public Dimension getDimension() {
        return dimension;
    }

    public void setDimension(Dimension dimension) {
        this.dimension = dimension;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    private double validateWeight(double weight) throws Exception {
        if (weight <= 0) {
            throw new Exception("[Parcel Error] - Weight must be greater than zero.");
        }
        return weight;
    }

    private String validateType(String type) throws Exception {
        if (type == null || type.isEmpty()) {
            throw new Exception("[Parcel Error] - Type must not be null or empty.");
        }
        return type;
    }

    @Override
    public String toString() {
        return "Parcel{"
                + "id='"
                + id
                + '\''
                + ", status="
                + status
                + ", dimension="
                + dimension
                + ", weight="
                + weight
                + ", type='"
                + type
                + '\''
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Parcel parcel = (Parcel) o;

        if (status != parcel.status) return false;
        if (Double.compare(parcel.weight, weight) != 0) return false;
        if (!id.equals(parcel.id)) return false;
        if (!dimension.equals(parcel.dimension)) return false;
        return type.equals(parcel.type);
    }

    @Override
    public int hashCode() {
        int result;
        long temp;
        result = id.hashCode();
        result = 31 * result + (status ? 1 : 0);
        result = 31 * result + dimension.hashCode();
        temp = Double.doubleToLongBits(weight);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        result = 31 * result + type.hashCode();
        return result;
    }
}
