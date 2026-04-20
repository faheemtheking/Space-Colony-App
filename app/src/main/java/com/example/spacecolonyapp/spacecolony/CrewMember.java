package com.example.spacecolonyapp.spacecolony;

public abstract class CrewMember {
    private final int id;
    private final String name;
    private final Specialization specialization;
    private final int baseSkill;
    private final int resilience;
    private final int maxEnergy;
    private int experience;
    private int energy;
    private int missions;
    private int wins;
    private int trainings;

    protected CrewMember(int id, String name, Specialization specialization) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.baseSkill = specialization.skill;
        this.resilience = specialization.resilience;
        this.maxEnergy = specialization.maxEnergy;
        this.energy = maxEnergy;
    }

    public int act() {
        return Math.max(0, getEffectiveSkill() + ColonyStorage.getInstance().randomBonus());
    }

    public void defend(int incomingDamage) {
        int damage = Math.max(0, incomingDamage - resilience);
        energy = Math.max(0, energy - damage);
    }

    public void restoreEnergy() {
        energy = maxEnergy;
    }

    public boolean isAlive() {
        return energy > 0;
    }

    public int getEffectiveSkill() {
        return baseSkill + experience;
    }

    public void gainExperience(int amount) {
        experience += Math.max(0, amount);
    }

    public void addMission(boolean victory) {
        missions++;
        if (victory) {
            wins++;
        }
    }

    public void addTraining() {
        trainings++;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    public int getBaseSkill() {
        return baseSkill;
    }

    public int getResilience() {
        return resilience;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getExperience() {
        return experience;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMissions() {
        return missions;
    }

    public int getWins() {
        return wins;
    }

    public int getTrainings() {
        return trainings;
    }

    public String getSummary() {
        return specialization.label + " " + name + " | skill " + getEffectiveSkill() +
                " | res " + resilience + " | xp " + experience + " | energy " + energy + "/" + maxEnergy;
    }
}
