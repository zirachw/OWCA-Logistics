package org.labpro.ctf.model.user;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.util.Objects;

@JsonTypeName("COURIER")
public class Courier extends User {

    private boolean enableNotification = false;

    public Courier() {
        super();
    }

    public Courier(Courier other) {
        super(other);
    }

    public Courier(String id, String name) {
        super(id, name);
    }

    public boolean isEnableNotification() {
        return enableNotification;
    }

    public void enableNotification() {
        this.enableNotification = true;
    }

    public void disableNotification() {
        this.enableNotification = false;
    }

    @Override
    public String getUserType() {
        return "COURIER";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;

        Courier courier = (Courier) o;
        return getId().equals(courier.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getId());
    }
}
