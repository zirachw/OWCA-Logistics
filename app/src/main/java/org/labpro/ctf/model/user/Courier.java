package org.labpro.ctf.model.user;

import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("COURIER")
public class Courier extends User {
    // TODO: add things related shipment and possibly notification later (subscription maybe)

    public Courier() {
        super();
    }

    public Courier(String id, String name) {
        super(id, name);
    }

    @Override
    public String getUserType() {
        return "COURIER";
    }
}
