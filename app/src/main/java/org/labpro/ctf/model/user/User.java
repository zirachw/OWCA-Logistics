package org.labpro.ctf.model.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.nio.file.Path;
import java.time.LocalDate;
import org.labpro.ctf.model.Identifiable;
import org.labpro.ctf.utils.Hash;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "userType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Admin.class, name = "ADMIN"),
    @JsonSubTypes.Type(value = Courier.class, name = "COURIER"),
})
public class User implements Identifiable {
    private String id;
    private String name;
    private String username;
    private String passwordHash;
    private Gender gender;
    private Path profilePicturePath;
    private LocalDate birthDate;

    public User() {
        // Default constructor for deserialization
    }

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // Add a setter for password that handles hashing
    public void setPassword(String plainTextPassword) {
        if (plainTextPassword != null) {
            this.passwordHash = Hash.encrypt(plainTextPassword);
        }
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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean comparePassword(String plainTextPassword) {
        if (this.passwordHash == null || plainTextPassword == null) {
            return false;
        }
        return this.passwordHash.equals(Hash.encrypt(plainTextPassword));
    }

    // Pasti di-override oleh subclass dan cuma untuk serialization purposes
    @JsonProperty("userType")
    public String getUserType() {
        return ""; // Default type for base User class
    }
}
