package edu.uoh.ucrs.model;

public class Course {
    private final String code;
    private final String name;
    private final int creditHours;
    private final String prerequisite;
    private int availableSeats;

    public Course(String code, String name, int creditHours, String prerequisite, int availableSeats) {
        this.code = code;
        this.name = name;
        this.creditHours = creditHours;
        this.prerequisite = prerequisite;
        this.availableSeats = availableSeats;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public int getCreditHours() { return creditHours; }
    public String getPrerequisite() { return prerequisite; }
    public int getAvailableSeats() { return availableSeats; }

    public void decreaseSeat() {
        availableSeats--;
    }

    public void increaseSeat() {
        availableSeats++;
    }

    @Override
    public String toString() {
        return String.format("%s - %s | %d credits | prerequisite: %s | seats: %d",
                code, name, creditHours,
                prerequisite == null ? "None" : prerequisite,
                availableSeats);
    }
}
