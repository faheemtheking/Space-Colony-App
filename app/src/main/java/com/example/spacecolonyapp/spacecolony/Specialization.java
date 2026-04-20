package com.example.spacecolonyapp.spacecolony;

public enum Specialization {
    PILOT("Pilot", 5, 4, 20, 0xFF1E88E5),
    ENGINEER("Engineer", 6, 3, 19, 0xFFFDD835),
    MEDIC("Medic", 7, 2, 18, 0xFF43A047),
    SCIENTIST("Scientist", 8, 1, 17, 0xFF8E24AA),
    SOLDIER("Soldier", 9, 0, 16, 0xFFE53935);

    public final String label;
    public final int skill;
    public final int resilience;
    public final int maxEnergy;
    public final int color;

    Specialization(String label, int skill, int resilience, int maxEnergy, int color) {
        this.label = label;
        this.skill = skill;
        this.resilience = resilience;
        this.maxEnergy = maxEnergy;
        this.color = color;
    }
}
