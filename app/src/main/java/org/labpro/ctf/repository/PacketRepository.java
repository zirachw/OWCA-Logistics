package org.labpro.ctf.repository;

import org.labpro.ctf.datastore.DataStoreAdapter;
import org.labpro.ctf.model.packet.Packet;

/** Repository for managing Packet entities. Note: Packet model is not yet implemented. */
public class PacketRepository extends AbstractRepository<Packet> {

    /**
     * Creates a new PacketRepository with the given data store adapter.
     *
     * @param adapter the data store adapter for persisting packets
     */
    public PacketRepository(DataStoreAdapter<Packet> adapter) {
        super(adapter);
    }
}
