package org.labpro.ctf.model.user;

import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("ADMIN")
public class Admin extends User {
    // TODO: add things related to repositories or services

    public Admin() {
        super();
    }

    public Admin(String id, String name) {
        super(id, name);
    }

    @Override
    public String getUserType() {
        return "ADMIN";
    }
}
