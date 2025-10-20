package carehome.model;

import java.io.Serializable;

public class Manager extends Staff implements Serializable {

    public Manager(String id, String name) {
        super(id.hashCode(), name, "N/A", "Manager"); // convert String id to int, add placeholder contact
    }

    // Optional overloaded version (if you later want to store contact info)
    public Manager(String id, String name, String contact) {
        super(id.hashCode(), name, contact, "Manager");
    }

    // Future: methods for adding/removing staff
}
