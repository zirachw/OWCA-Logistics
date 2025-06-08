package org.labpro.ctf.model.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Objects;
import org.labpro.ctf.datastore.serializers.LocalDateXmlDeserializer;
import org.labpro.ctf.datastore.serializers.LocalDateXmlSerializer;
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

    @JsonSerialize(using = LocalDateXmlSerializer.class)
    @JsonDeserialize(using = LocalDateXmlDeserializer.class)
    private LocalDate birthDate;

    public User() {}

    public User(User other) {
        this.id = other.id;
        this.name = other.name;
        this.username = other.username;
        this.passwordHash = other.passwordHash;
        this.gender = other.gender;
        this.birthDate = other.birthDate;
        this.profilePicturePath =
                other.profilePicturePath != null
                        ? Paths.get(other.profilePicturePath.toString())
                        : null;
    }

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void setName(String name) throws Exception {
        if (name == null || name.isEmpty()) {
            throw new Exception("Name cannot be null or empty");
        }
        this.name = name;
    }

    public void setUsername(String username) throws Exception {
        if (username == null || username.isEmpty()) {
            throw new Exception("Username cannot be null or empty");
        }
        this.username = username;
    }

    public void setPassword(String plainTextPassword) throws Exception {
        if (plainTextPassword != null && !plainTextPassword.isEmpty()) {
            this.passwordHash = Hash.encrypt(plainTextPassword);
        } else {
            throw new Exception("Password cannot be null or empty");
        }
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public void setProfilePicturePath(Path profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }

    public void setBirthDate(LocalDate birthDate) throws Exception {
        if (birthDate == null) {
            throw new Exception("Birth date must not be null");
        }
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;

        if (!Objects.equals(id, user.id)) return false;
        if (!Objects.equals(name, user.name)) return false;
        if (!Objects.equals(username, user.username)) return false;
        if (!Objects.equals(passwordHash, user.passwordHash)) return false;
        if (gender != user.gender) return false;
        if (!Objects.equals(profilePicturePath, user.profilePicturePath)) return false;
        return Objects.equals(birthDate, user.birthDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                id, name, username, passwordHash, gender, profilePicturePath, birthDate);
    }

    // Pasti di-override oleh subclass dan cuma untuk serialization purposes
    @JsonProperty("userType")
    public String getUserType() {
        return "";
    }
}
