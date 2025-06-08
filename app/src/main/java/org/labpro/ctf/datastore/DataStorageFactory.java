package org.labpro.ctf.datastore;

import org.labpro.ctf.model.Identifiable;

public final class DataStorageFactory { //

    /** Biar ga bisa diinstansiasi. Jadi ini cuma static factory class. */
    private DataStorageFactory() {
        // This class is not meant to be instantiated.
    }

    public static <T extends Identifiable> DataStoreAdapter<T> createAdapter(
            String filePath, Class<T> clazz, StorageFormat fileFormat) throws Exception {
        switch (fileFormat) {
            case JSON:
                return new JsonAdapter<>(filePath, clazz);
            case XML:
                return new XmlAdapter<>(filePath, clazz);
            default:
                throw new Exception("[Loading Error] - Unsupported storage format: " + fileFormat);
        }
    }
}
