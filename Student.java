package app.models;

public class Student {
    private int id;
    private String externalId;
    private String name;
    private String program;
    private String status;
    private String password; // ✅ Added

    public Student() {}

    // Constructor without ID
    public Student(String externalId, String name, String program, String status) {
        this.externalId = externalId;
        this.name = name;
        this.program = program;
        this.status = status;
    }

    // ✅ New constructor with password
    public Student(String externalId, String name, String program, String status, String password) {
        this.externalId = externalId;
        this.name = name;
        this.program = program;
        this.status = status;
        this.password = password;
    }

    // --- Getters & Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // ✅ Added getter and setter for password
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
