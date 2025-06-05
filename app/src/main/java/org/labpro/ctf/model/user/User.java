package org.labpro.ctf.model.user;

import java.nio.file.Path;
import java.time.LocalDate;
import org.labpro.ctf.model.Identifiable;
import org.labpro.ctf.utils.Hash;

public class User implements Identifiable {
    private String id;
    private String name;
    private String username;
    private String passwordHash;
    private Gender gender;
    private Path profilePicturePath;
    private LocalDate birthDate;

    User(String id, String name) {
        this.id = id;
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

    public void setId(String id) {
        this.id = id;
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

    public String getId() {
        return this.id;
    }
}
