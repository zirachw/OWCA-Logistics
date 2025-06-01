package org.labpro.ctf.model;

import java.util.Collection;

public interface ShipmentSearcher<T extends Shipment> {
    Collection<? extends T> search();
}
