package org.labpro.ctf.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Objects;
import java.util.regex.Pattern;

/** Represents an address, ensures address data with exception handling */
public class Address {
    // Attr
    private static final int MIN_ADDRESS_LENGTH = 1;
    private static final int MAX_ADDRESS_LENGTH = 500;
    private static final int MIN_CITY_LENGTH = 1;
    private static final int MAX_CITY_LENGTH = 100;
    private static final int MIN_POSTAL_CODE_LENGTH = 1;
    private static final int MAX_POSTAL_CODE_LENGTH = 20;

    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9\\s-]+$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z\\s.,'-]+$");
    private static final Pattern ADDRESS_PATTERN = Pattern.compile("^[A-Za-z0-9\\s.,'-/#]+$");

    private String streetAddress;
    private String city;
    private String state;
    private String postalCode;
    private String country;

    // Default constructor for JSON serialization/deserialization
    public Address() {
        this.streetAddress = "";
        this.city = "";
        this.state = "";
        this.postalCode = "";
        this.country = "";
    }

    /**
     * Constructor for full address
     *
     * @param streetAddress Street address (required, 1-500 characters)
     * @param city City name (can be null, will be converted to empty string)
     * @param state State/Province (can be null, will be converted to empty string)
     * @param postalCode Postal/ZIP code (can be null, will be converted to empty string)
     * @param country Country name (can be null, will be converted to empty string)
     * @throws IllegalArgumentException if any field is invalid
     * @throws NullPointerException if streetAddress is null
     */
    public Address(
            String streetAddress, String city, String state, String postalCode, String country) {
        setStreetAddress(streetAddress);
        setCity(city);
        setState(state);
        setPostalCode(postalCode);
        setCountry(country);
    }

    /**
     * Copy constructor
     *
     * @param other Address to copy from
     * @throws NullPointerException if other is null
     */
    public Address(Address other) throws NullPointerException {
        validateNotNull(other, "Cannot copy from null address");
        this.streetAddress = other.streetAddress;
        this.city = other.city;
        this.state = other.state;
        this.postalCode = other.postalCode;
        this.country = other.country;
    }

    // Validation methods

    /**
     * Validates object is not null
     *
     * @param obj Object to check
     * @param message Error message if null
     * @throws NullPointerException if object is null
     */
    private void validateNotNull(Object obj, String message) throws NullPointerException {
        if (obj == null) {
            throw new NullPointerException(message);
        }
    }

    private void validateStringLength(String value, int minLength, int maxLength, String fieldName)
            throws IllegalArgumentException {
        if (value.length() < minLength) {
            throw new IllegalArgumentException(
                    String.format(
                            "%s must be at least %d characters long, got %d characters",
                            fieldName, minLength, value.length()));
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(
                    String.format(
                            "%s cannot exceed %d characters, got %d characters",
                            fieldName, maxLength, value.length()));
        }
    }

    private void validatePattern(
            String value, Pattern pattern, String fieldName, String allowedChars)
            throws IllegalArgumentException {
        if (!pattern.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    String.format("%s contains invalid characters. %s", fieldName, allowedChars));
        }
    }

    private void validateContainsAlphanumeric(String value, String fieldName)
            throws IllegalArgumentException {
        if (value.matches("^[\\s.,'-/#]*$")) {
            throw new IllegalArgumentException(
                    String.format(
                            "%s must contain at least some alphanumeric characters", fieldName));
        }
    }

    private void validateContainsLetters(String value, String fieldName)
            throws IllegalArgumentException {
        if (value.matches("^[\\s.,''-]*$")) {
            throw new IllegalArgumentException(
                    String.format("%s must contain at least some letters", fieldName));
        }
    }

    private void validateNoNumbers(String value, String fieldName) throws IllegalArgumentException {
        if (value.matches(".*\\d.*")) {
            throw new IllegalArgumentException(
                    String.format("%s cannot contain numbers", fieldName));
        }
    }

    private String normalizeOptionalField(String value) {
        return value == null ? "" : value.trim();
    }

    private void validateNotEmpty(String value, String message) throws IllegalArgumentException {
        if (value.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    private void validateOptionalNameField(String value, String fieldName)
            throws IllegalArgumentException {
        if (value.isEmpty()) return;

        validateStringLength(value, MIN_CITY_LENGTH, MAX_CITY_LENGTH, fieldName);
        validatePattern(
                value,
                NAME_PATTERN,
                fieldName,
                "Only letters, spaces, dots, commas, hyphens, and apostrophes are allowed");
        validateContainsLetters(value, fieldName);
        validateNoNumbers(value, fieldName);
    }

    // Setters
    public void setStreetAddress(String streetAddress) {
        validateNotNull(streetAddress, "Street address cannot be null");

        String trimmed = streetAddress.trim();
        validateNotEmpty(trimmed, "Street address cannot be empty or whitespace only");
        validateStringLength(trimmed, MIN_ADDRESS_LENGTH, MAX_ADDRESS_LENGTH, "Street address");
        validatePattern(
                trimmed,
                ADDRESS_PATTERN,
                "Street address",
                "Only letters, numbers, spaces, and common punctuation are allowed");
        validateContainsAlphanumeric(trimmed, "Street address");

        this.streetAddress = trimmed;
    }

    public void setCity(String city) {
        String normalized = normalizeOptionalField(city);
        validateOptionalNameField(normalized, "City name");
        this.city = normalized;
    }

    public void setState(String state) {
        String normalized = normalizeOptionalField(state);
        validateOptionalNameField(normalized, "State name");
        this.state = normalized;
    }

    public void setPostalCode(String postalCode) {
        String normalized = normalizeOptionalField(postalCode);
        if (normalized.isEmpty()) {
            this.postalCode = normalized;
            return;
        }

        validateStringLength(
                normalized, MIN_POSTAL_CODE_LENGTH, MAX_POSTAL_CODE_LENGTH, "Postal code");
        validatePattern(
                normalized,
                POSTAL_CODE_PATTERN,
                "Postal code",
                "Only letters, numbers, spaces, and hyphens are allowed");
        validateContainsAlphanumeric(normalized, "Postal code");

        this.postalCode = normalized;
    }

    public void setCountry(String country) {
        String normalized = normalizeOptionalField(country);
        validateOptionalNameField(normalized, "Country name");
        this.country = normalized;
    }

    // Getters
    public String getStreetAddress() {
        return streetAddress;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

    public static int getMinAddressLength() {
        return MIN_ADDRESS_LENGTH;
    }

    public static int getMaxAddressLength() {
        return MAX_ADDRESS_LENGTH;
    }

    public static int getMinCityLength() {
        return MIN_CITY_LENGTH;
    }

    public static int getMaxCityLength() {
        return MAX_CITY_LENGTH;
    }

    public static int getMinPostalCodeLength() {
        return MIN_POSTAL_CODE_LENGTH;
    }

    public static int getMaxPostalCodeLength() {
        return MAX_POSTAL_CODE_LENGTH;
    }

    /**
     * Returns the full formatted address
     *
     * @return Complete address string, never null
     */
    @JsonIgnore
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();

        appendStreetAddress(sb);
        appendCityAndState(sb);
        appendPostalCode(sb);
        appendCountry(sb);

        return sb.toString();
    }

    private void appendStreetAddress(StringBuilder sb) {
        sb.append(streetAddress);
    }

    private void appendCityAndState(StringBuilder sb) {
        if (!city.isEmpty()) {
            sb.append(", ").append(city);
        }
        if (!state.isEmpty()) {
            sb.append(", ").append(state);
        }
    }

    private void appendPostalCode(StringBuilder sb) {
        if (!postalCode.isEmpty()) {
            sb.append(" ").append(postalCode);
        }
    }

    private void appendCountry(StringBuilder sb) {
        if (!country.isEmpty()) {
            sb.append(", ").append(country);
        }
    }

    // Miscellaneous methods
    @Override
    public String toString() {
        return getFullAddress();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Address address = (Address) obj;
        return Objects.equals(streetAddress, address.streetAddress)
                && Objects.equals(city, address.city)
                && Objects.equals(state, address.state)
                && Objects.equals(postalCode, address.postalCode)
                && Objects.equals(country, address.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(streetAddress, city, state, postalCode, country);
    }

    /**
     * Creates a copy of this address
     *
     * @return New Address instance with same values
     * @throws RuntimeException if copy operation fails due to invalid state
     */
    public Address copy() {
        try {
            return new Address(
                    this.streetAddress, this.city, this.state, this.postalCode, this.country);
        } catch (Exception e) {
            throw new RuntimeException("Failed to copy address: " + e.getMessage(), e);
        }
    }
}
