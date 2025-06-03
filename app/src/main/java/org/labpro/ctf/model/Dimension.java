package org.labpro.ctf.model;

import java.util.Objects;

/**
 * Represents dimensions (length x width x height) in centimeters
 */
public class Dimension {
    // Attr
    private double length; // in centimeters
    private double width;  // in centimeters  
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
        if (dimensions == null) {
            throw new NullPointerException("Dimensions array cannot be null");
        }
        if (dimensions.length != 3) {
            throw new IllegalArgumentException("Dimensions array must contain exactly 3 values [length, width, height]");
        }
        
        String[] names = {"Length", "Width", "Height"};
        for (int i = 0; i < dimensions.length; i++) {
            if (Double.isNaN(dimensions[i])) {
                throw new IllegalArgumentException(names[i] + " cannot be NaN");
            }
            if (Double.isInfinite(dimensions[i])) {
                throw new IllegalArgumentException(names[i] + " cannot be infinite");
            }
            if (dimensions[i] <= 0) {
                throw new IllegalArgumentException(names[i] + " must be greater than 0");
            }
        }
        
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
        if (other == null) {
            throw new NullPointerException("Cannot copy from null dimension");
        }
        this.length = other.length;
        this.width = other.width;
        this.height = other.height;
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
    public void setLength(double length) {
        if (Double.isNaN(length)) {
            throw new IllegalArgumentException("Length cannot be NaN");
        }
        if (Double.isInfinite(length)) {
            throw new IllegalArgumentException("Length cannot be infinite");
        }
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be greater than 0");
        }
        this.length = length;
    }

    public void setWidth(double width) {
        if (Double.isNaN(width)) {
            throw new IllegalArgumentException("Width cannot be NaN");
        }
        if (Double.isInfinite(width)) {
            throw new IllegalArgumentException("Width cannot be infinite");
        }
        if (width <= 0) {
            throw new IllegalArgumentException("Width must be greater than 0");
        }
        this.width = width;
    }

    public void setHeight(double height) {
        if (Double.isNaN(height)) {
            throw new IllegalArgumentException("Height cannot be NaN");
        }
        if (Double.isInfinite(height)) {
            throw new IllegalArgumentException("Height cannot be infinite");
        }
        if (height <= 0) {
            throw new IllegalArgumentException("Height must be greater than 0");
        }
        this.height = height;
    }

    /**
     * Returns dimensions as array [length, width, height]
     *
     * @return Array of dimensions in cm
     */
    public double[] toArray() {
        return new double[]{length, width, height};
    }


    // will be used?
    /**
     * Calculates volume in cubic centimeters
     *
     * @return Volume in cm³
     */
    public double getVolume() {
        return length * width * height;
    }

    /**
     * Calculates surface area in square centimeters
     *
     * @return Surface area in cm²
     */
    public double getSurfaceArea() {
        return 2 * (length * width + length * height + width * height);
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
        return Double.compare(dimension.length, length) == 0 &&
               Double.compare(dimension.width, width) == 0 &&
               Double.compare(dimension.height, height) == 0;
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

    /**
     * Compares dimensions by volume
     *
     * @param other Dimension to compare with
     * @return negative if this is smaller, positive if larger, 0 if equal volume
     * @throws NullPointerException if other is null
     */
    public int compareVolume(Dimension other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare with null dimension");
        }
        return Double.compare(this.getVolume(), other.getVolume());
    }
}