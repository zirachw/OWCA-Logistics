package org.labpro.ctf.model;

import java.util.Objects;

/** Represents dimensions (length x width x height) in centimeters */
public class Dimension {
    // Attr
    private double length; // in centimeters
    private double width; // in centimeters
    private double height; // in centimeters

    // Defaul Const untuk JSON serialization/deserialization
    public Dimension() {
        this.length = 0;
        this.width = 0;
        this.height = 0;
    }

    /**
     * Constructor with individual dimensions
     *
     * @param length Length in centimeters (must be > 0)
     * @param width Width in centimeters (must be > 0)
     * @param height Height in centimeters (must be > 0)
     * @throws Exception if any dimension is invalid
     */
    public Dimension(double length, double width, double height) throws Exception {
        try {
            setLength(length);
            setWidth(width);
            setHeight(height);
        } catch (IllegalArgumentException e) {
            throw new Exception("[Dimension Error] - " + e.getMessage());
        }
    }

    /**
     * Copy constructor
     *
     * @param other Dimension to copy from
     * @throws Exception if other is null
     */
    public Dimension(Dimension other) throws Exception {
        try {
            validateNotNull(other, "Cannot copy from null dimension");
            setLength(other.length);
            setWidth(other.width);
            setHeight(other.height);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new Exception("[Dimension Error] - Failed to copy dimension");
        }
    }

    /**
     * Validates a dimension value - Single Responsibility Principle
     *
     * @param value The dimension value to validate
     * @param dimensionName Name of the dimension for error messages
     * @throws IllegalArgumentException if value is invalid
     */
    private void validateDimension(double value, String dimensionName)
            throws IllegalArgumentException {
        if (Double.isNaN(value)) {
            throw new IllegalArgumentException(dimensionName + " cannot be NaN");
        }
        if (Double.isInfinite(value)) {
            throw new IllegalArgumentException(dimensionName + " cannot be infinite");
        }
        if (value <= 0) {
            throw new IllegalArgumentException(dimensionName + " must be greater than 0");
        }
    }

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

    // Getters
    public double getLength() {
        return length;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    // Setters
    public void setLength(double length) throws IllegalArgumentException {
        validateDimension(length, "Length");
        this.length = length;
    }

    public void setWidth(double width) throws IllegalArgumentException {
        validateDimension(width, "Width");
        this.width = width;
    }

    public void setHeight(double height) throws IllegalArgumentException {
        validateDimension(height, "Height");
        this.height = height;
    }

    // Miscellaneous methods

    @Override
    public String toString() {
        return String.format("%.2f x %.2f x %.2f cm", length, width, height);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Dimension dimension = (Dimension) obj;
        return Double.compare(dimension.length, length) == 0
                && Double.compare(dimension.width, width) == 0
                && Double.compare(dimension.height, height) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(length, width, height);
    }

    /**
     * Creates a copy of this dimension
     *
     * @return New Dimension instance with same values
     */
    public Dimension copy() throws Exception {
        return new Dimension(this.length, this.width, this.height);
    }
}
