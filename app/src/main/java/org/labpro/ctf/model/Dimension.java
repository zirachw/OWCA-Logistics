package org.labpro.ctf.model;

import java.text.DecimalFormat;
import java.util.Objects;

/**
 * Represents 3D dimensions (length x width x height) for parcels All measurements are in
 * centimeters
 */
public class Dimension {
    private static final double MIN_DIMENSION = 0.1; // 1mm minimum
    private static final double MAX_DIMENSION = 1000.0; // 10 meters maximum
    private static final double PRECISION_TOLERANCE = 0.001; // tolerance for floating point
    private static final DecimalFormat FORMATTER = new DecimalFormat("#.##");

    private static final double MAX_VOLUME = 1000000.0; // 1 cubic meter maximum
    private static final double MIN_VOLUME = 0.001; // 1 cubic cm minimum
    private static final double MAX_SURFACE_AREA = 600000.0; // Maximum reasonable surface area

    private double length; // in centimeters
    private double width; // in centimeters
    private double height; // in centimeters

    /**
     * Constructor with individual dimensions and comprehensive validation
     *
     * @param length Length in centimeters (0.1 - 1000.0)
     * @param width Width in centimeters (0.1 - 1000.0)
     * @param height Height in centimeters (0.1 - 1000.0)
     * @throws IllegalArgumentException if any dimension is invalid
     * @throws ArithmeticException if resulting volume/surface area exceeds limits
     */
    public Dimension(double length, double width, double height) {
        validateDimension(length, "Length");
        validateDimension(width, "Width");
        validateDimension(height, "Height");

        validateVolumeCalculation(length, width, height);
        validateSurfaceAreaCalculation(length, width, height);

        this.length = length;
        this.width = width;
        this.height = height;
    }

    /**
     * Constructor from array [length, width, height] with enhanced validation
     *
     * @param dimensions Array containing [length, width, height] in cm
     * @throws IllegalArgumentException if array is invalid or dimensions are invalid
     * @throws NullPointerException if dimensions array is null
     * @throws ArithmeticException if resulting volume/surface area exceeds limits
     */
    public Dimension(double[] dimensions) {
        if (dimensions == null) {
            throw new NullPointerException("Dimensions array cannot be null");
        }

        if (dimensions.length == 0) {
            throw new IllegalArgumentException("Dimensions array cannot be empty");
        }

        if (dimensions.length != 3) {
            throw new IllegalArgumentException(
                    String.format(
                            "Dimensions array must contain exactly 3 values [length, width, height], got %d values",
                            dimensions.length));
        }

        for (int i = 0; i < dimensions.length; i++) {
            if (Double.isNaN(dimensions[i])) {
                throw new IllegalArgumentException(
                        String.format("Dimension at index %d is NaN", i));
            }
            if (Double.isInfinite(dimensions[i])) {
                throw new IllegalArgumentException(
                        String.format("Dimension at index %d is infinite", i));
            }
        }

        String[] names = {"Length", "Width", "Height"};
        for (int i = 0; i < dimensions.length; i++) {
            validateDimension(dimensions[i], names[i]);
        }

        validateVolumeCalculation(dimensions[0], dimensions[1], dimensions[2]);
        validateSurfaceAreaCalculation(dimensions[0], dimensions[1], dimensions[2]);

        this.length = dimensions[0];
        this.width = dimensions[1];
        this.height = dimensions[2];
    }

    /**
     * Copy constructor with comprehensive validation
     *
     * @param other Dimension to copy from
     * @throws NullPointerException if other is null
     * @throws IllegalArgumentException if other contains invalid values
     */
    public Dimension(Dimension other) {
        if (other == null) {
            throw new NullPointerException("Cannot copy from null dimension");
        }

        if (!isDimensionValueValid(other.length)
                || !isDimensionValueValid(other.width)
                || !isDimensionValueValid(other.height)) {
            throw new IllegalArgumentException(
                    "Cannot copy from dimension with invalid basic dimension values");
        }

        try {
            validateDimension(other.length, "Length");
            validateDimension(other.width, "Width");
            validateDimension(other.height, "Height");

            validateVolumeCalculation(other.length, other.width, other.height);
            validateSurfaceAreaCalculation(other.length, other.width, other.height);

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Source dimension contains invalid values: " + e.getMessage(), e);
        }

        this.length = other.length;
        this.width = other.width;
        this.height = other.height;
    }

    public double getLength() {
        return length;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    /**
     * Helper method to check if a single dimension value is valid (used to avoid recursion)
     *
     * @param value Dimension value to check
     * @return true if dimension is valid
     */
    private boolean isDimensionValueValid(double value) {
        return !Double.isNaN(value)
                && !Double.isInfinite(value)
                && value >= MIN_DIMENSION
                && value <= MAX_DIMENSION;
    }

    /**
     * Returns dimensions as array [length, width, height]
     *
     * @return Array of dimensions in cm, never null
     */
    public double[] toArray() {
        return new double[] {length, width, height};
    }

    public void setLength(double length) {
        validateDimension(length, "Length");

        double oldLength = this.length;
        this.length = length;

        try {
            validateVolumeCalculation(this.length, this.width, this.height);
            validateSurfaceAreaCalculation(this.length, this.width, this.height);
        } catch (ArithmeticException e) {
            // Rollback on failure
            this.length = oldLength;
            throw new ArithmeticException(
                    "Setting length to "
                            + length
                            + " would create invalid dimension: "
                            + e.getMessage());
        }
    }

    public void setWidth(double width) {
        validateDimension(width, "Width");

        double oldWidth = this.width;
        this.width = width;

        try {
            validateVolumeCalculation(this.length, this.width, this.height);
            validateSurfaceAreaCalculation(this.length, this.width, this.height);
        } catch (ArithmeticException e) {
            // Rollback on failure
            this.width = oldWidth;
            throw new ArithmeticException(
                    "Setting width to "
                            + width
                            + " would create invalid dimension: "
                            + e.getMessage());
        }
    }

    public void setHeight(double height) {
        validateDimension(height, "Height");

        double oldHeight = this.height;
        this.height = height;

        try {
            validateVolumeCalculation(this.length, this.width, this.height);
            validateSurfaceAreaCalculation(this.length, this.width, this.height);
        } catch (ArithmeticException e) {
            // Rollback on failure
            this.height = oldHeight;
            throw new ArithmeticException(
                    "Setting height to "
                            + height
                            + " would create invalid dimension: "
                            + e.getMessage());
        }
    }

    /**
     * Sets all dimensions at once with full transactional behavior
     *
     * @param length New length value
     * @param width New width value
     * @param height New height value
     * @throws IllegalArgumentException if any dimension is invalid
     * @throws ArithmeticException if resulting volume/surface area exceeds limits
     */
    public void setDimensions(double length, double width, double height) {
        validateDimension(length, "Length");
        validateDimension(width, "Width");
        validateDimension(height, "Height");

        validateVolumeCalculation(length, width, height);
        validateSurfaceAreaCalculation(length, width, height);

        this.length = length;
        this.width = width;
        this.height = height;
    }

    /**
     * Enhanced dimension validation with detailed error messages
     *
     * @param value Dimension value to validate
     * @param dimensionName Name of dimension for error messages
     * @throws IllegalArgumentException if dimension is invalid
     */
    private void validateDimension(double value, String dimensionName) {
        if (Double.isNaN(value)) {
            throw new IllegalArgumentException(
                    String.format("%s cannot be NaN (Not a Number)", dimensionName));
        }

        if (Double.isInfinite(value)) {
            throw new IllegalArgumentException(
                    String.format("%s cannot be infinite", dimensionName));
        }

        if (value <= 0) {
            throw new IllegalArgumentException(
                    String.format(
                            "%s must be positive (greater than 0), got %.6f",
                            dimensionName, value));
        }

        if (value < MIN_DIMENSION) {
            throw new IllegalArgumentException(
                    String.format(
                            "%s must be at least %.1f cm, got %.6f cm",
                            dimensionName, MIN_DIMENSION, value));
        }

        if (value > MAX_DIMENSION) {
            throw new IllegalArgumentException(
                    String.format(
                            "%s cannot exceed %.1f cm, got %.6f cm",
                            dimensionName, MAX_DIMENSION, value));
        }
    }

    /**
     * Validates volume calculation without modifying state
     *
     * @param l Length value
     * @param w Width value
     * @param h Height value
     * @throws ArithmeticException if volume is outside valid range or calculation fails
     */
    private void validateVolumeCalculation(double l, double w, double h) {
        if (l <= 0 || w <= 0 || h <= 0) {
            return;
        }

        try {
            if (l > Math.sqrt(Double.MAX_VALUE)
                    || w > Math.sqrt(Double.MAX_VALUE)
                    || h > Math.sqrt(Double.MAX_VALUE)) {
                throw new ArithmeticException(
                        "Dimension values too large, would cause overflow in volume calculation");
            }

            double volume = l * w * h;

            if (Double.isInfinite(volume)) {
                throw new ArithmeticException("Volume calculation resulted in infinity");
            }

            if (Double.isNaN(volume)) {
                throw new ArithmeticException("Volume calculation resulted in NaN");
            }

            if (volume > MAX_VOLUME) {
                throw new ArithmeticException(
                        String.format(
                                "Volume %.2f cm³ exceeds maximum allowed volume %.2f cm³",
                                volume, MAX_VOLUME));
            }

            if (volume < MIN_VOLUME) {
                throw new ArithmeticException(
                        String.format(
                                "Volume %.6f cm³ is below minimum allowed volume %.6f cm³",
                                volume, MIN_VOLUME));
            }

        } catch (ArithmeticException e) {
            throw e;
        } catch (Exception e) {
            throw new ArithmeticException("Volume validation failed: " + e.getMessage());
        }
    }

    /**
     * Validates surface area calculation without modifying state
     *
     * @param l Length value
     * @param w Width value
     * @param h Height value
     * @throws ArithmeticException if surface area calculation fails or exceeds limits
     */
    private void validateSurfaceAreaCalculation(double l, double w, double h) {
        if (l <= 0 || w <= 0 || h <= 0) {
            return;
        }

        try {
            double area = 2 * (l * w + l * h + w * h);

            if (Double.isInfinite(area)) {
                throw new ArithmeticException("Surface area calculation resulted in infinity");
            }

            if (Double.isNaN(area)) {
                throw new ArithmeticException("Surface area calculation resulted in NaN");
            }

            if (area > MAX_SURFACE_AREA) {
                throw new ArithmeticException(
                        String.format(
                                "Surface area %.2f cm² exceeds reasonable maximum %.2f cm²",
                                area, MAX_SURFACE_AREA));
            }

        } catch (ArithmeticException e) {
            throw e;
        } catch (Exception e) {
            throw new ArithmeticException("Surface area validation failed: " + e.getMessage());
        }
    }

    /**
     * Calculates volume in cubic centimeters -
     *
     * @return Volume in cm³
     * @throws ArithmeticException if calculation results in overflow
     */
    public double getVolume() {
        try {
            double volume = length * width * height;
            if (Double.isInfinite(volume)) {
                throw new ArithmeticException("Volume calculation resulted in infinity");
            }
            if (Double.isNaN(volume)) {
                throw new ArithmeticException("Volume calculation resulted in NaN");
            }
            return volume;
        } catch (Exception e) {
            throw new ArithmeticException("Failed to calculate volume: " + e.getMessage());
        }
    }

    /**
     * Calculates surface area in square centimeters -
     *
     * @return Surface area in cm²
     * @throws ArithmeticException if calculation results in overflow
     */
    public double getSurfaceArea() {
        try {
            double area = 2 * (length * width + length * height + width * height);
            if (Double.isInfinite(area)) {
                throw new ArithmeticException("Surface area calculation resulted in infinity");
            }
            if (Double.isNaN(area)) {
                throw new ArithmeticException("Surface area calculation resulted in NaN");
            }
            return area;
        } catch (Exception e) {
            throw new ArithmeticException("Failed to calculate surface area: " + e.getMessage());
        }
    }

    /**
     * Gets the longest dimension
     *
     * @return Maximum dimension value in cm
     */
    public double getMaxDimension() {
        return Math.max(Math.max(length, width), height);
    }

    /**
     * Gets the shortest dimension
     *
     * @return Minimum dimension value in cm
     */
    public double getMinDimension() {
        return Math.min(Math.min(length, width), height);
    }

    /**
     * Checks if package fits within size constraints
     *
     * @param maxLength Maximum allowed length (must be positive and finite)
     * @param maxWidth Maximum allowed width (must be positive and finite)
     * @param maxHeight Maximum allowed height (must be positive and finite)
     * @return true if package fits within constraints
     * @throws IllegalArgumentException if any max value is invalid
     */
    public boolean fitsWithin(double maxLength, double maxWidth, double maxHeight) {
        if (maxLength <= 0 || maxWidth <= 0 || maxHeight <= 0) {
            throw new IllegalArgumentException(
                    String.format(
                            "Maximum dimensions must be positive, got: length=%.6f, width=%.6f, height=%.6f",
                            maxLength, maxWidth, maxHeight));
        }

        if (Double.isNaN(maxLength) || Double.isNaN(maxWidth) || Double.isNaN(maxHeight)) {
            throw new IllegalArgumentException("Maximum dimensions cannot be NaN");
        }

        if (Double.isInfinite(maxLength)
                || Double.isInfinite(maxWidth)
                || Double.isInfinite(maxHeight)) {
            throw new IllegalArgumentException("Maximum dimensions cannot be infinite");
        }

        return length <= maxLength && width <= maxWidth && height <= maxHeight;
    }

    /**
     * Checks if this is a cubic package (all dimensions equal within tolerance)
     *
     * @param tolerance Tolerance for dimension comparison (must be non-negative and finite)
     * @return true if all dimensions are equal within tolerance
     * @throws IllegalArgumentException if tolerance is invalid
     */
    public boolean isCubic(double tolerance) {
        if (tolerance < 0) {
            throw new IllegalArgumentException(
                    String.format("Tolerance must be non-negative, got %.6f", tolerance));
        }

        if (Double.isNaN(tolerance)) {
            throw new IllegalArgumentException("Tolerance cannot be NaN");
        }

        if (Double.isInfinite(tolerance)) {
            throw new IllegalArgumentException("Tolerance cannot be infinite");
        }

        return Math.abs(length - width) <= tolerance
                && Math.abs(length - height) <= tolerance
                && Math.abs(width - height) <= tolerance;
    }

    /**
     * Checks if this is a cubic package with default tolerance (0.1 cm)
     *
     * @return true if all dimensions are approximately equal
     */
    public boolean isCubic() {
        return isCubic(0.1);
    }

    /**
     * Scales all dimensions by a factor with comprehensive validation and overflow detection
     *
     * @param factor Scaling factor (must be positive and finite)
     * @return New Dimension with scaled values
     * @throws IllegalArgumentException if factor is invalid
     * @throws ArithmeticException if scaling results in invalid dimensions or overflow
     */
    public Dimension scale(double factor) {
        if (Double.isNaN(factor)) {
            throw new IllegalArgumentException("Scale factor cannot be NaN");
        }

        if (Double.isInfinite(factor)) {
            throw new IllegalArgumentException("Scale factor cannot be infinite");
        }

        if (factor <= 0) {
            throw new IllegalArgumentException(
                    String.format("Scale factor must be positive, got %.6f", factor));
        }

        try {
            if (length * factor > MAX_DIMENSION
                    || width * factor > MAX_DIMENSION
                    || height * factor > MAX_DIMENSION) {
                throw new ArithmeticException(
                        String.format(
                                "Scaling by factor %.6f would exceed maximum dimension limit",
                                factor));
            }

            if (length * factor < MIN_DIMENSION
                    || width * factor < MIN_DIMENSION
                    || height * factor < MIN_DIMENSION) {
                throw new ArithmeticException(
                        String.format(
                                "Scaling by factor %.6f would fall below minimum dimension limit",
                                factor));
            }

            double newLength = length * factor;
            double newWidth = width * factor;
            double newHeight = height * factor;

            if (Double.isNaN(newLength) || Double.isNaN(newWidth) || Double.isNaN(newHeight)) {
                throw new ArithmeticException("Scaling resulted in NaN values");
            }

            if (Double.isInfinite(newLength)
                    || Double.isInfinite(newWidth)
                    || Double.isInfinite(newHeight)) {
                throw new ArithmeticException("Scaling resulted in infinite values");
            }

            return new Dimension(newLength, newWidth, newHeight);

        } catch (IllegalArgumentException | ArithmeticException e) {
            throw new ArithmeticException("Scaling operation failed: " + e.getMessage());
        }
    }

    /**
     * Returns formatted dimension string (L x W x H) with error handling
     *
     * @return Formatted string like "10.5 x 7.2 x 3.8 cm"
     */
    public String getFormattedDimensions() {
        try {
            return FORMATTER.format(length)
                    + " x "
                    + FORMATTER.format(width)
                    + " x "
                    + FORMATTER.format(height)
                    + " cm";
        } catch (Exception e) {
            return String.format("%.2f x %.2f x %.2f cm", length, width, height);
        }
    }

    /**
     * Returns compact dimension string with error handling
     *
     * @return Compact string like "10.5x7.2x3.8"
     */
    public String getCompactDimensions() {
        try {
            return FORMATTER.format(length)
                    + "x"
                    + FORMATTER.format(width)
                    + "x"
                    + FORMATTER.format(height);
        } catch (Exception e) {
            return String.format("%.2fx%.2fx%.2f", length, width, height);
        }
    }

    /**
     * Checks if this dimension is valid according to all logistics constraints FIXED: Direct
     * calculation without calling getVolume() or getSurfaceArea() to avoid recursion
     *
     * @return true if all dimensions are within valid ranges and calculations are valid
     */
    public boolean isValidDimension() {
        try {
            // Check basic dimension validity using helper method
            if (!isDimensionValueValid(length)
                    || !isDimensionValueValid(width)
                    || !isDimensionValueValid(height)) {
                return false;
            }

            double volume = length * width * height;
            if (Double.isNaN(volume)
                    || Double.isInfinite(volume)
                    || volume < MIN_VOLUME
                    || volume > MAX_VOLUME) {
                return false;
            }

            double surfaceArea = 2 * (length * width + length * height + width * height);
            if (Double.isNaN(surfaceArea)
                    || Double.isInfinite(surfaceArea)
                    || surfaceArea > MAX_SURFACE_AREA) {
                return false;
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String toString() {
        try {
            return getFormattedDimensions();
        } catch (Exception e) {
            return String.format("Dimension[%.2f,%.2f,%.2f]", length, width, height);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Dimension dimension = (Dimension) obj;

        return Math.abs(dimension.length - length) < PRECISION_TOLERANCE
                && Math.abs(dimension.width - width) < PRECISION_TOLERANCE
                && Math.abs(dimension.height - height) < PRECISION_TOLERANCE;
    }

    @Override
    public int hashCode() {
        long lengthBits = Double.doubleToLongBits(Math.round(length * 1000) / 1000.0);
        long widthBits = Double.doubleToLongBits(Math.round(width * 1000) / 1000.0);
        long heightBits = Double.doubleToLongBits(Math.round(height * 1000) / 1000.0);
        return Objects.hash(lengthBits, widthBits, heightBits);
    }

    /**
     * Creates a copy of this dimension - NO STATE VALIDATION to avoid recursion
     *
     * @return New Dimension instance with same values
     * @throws RuntimeException if copy operation fails
     */
    public Dimension copy() {
        try {
            return new Dimension(this.length, this.width, this.height);
        } catch (Exception e) {
            throw new RuntimeException("Failed to copy dimension: " + e.getMessage(), e);
        }
    }

    /**
     * Compares dimensions for size (by volume) - NO STATE VALIDATION to avoid recursion
     *
     * @param other Dimension to compare with
     * @return negative if this is smaller, positive if larger, 0 if equal volume
     * @throws NullPointerException if other is null
     * @throws ArithmeticException if volume calculation fails
     */
    public int compareVolume(Dimension other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare with null dimension");
        }

        try {
            double thisVolume = this.getVolume();
            double otherVolume = other.getVolume();
            return Double.compare(thisVolume, otherVolume);
        } catch (Exception e) {
            throw new ArithmeticException("Volume comparison failed: " + e.getMessage());
        }
    }

    /**
     * Factory method for cubic dimensions with validation
     *
     * @param side Side length for cube (must be within valid dimension range)
     * @return New cubic Dimension
     * @throws IllegalArgumentException if side is invalid
     * @throws ArithmeticException if resulting cube exceeds volume/surface area limits
     */
    public static Dimension createCube(double side) {
        if (Double.isNaN(side)) {
            throw new IllegalArgumentException("Cube side cannot be NaN");
        }

        if (Double.isInfinite(side)) {
            throw new IllegalArgumentException("Cube side cannot be infinite");
        }

        if (side <= 0) {
            throw new IllegalArgumentException(
                    String.format("Cube side must be positive, got %.6f", side));
        }

        return new Dimension(side, side, side);
    }

    /**
     * Factory method for standard envelope dimensions
     *
     * @return Standard envelope dimension (22.9 x 16.2 x 0.5 cm)
     * @throws RuntimeException if factory method fails (should never happen)
     */
    public static Dimension createStandardEnvelope() {
        try {
            return new Dimension(22.9, 16.2, 0.5);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to create standard envelope dimension: " + e.getMessage(), e);
        }
    }

    /**
     * Factory method for small box dimensions
     *
     * @return Standard small box dimension (20 x 15 x 10 cm)
     * @throws RuntimeException if factory method fails (should never happen)
     */
    public static Dimension createSmallBox() {
        try {
            return new Dimension(20.0, 15.0, 10.0);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to create small box dimension: " + e.getMessage(), e);
        }
    }

    /**
     * Factory method for medium box dimensions
     *
     * @return Standard medium box dimension (40 x 30 x 20 cm)
     * @throws RuntimeException if factory method fails (should never happen)
     */
    public static Dimension createMediumBox() {
        try {
            return new Dimension(40.0, 30.0, 20.0);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to create medium box dimension: " + e.getMessage(), e);
        }
    }

    /**
     * Factory method for large box dimensions
     *
     * @return Standard large box dimension (60 x 45 x 30 cm)
     * @throws RuntimeException if factory method fails (should never happen)
     */
    public static Dimension createLargeBox() {
        try {
            return new Dimension(60.0, 45.0, 30.0);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to create large box dimension: " + e.getMessage(), e);
        }
    }

    public static double getMinDimensionLimit() {
        return MIN_DIMENSION;
    }

    public static double getMaxDimensionLimit() {
        return MAX_DIMENSION;
    }

    public static double getMaxVolumeLimit() {
        return MAX_VOLUME;
    }

    public static double getMinVolumeLimit() {
        return MIN_VOLUME;
    }

    public static double getMaxSurfaceAreaLimit() {
        return MAX_SURFACE_AREA;
    }

    public static double getPrecisionTolerance() {
        return PRECISION_TOLERANCE;
    }
}
