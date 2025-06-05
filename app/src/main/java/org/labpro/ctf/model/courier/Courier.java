package org.labpro.ctf.model.courier;

import org.labpro.ctf.model.Identifiable;

public class Courier implements Identifiable {
    private String id;

    // Default constructor for deserialization
    public Courier() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
