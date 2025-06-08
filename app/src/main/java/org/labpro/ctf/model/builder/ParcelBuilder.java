package org.labpro.ctf.model.builder;

import java.util.List;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.services.ParcelService;

public class ParcelBuilder implements Builder<Parcel> {
    private ParcelService parcelService;

    public ParcelBuilder(ParcelService parcelService) {
        this.parcelService = parcelService;
    }

    /**
     * Build a new Parcel with the given parameters.
     *
     * @param length the length of the parcel
     * @param width the width of the parcel
     * @param height the height of the parcel
     * @param weight the weight of the parcel
     * @param type the type of the parcel (e.g., "box", "envelope")
     * @return a new UNREGISTERED Parcel instance with a unique ID
     */
    public Parcel build(double length, double width, double height, double weight, String type)
            throws Exception {
        return new Parcel(createId(), false, length, width, height, weight, type);
    }

    /**
     * Build a new Parcel with the given id and parameters.
     *
     * @param id the unique ID for the parcel
     * @param length the length of the parcel
     * @param width the width of the parcel
     * @param height the height of the parcel
     * @param weight the weight of the parcel
     * @param type the type of the parcel (e.g., "box", "envelope")
     * @return a new UNREGISTERED Parcel instance with a unique ID
     */
    public Parcel build(
            String id, double length, double width, double height, double weight, String type)
            throws Exception {
        return new Parcel(id, false, length, width, height, weight, type);
    }

    public String createId() throws Exception {
        List<Parcel> allParcels = parcelService.getAllParcelsAsList();
        int maxId = 0;

        for (Parcel parcel : allParcels) {
            try {
                int currentId = Integer.parseInt(parcel.getId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                throw new Exception(
                        "[Parcel Error] - Invalid ID format for parcel: " + parcel.getId());
            }
        }
        return String.valueOf(maxId + 1);
    }
}
