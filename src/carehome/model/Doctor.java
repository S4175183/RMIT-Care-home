package carehome.model;

import java.io.Serializable;

public class Doctor extends Staff implements Serializable {

    public Doctor(String id, String name) {
        super(id.hashCode(), name, "N/A", "Doctor"); // convert String to int, add placeholder contact
    }

    // Overloaded constructor for future flexibility (if contact info is added)
    public Doctor(String id, String name, String contact) {
        super(id.hashCode(), name, contact, "Doctor");
    }

    // Future: add methods for prescriptions
}
