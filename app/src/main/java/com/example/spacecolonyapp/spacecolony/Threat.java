package com.example.spacecolonyapp.spacecolony;

public class Threat {
    private final String name;
    private final int skill;
    private final int resilience;
    private final int maxEnergy;
    private int energy;

    public Threat(String name, int skill, int resilience, int maxEnergy) {
        this.name = name;
        this.skill = skill;
        this.resilience = resilience;
        this.maxEnergy = maxEnergy;
        this.energy = maxEnergy;
    }

    public int attack() {
        return Math.max(0, skill + ColonyStorage.getInstance().randomBonus());
    }

    public void defend(int incomingDamage) {
        int damage = Math.max(0, incomingDamage - resilience);
        energy = Math.max(0, energy - damage);
    }

    public boolean isDefeated() {
        return energy <= 0;
    }

    public String getName() {
        return name;
    }

    public int getSkill() {
        return skill;
    }

    public int getResilience() {
        return resilience;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getEnergy() {
        return energy;
    }
}
