package org.labpro.ctf.model;

import java.util.Objects;

/** Represents dimensions (length x width x height) in centimeters */
public class Dimension {
    // Attr
    private double length; // in centimeters
    private double width; // in centimeters
    private double height; // in centimeters

    /**
     * Constructor with individual dimensions
     *
     * @param length Length in centimeters (must be > 0)
     * @param width Width in centimeters (must be > 0)
     * @param height Height in centimeters (must be > 0)
     * @throws IllegalArgumentException if any dimension is invalid
     */
    public Dimension(double length, double width, double height) {
        setLength(length);
        setWidth(width);
        setHeight(height);
    }

    /**
     * Constructor from array [length, width, height]
     *
     * @param dimensions Array containing [length, width, height] in cm
     * @throws IllegalArgumentException if array is invalid or dimensions are invalid
     * @throws NullPointerException if dimensions array is null
     */
    public Dimension(double[] dimensions) {
        validateArray(dimensions);
        validateArrayDimensions(dimensions);

        this.length = dimensions[0];
        this.width = dimensions[1];
        this.height = dimensions[2];
    }

    /**
     * Copy constructor
     *
     * @param other Dimension to copy from
     * @throws NullPointerException if other is null
     */
    public Dimension(Dimension other) {
        validateNotNull(other, "Cannot copy from null dimension");
        this.length = other.length;
        this.width = other.width;
        this.height = other.height;
    }

    /**
     * Validates a dimension value - Single Responsibility Principle
     *
     * @param value The dimension value to validate
     * @param dimensionName Name of the dimension for error messages
     * @throws IllegalArgumentException if value is invalid
     */
    private void validateDimension(double value, String dimensionName) {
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
     * Validates array structure (null check and length check)
     *
     * @param dimensions Array to validate
     * @throws NullPointerException if array is null
     * @throws IllegalArgumentException if array length is not 3
     */
    private void validateArray(double[] dimensions) {
        if (dimensions == null) {
            throw new NullPointerException("Dimensions array cannot be null");
        }
        if (dimensions.length != 3) {
            throw new IllegalArgumentException(
                    "Dimensions array must contain exactly 3 values [length, width, height]");
        }
    }

    /**
     * Validates all dimension values in array
     *
     * @param dimensions Array containing dimension values
     * @throws IllegalArgumentException if any dimension value is invalid
     */
    private void validateArrayDimensions(double[] dimensions) {
        String[] names = {"Length", "Width", "Height"};
        for (int i = 0; i < dimensions.length; i++) {
            validateDimension(dimensions[i], names[i]);
        }
    }

    /**
     * Validates object is not null
     *
     * @param obj Object to check
     * @param message Error message if null
     * @throws NullPointerException if object is null
     */
    private void validateNotNull(Object obj, String message) {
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

    // Setters - now using DRY principle with shared validation
    public void setLength(double length) {
        validateDimension(length, "Length");
        this.length = length;
    }

    public void setWidth(double width) {
        validateDimension(width, "Width");
        this.width = width;
    }

    public void setHeight(double height) {
        validateDimension(height, "Height");
        this.height = height;
    }

    // Miscellaneous methods

    /**
     * Returns dimensions as array [length, width, height]
     *
     * @return Array of dimensions in cm
     */
    public double[] toArray() {
        return new double[] {length, width, height};
    }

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
    public Dimension copy() {
        return new Dimension(this.length, this.width, this.height);
    }
}
