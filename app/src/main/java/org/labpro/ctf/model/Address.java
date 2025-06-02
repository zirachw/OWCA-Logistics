package org.labpro.ctf.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Represents an address with comprehensive validation for logistics system Ensures address data
 * integrity and proper formatting with exception handling
 */
public class Address {
    private static final int MIN_ADDRESS_LENGTH = 5;
    private static final int MAX_ADDRESS_LENGTH = 500;
    private static final int MIN_CITY_LENGTH = 2;
    private static final int MAX_CITY_LENGTH = 100;
    private static final int MIN_POSTAL_CODE_LENGTH = 3;
    private static final int MAX_POSTAL_CODE_LENGTH = 20;
    private static final int MIN_COUNTRY_LENGTH = 2;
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
     * Constructor for full address with comprehensive validation
     *
     * @param streetAddress Street address (required, 5-500 characters)
     * @param city City name (required, 2-100 characters, letters only)
     * @param state State/Province (optional for international)
     * @param postalCode Postal/ZIP code (required, 3-20 alphanumeric characters)
     * @param country Country name (required, 2-100 characters, letters only)
     * @throws IllegalArgumentException if any required field is invalid
     * @throws NullPointerException if any required field is null
     */
    public Address(
            String streetAddress, String city, String state, String postalCode, String country) {
        if (streetAddress == null) {
            throw new NullPointerException("Street address cannot be null");
        }
        if (city == null) {
            throw new NullPointerException("City cannot be null");
        }
        if (postalCode == null) {
            throw new NullPointerException("Postal code cannot be null");
        }
        if (country == null) {
            throw new NullPointerException("Country cannot be null");
        }

        if (streetAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Street address cannot be empty or whitespace only");
        }
        if (city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be empty or whitespace only");
        }
        if (postalCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Postal code cannot be empty or whitespace only");
        }
        if (country.trim().isEmpty()) {
            throw new IllegalArgumentException("Country cannot be empty or whitespace only");
        }

        setStreetAddress(streetAddress);
        setCity(city);
        setState(state);
        setPostalCode(postalCode);
        setCountry(country);
    }

    /**
     * Constructor for simple address (single string) with enhanced validation
     *
     * @param fullAddress Complete address as single string (5-500 characters)
     * @throws IllegalArgumentException if address format is invalid
     * @throws NullPointerException if fullAddress is null
     */
    public Address(String fullAddress) {
        if (fullAddress == null) {
            throw new NullPointerException("Address cannot be null");
        }

        String trimmed = fullAddress.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Address cannot be empty or whitespace only");
        }

        if (trimmed.length() < MIN_ADDRESS_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "Address must be at least %d characters long, got %d characters",
                            MIN_ADDRESS_LENGTH, trimmed.length()));
        }

        if (trimmed.length() > MAX_ADDRESS_LENGTH) {
            throw new IllegalArgumentException(
                    String.format(
                            "Address cannot exceed %d characters, got %d characters",
                            MAX_ADDRESS_LENGTH, trimmed.length()));
        }

        if (!ADDRESS_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                    "Address contains invalid characters. Only letters, numbers, spaces, and common punctuation are allowed");
        }

        if (trimmed.matches("^\\s+$")) {
            throw new IllegalArgumentException("Address cannot contain only whitespace");
        }

        if (trimmed.matches("^[\\s.,'-/#]*$")) {
            throw new IllegalArgumentException(
                    "Address must contain at least some alphanumeric characters");
        }

        this.streetAddress = trimmed;
        this.city = "";
        this.state = "";
        this.postalCode = "";
        this.country = "";
    }

    public String getStreetAddress() {
        return streetAddress != null ? streetAddress : "";
    }

    public String getCity() {
        return city != null ? city : "";
    }

    public String getState() {
        return state != null ? state : "";
    }

    public String getPostalCode() {
        return postalCode != null ? postalCode : "";
    }

    public String getCountry() {
        return country != null ? country : "";
    }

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

    /**
     * Returns the full formatted address with proper null safety
     *
     * @return Complete address string, never null
     */
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();

        String street = getStreetAddress();
        String cityValue = getCity();
        String stateValue = getState();
        String postal = getPostalCode();
        String countryValue = getCountry();

        if (!street.isEmpty()) {
            sb.append(street);
        }

        if (!cityValue.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(cityValue);
        }

        if (!stateValue.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(stateValue);
        }

        if (!postal.isEmpty()) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(postal);
        }

        if (!countryValue.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(countryValue);
        }

        return sb.toString();
    }

    /**
     * Validates if this address is complete for domestic shipping Requires street address, city,
     * and postal code
     *
     * @return true if address has required fields for domestic shipping
     */
    public boolean isValidForDomestic() {
        String street = getStreetAddress();
        String cityValue = getCity();
        String postal = getPostalCode();

        return !street.isEmpty()
                && street.length() >= MIN_ADDRESS_LENGTH
                && !cityValue.isEmpty()
                && cityValue.length() >= MIN_CITY_LENGTH
                && !postal.isEmpty()
                && postal.length() >= MIN_POSTAL_CODE_LENGTH;
    }

    /**
     * Validates if this address is complete for international shipping Requires street address,
     * city, postal code, and country
     *
     * @return true if address has required fields for international shipping
     */
    public boolean isValidForInternational() {
        String street = getStreetAddress();
        String cityValue = getCity();
        String postal = getPostalCode();
        String countryValue = getCountry();

        return !street.isEmpty()
                && street.length() >= MIN_ADDRESS_LENGTH
                && !cityValue.isEmpty()
                && cityValue.length() >= MIN_CITY_LENGTH
                && !postal.isEmpty()
                && postal.length() >= MIN_POSTAL_CODE_LENGTH
                && !countryValue.isEmpty()
                && countryValue.length() >= MIN_COUNTRY_LENGTH;
    }

    /**
     * Checks if the address appears to be a valid format
     *
     * @return true if address has basic validity
     */
    public boolean isValidAddress() {
        String street = getStreetAddress();
        return !street.isEmpty() && street.length() >= MIN_ADDRESS_LENGTH;
    }

    /**
     * Gets the total character length of the address
     *
     * @return Total length of all address components
     */
    public int getTotalLength() {
        return getFullAddress().length();
    }

    /**
     * Validates all fields are within acceptable ranges
     *
     * @throws IllegalStateException if any field is in invalid state
     */
    public void validateAllFields() {
        String street = getStreetAddress();
        String cityValue = getCity();
        String stateValue = getState();
        String postal = getPostalCode();
        String countryValue = getCountry();

        if (street.isEmpty() || street.length() < MIN_ADDRESS_LENGTH) {
            throw new IllegalStateException(
                    "Street address is required and must be at least "
                            + MIN_ADDRESS_LENGTH
                            + " characters");
        }

        if (!cityValue.isEmpty() && cityValue.length() < MIN_CITY_LENGTH) {
            throw new IllegalStateException(
                    "City name must be at least " + MIN_CITY_LENGTH + " characters when provided");
        }

        if (!postal.isEmpty() && postal.length() < MIN_POSTAL_CODE_LENGTH) {
            throw new IllegalStateException(
                    "Postal code must be at least "
                            + MIN_POSTAL_CODE_LENGTH
                            + " characters when provided");
        }

        if (!countryValue.isEmpty() && countryValue.length() < MIN_COUNTRY_LENGTH) {
            throw new IllegalStateException(
                    "Country name must be at least "
                            + MIN_COUNTRY_LENGTH
                            + " characters when provided");
        }
    }

    @Override
    public String toString() {
        return getFullAddress();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Address address = (Address) obj;
        return Objects.equals(getStreetAddress(), address.getStreetAddress())
                && Objects.equals(getCity(), address.getCity())
                && Objects.equals(getState(), address.getState())
                && Objects.equals(getPostalCode(), address.getPostalCode())
                && Objects.equals(getCountry(), address.getCountry());
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                getStreetAddress(), getCity(), getState(), getPostalCode(), getCountry());
    }

    /**
     * Creates a copy of this address with validation
     *
     * @return New Address instance with same values
     * @throws RuntimeException if copy operation fails due to invalid state
     */
    public Address copy() {
        try {
            validateAllFields();

            Address copy = new Address(getStreetAddress());
            copy.city = getCity();
            copy.state = getState();
            copy.postalCode = getPostalCode();
            copy.country = getCountry();
            return copy;
        } catch (Exception e) {
            throw new RuntimeException("Failed to copy address: " + e.getMessage(), e);
        }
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
}
