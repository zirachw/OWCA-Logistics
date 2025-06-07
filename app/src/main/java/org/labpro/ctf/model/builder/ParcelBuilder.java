package org.labpro.ctf.model.builder;

import java.util.List;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.services.ParcelService;

public class ParcelBuilder implements Builder<Parcel> {
    private ParcelService parcelService;

    public ParcelBuilder(ParcelService parcelService) {
        this.parcelService = parcelService;
    }

    public Parcel build(
            boolean status,
            double length,
            double width,
            double height,
            double weight,
            String type) {
        return new Parcel(createId(), status, length, width, height, weight, type);
    }

    public String createId() {
        List<Parcel> allParcels = parcelService.getAllParcelsAsList();
        int maxId = 0;

        for (Parcel parcel : allParcels) {
            try {
                int currentId = Integer.parseInt(parcel.getId());
                if (currentId > maxId) {
                    maxId = currentId;
                }
            } catch (NumberFormatException e) {
                continue;
            }
        }
        return String.valueOf(maxId + 1);
    }
}
