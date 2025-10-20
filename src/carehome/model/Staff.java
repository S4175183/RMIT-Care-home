package carehome.model;

public class Staff {
    private int id;
    private String name;
    private String contact;
    private String role; // "Doctor" or "Nurse"

    public Staff(int id, String name, String contact, String role) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.role = role;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getRole() { return role; }
    public void setName(String name) { this.name = name; }
    public void setContact(String contact) { this.contact = contact; }
}