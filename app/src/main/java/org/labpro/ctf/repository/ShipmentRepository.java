package org.labpro.ctf.repository;

import java.util.List;
import java.util.Map;
import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.parcel.Parcel;
import org.labpro.ctf.model.shipment.Shipment;

/** Repository for managing Shipment entities. */
public class ShipmentRepository extends AbstractRepository<Shipment> {

    private ParcelRepository parcelRepository;

    /**
     * Creates a new ShipmentRepository with the given data store adapter.
     *
     * @param adapter the data store adapter for persisting shipments
     */
    public ShipmentRepository(
            DataStoreAdapter<Shipment, Map<String, Shipment>> adapter, ParcelRepository parcelRepo)
            throws Exception {
        super(adapter);
        this.parcelRepository = parcelRepo;
        loadAllAsMap();
    }

    @Override
    public void loadAllAsMap() throws Exception {
        super.loadAllAsMap();

        assert this.parcelRepository != null : "ParcelRepository must be set before loading!";

        Map<String, Parcel> allParcels = parcelRepository.getAll();
        for (Shipment shipment : this.getAll().values()) {
            List<String> parcelIdsToLink =
                    shipment.getParcels().keySet().stream()
                            .filter(parcelId -> allParcels.containsKey(parcelId))
                            .toList();
            for (String parcelId : parcelIdsToLink) {
                Parcel parcelToLink = allParcels.get(parcelId);
                if (parcelToLink != null) {
                    shipment.addParcel(parcelToLink);
                }
            }
        }
    }

    public void setParcelRepository(ParcelRepository parcelRepository) {
        assert parcelRepository != null : "ParcelRepository must not be null";
        this.parcelRepository = parcelRepository;
    }
}
