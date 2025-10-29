package app.models;

public class Course {
    private int id;
    private String code;
    private String name;
    private int lecUnits;
    private int labUnits;
    private int totalUnits;
    private String prerequisites;
    private String semester;
    private boolean approved;
    private String status; // NEW field for "Approved"/"Pending" display

    public Course() {}

    public Course(int id, String code, String name, int lecUnits, int labUnits, int totalUnits,
                  String prerequisites, String semester) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.lecUnits = lecUnits;
        this.labUnits = labUnits;
        this.totalUnits = totalUnits;
        this.prerequisites = prerequisites;
        this.semester = semester;
        this.approved = false;
        this.status = "Pending";
    }

    // --- Getters & Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getLecUnits() { return lecUnits; }
    public void setLecUnits(int lecUnits) { 
        this.lecUnits = lecUnits; 
        updateTotalUnits();
    }

    public int getLabUnits() { return labUnits; }
    public void setLabUnits(int labUnits) { 
        this.labUnits = labUnits; 
        updateTotalUnits();
    }

    public int getTotalUnits() { return totalUnits; }
    public void setTotalUnits(int totalUnits) { this.totalUnits = totalUnits; }

    // For DAO calls that use setUnits()
    public void setUnits(int units) { this.totalUnits = units; }

    public String getPrerequisites() { return prerequisites; }
    public void setPrerequisites(String prerequisites) { this.prerequisites = prerequisites; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // --- Helper: auto-compute total units ---
    private void updateTotalUnits() {
        this.totalUnits = this.lecUnits + this.labUnits;
    }

    // --- Display helper ---
    @Override
    public String toString() {
        return code + " - " + name + " (" + status + ")";
    }
}
