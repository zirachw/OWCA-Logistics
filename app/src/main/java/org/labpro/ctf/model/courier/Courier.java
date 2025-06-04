package org.labpro.ctf.model.courier;

import org.labpro.ctf.model.Identifiable;

public class Courier implements Identifiable {
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
