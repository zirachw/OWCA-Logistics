package org.labpro.ctf.model.user;

import java.nio.file.Path;
import java.time.LocalDate;
import org.labpro.ctf.utils.Hash;

public class User {
    private String name;
    private String username;
    private String passwordHash;
    private Gender gender;
    private Path profilePicturePath;
    private LocalDate birthDate;
    private Role
            role; // currently still an attribute, needs more consideration on moving it as a child

    User(String name) {
        this.name = name;
    }

    public boolean comparePassword(String plainTextPassword) {
        return this.passwordHash.equals(Hash.encrypt(plainTextPassword));
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.passwordHash = Hash.encrypt(password);
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public void setProfilePicturePath(Path profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getName() {
        return this.name;
    }

    public String getUsername() {
        return this.username;
    }

    public Gender getGender() {
        return this.gender;
    }

    public Path getProfilePicturePath() {
        return this.profilePicturePath;
    }

    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public Role getRole() {
        return this.role;
    }
}
