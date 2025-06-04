package org.labpro.ctf.model;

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
    private static final int MIN_COUNTRY_LENGTH = 1;
    private static final int MAX_COUNTRY_LENGTH = 100;

    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9\\s-]+$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z\\s.,'-]+$");
    private static final Pattern ADDRESS_PATTERN = Pattern.compile("^[A-Za-z0-9\\s.,'-/#]+$");

    private String streetAddress;
    private String city;
    private String state;
    private String postalCode;
    private String country;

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
    public Address(Address other) {
        if (other == null) {
            throw new NullPointerException("Cannot copy from null address");
        }
        this.streetAddress = other.streetAddress;
        this.city = other.city;
        this.state = other.state;
        this.postalCode = other.postalCode;
        this.country = other.country;
    }

    // Setters
    public void setStreetAddress(String streetAddress) {
        if (streetAddress == null) {
            throw new NullPointerException("Street address cannot be null");
        }

        String trimmed = streetAddress.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Street address cannot be empty or whitespace only");
        }

        if (trimmed.length() < MIN_ADDRESS_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "Street address must be at least %d characters long, got %d characters",
                            MIN_ADDRESS_LENGTH, trimmed.length()));
        }

        if (trimmed.length() > MAX_ADDRESS_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "Street address cannot exceed %d characters, got %d characters",
                            MAX_ADDRESS_LENGTH, trimmed.length()));
        }

        if (!ADDRESS_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Street address contains invalid characters. Only letters, numbers, spaces, and common punctuation are allowed");
        }

        if (trimmed.matches("^[\\s.,'-/#]*$")) {
            throw new IllegalArgumentException(
                    "Street address must contain at least some alphanumeric characters");
        }

        this.streetAddress = trimmed;
    }

    public void setCity(String city) {
        if (city == null) {
            this.city = "";
            return;
        }

        String trimmed = city.trim();
        if (trimmed.isEmpty()) {
            this.city = "";
            return;
        }

        if (trimmed.length() < MIN_CITY_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "City name must be at least %d characters long, got %d characters",
                            MIN_CITY_LENGTH, trimmed.length()));
        }

        if (trimmed.length() > MAX_CITY_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "City name cannot exceed %d characters, got %d characters",
                            MAX_CITY_LENGTH, trimmed.length()));
        }

        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "City name can only contain letters, spaces, dots, commas, hyphens, and apostrophes");
        }

        if (trimmed.matches("^[\\s.,''-]*$")) {
            throw new IllegalArgumentException("City name must contain at least some letters");
        }

        if (trimmed.matches(".*\\d.*")) {
            throw new IllegalArgumentException("City name cannot contain numbers");
        }

        this.city = trimmed;
    }

    public void setState(String state) {
        if (state == null) {
            this.state = "";
            return;
        }

        String trimmed = state.trim();
        if (trimmed.isEmpty()) {
            this.state = "";
            return;
        }

        if (trimmed.length() > MAX_CITY_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "State name cannot exceed %d characters, got %d characters",
                            MAX_CITY_LENGTH, trimmed.length()));
        }

        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "State name can only contain letters, spaces, dots, commas, hyphens, and apostrophes");
        }

        if (trimmed.matches("^[\\s.,''-]*$")) {
            throw new IllegalArgumentException("State name must contain at least some letters");
        }

        if (trimmed.matches(".*\\d.*")) {
            throw new IllegalArgumentException("State name cannot contain numbers");
        }

        this.state = trimmed;
    }

    public void setPostalCode(String postalCode) {
        if (postalCode == null) {
            this.postalCode = "";
            return;
        }

        String trimmed = postalCode.trim();
        if (trimmed.isEmpty()) {
            this.postalCode = "";
            return;
        }

        if (trimmed.length() < MIN_POSTAL_CODE_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "Postal code must be at least %d characters long, got %d characters",
                            MIN_POSTAL_CODE_LENGTH, trimmed.length()));
        }

        if (trimmed.length() > MAX_POSTAL_CODE_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "Postal code cannot exceed %d characters, got %d characters",
                            MAX_POSTAL_CODE_LENGTH, trimmed.length()));
        }

        if (!POSTAL_CODE_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Postal code can only contain letters, numbers, spaces, and hyphens");
        }

        if (trimmed.matches("^[\\s-]*$")) {
            throw new IllegalArgumentException(
                    "Postal code must contain at least some alphanumeric characters");
        }

        this.postalCode = trimmed;
    }

    public void setCountry(String country) {
        if (country == null) {
            this.country = "";
            return;
        }

        String trimmed = country.trim();
        if (trimmed.isEmpty()) {
            this.country = "";
            return;
        }

        if (trimmed.length() < MIN_COUNTRY_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "Country name must be at least %d characters long, got %d characters",
                            MIN_COUNTRY_LENGTH, trimmed.length()));
        }

        if (trimmed.length() > MAX_COUNTRY_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "Country name cannot exceed %d characters, got %d characters",
                            MAX_COUNTRY_LENGTH, trimmed.length()));
        }

        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Country name can only contain letters, spaces, dots, commas, hyphens, and apostrophes");
        }

        if (trimmed.matches("^[\\s.,''-]*$")) {
            throw new IllegalArgumentException("Country name must contain at least some letters");
        }

        if (trimmed.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Country name cannot contain numbers");
        }

        this.country = trimmed;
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
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();

        sb.append(streetAddress);

        if (!city.isEmpty()) {
            sb.append(", ").append(city);
        }

        if (!state.isEmpty()) {
            sb.append(", ").append(state);
        }

        if (!postalCode.isEmpty()) {
            sb.append(" ").append(postalCode);
        }

        if (!country.isEmpty()) {
            sb.append(", ").append(country);
        }

        return sb.toString();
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
