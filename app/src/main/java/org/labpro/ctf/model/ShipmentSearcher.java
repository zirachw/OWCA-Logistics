package org.labpro.ctf.model;

import java.util.Collection;
import org.labpro.ctf.model.shipment.Shipment;

public interface ShipmentSearcher<T extends Shipment> {
    Collection<? extends T> search();
}
