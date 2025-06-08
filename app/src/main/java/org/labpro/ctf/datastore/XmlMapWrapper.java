package org.labpro.ctf.datastore;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.labpro.ctf.model.Identifiable;

public class XmlMapWrapper<T extends Identifiable> {
    // Don't serialize the map for XML - it causes issues with UUID keys starting with numbers
    @JsonIgnore private Map<String, T> map = new HashMap<>();

    @JsonProperty("items")
    @JacksonXmlElementWrapper(localName = "items")
    @JacksonXmlProperty(localName = "item")
    private List<T> items = new ArrayList<>();

    public XmlMapWrapper() {}

    public XmlMapWrapper(Map<String, T> data) {
        this.map = data != null ? data : new HashMap<>();

        this.items = new ArrayList<>(this.map.values());
    }

    public Map<String, T> getMap() {
        // Rebuild map from items if it's empty (after deserialization)
        if (map.isEmpty() && items != null && !items.isEmpty()) {
            map = new HashMap<>();
            for (T item : items) {
                if (item != null) {
                    map.put(item.getId(), item);
                }
            }
        }
        return map;
    }

    public void setMap(Map<String, T> map) {
        this.map = map != null ? map : new HashMap<>();
        this.items = new ArrayList<>(this.map.values());
    }

    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items != null ? items : new ArrayList<>();
        this.map = new HashMap<>();
        if (this.items != null) {
            for (T item : this.items) {
                if (item != null) {
                    this.map.put(item.getId(), item);
                }
            }
        }
    }
}
