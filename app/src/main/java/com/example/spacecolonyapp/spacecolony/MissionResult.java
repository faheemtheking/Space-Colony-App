package com.example.spacecolonyapp.spacecolony;

public class MissionResult {
    public final String log;
    public final boolean victory;
    public final int threatEnergy;
    public final int threatMaxEnergy;
    public final int crewAEnergy;
    public final int crewAMaxEnergy;
    public final int crewBEnergy;
    public final int crewBMaxEnergy;

    public MissionResult(
            String log,
            boolean victory,
            int threatEnergy,
            int threatMaxEnergy,
            int crewAEnergy,
            int crewAMaxEnergy,
            int crewBEnergy,
            int crewBMaxEnergy
    ) {
        this.log = log;
        this.victory = victory;
        this.threatEnergy = threatEnergy;
        this.threatMaxEnergy = threatMaxEnergy;
        this.crewAEnergy = crewAEnergy;
        this.crewAMaxEnergy = crewAMaxEnergy;
        this.crewBEnergy = crewBEnergy;
        this.crewBMaxEnergy = crewBMaxEnergy;
    }
}
