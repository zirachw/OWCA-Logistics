package org.labpro.ctf.model.packet;

import org.labpro.ctf.model.Identifiable;

public class Packet implements Identifiable {
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
