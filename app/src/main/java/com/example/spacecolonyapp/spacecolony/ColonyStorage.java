package com.example.spacecolonyapp.spacecolony;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class ColonyStorage {
    private static final ColonyStorage INSTANCE = new ColonyStorage();

    private final HashMap<Integer, CrewMember> crew = new HashMap<>();
    private final HashMap<Integer, Location> locations = new HashMap<>();
    private final Random random = new Random();
    private int nextId = 1;
    private int missionCount = 0;
    private int totalRecruited = 0;
    private int totalTrainings = 0;
    private int totalMissionWins = 0;

    private ColonyStorage() {
    }

    public static ColonyStorage getInstance() {
        return INSTANCE;
    }

    public CrewMember recruit(String name, Specialization specialization) {
        CrewMember member;
        int id = nextId++;
        switch (specialization) {
            case PILOT:
                member = new CrewTypes.Pilot(id, name);
                break;
            case ENGINEER:
                member = new CrewTypes.Engineer(id, name);
                break;
            case MEDIC:
                member = new CrewTypes.Medic(id, name);
                break;
            case SCIENTIST:
                member = new CrewTypes.Scientist(id, name);
                break;
            case SOLDIER:
            default:
                member = new CrewTypes.Soldier(id, name);
                break;
        }
        crew.put(id, member);
        locations.put(id, Location.QUARTERS);
        totalRecruited++;
        return member;
    }

    public void moveCrew(List<Integer> ids, Location target) {
        for (Integer id : ids) {
            if (crew.containsKey(id)) {
                locations.put(id, target);
                if (target == Location.QUARTERS) {
                    crew.get(id).restoreEnergy();
                }
            }
        }
    }

    public List<CrewMember> listByLocation(Location location) {
        List<CrewMember> list = new ArrayList<>();
        for (Map.Entry<Integer, Location> entry : locations.entrySet()) {
            if (entry.getValue() == location) {
                CrewMember member = crew.get(entry.getKey());
                if (member != null) {
                    list.add(member);
                }
            }
        }
        return list;
    }

    public HashMap<Integer, CrewMember> getCrewMap() {
        return crew;
    }

    public MissionResult launchMission(CrewMember a, CrewMember b) {
        missionCount++;
        Threat threat = generateThreat(missionCount);
        StringBuilder log = new StringBuilder();
        log.append("=== Mission ").append(missionCount).append(" ===\n");
        log.append("Threat: ").append(threat.getName()).append(" ")
                .append(stats(threat.getSkill(), threat.getResilience(), threat.getEnergy(), threat.getMaxEnergy()))
                .append("\n");
        log.append("Crew A: ").append(a.getSummary()).append("\n");
        log.append("Crew B: ").append(b.getSummary()).append("\n");

        int round = 1;
        while (!threat.isDefeated() && (a.isAlive() || b.isAlive())) {
            log.append("--- Round ").append(round++).append(" ---\n");
            runTurn(log, a, threat);
            if (threat.isDefeated()) {
                break;
            }
            runTurn(log, b, threat);
        }

        boolean victory = threat.isDefeated();
        a.addMission(victory);
        b.addMission(victory);
        if (victory) {
            totalMissionWins++;
            log.append("Threat neutralized!\n");
            if (a.isAlive()) {
                a.gainExperience(1);
                log.append(a.getName()).append(" gains +1 XP.\n");
            }
            if (b.isAlive()) {
                b.gainExperience(1);
                log.append(b.getName()).append(" gains +1 XP.\n");
            }
            moveCrew(ids(a, b), Location.MISSION_CONTROL);
        } else {
            log.append("Mission failed. All crew members lost.\n");
        }

        removeIfDead(a);
        removeIfDead(b);

        return new MissionResult(
                log.toString(),
                victory,
                threat.getEnergy(),
                threat.getMaxEnergy(),
                a.getEnergy(),
                a.getMaxEnergy(),
                b.getEnergy(),
                b.getMaxEnergy()
        );
    }

    public Threat startMissionThreat() {
        missionCount++;
        return generateThreat(missionCount);
    }

    public void finishMission(CrewMember a, CrewMember b, boolean victory) {
        a.addMission(victory);
        b.addMission(victory);

        if (victory) {
            totalMissionWins++;
            if (a.isAlive()) {
                a.gainExperience(1);
            }
            if (b.isAlive()) {
                b.gainExperience(1);
            }
            moveCrew(ids(a, b), Location.MISSION_CONTROL);
        }

        removeIfDead(a);
        removeIfDead(b);
    }

    private void runTurn(StringBuilder log, CrewMember actor, Threat threat) {
        if (!actor.isAlive()) {
            return;
        }
        int attackPower = actor.act();
        int before = threat.getEnergy();
        threat.defend(attackPower);
        log.append(actor.getSpecialization().label).append("(").append(actor.getName()).append(") attacks for ")
                .append(Math.max(0, attackPower - threat.getResilience()))
                .append(" damage. Threat ").append(before).append(" -> ").append(threat.getEnergy()).append("\n");
        if (threat.isDefeated()) {
            return;
        }
        int retaliation = threat.attack();
        int actorBefore = actor.getEnergy();
        actor.defend(retaliation);
        log.append(threat.getName()).append(" retaliates for ")
                .append(Math.max(0, retaliation - actor.getResilience()))
                .append(" damage. ").append(actor.getName())
                .append(" ").append(actorBefore).append(" -> ").append(actor.getEnergy()).append("\n");
    }

    private void removeIfDead(CrewMember member) {
        if (!member.isAlive()) {
            crew.remove(member.getId());
            locations.remove(member.getId());
        }
    }

    private List<Integer> ids(CrewMember a, CrewMember b) {
        List<Integer> ids = new ArrayList<>();
        ids.add(a.getId());
        ids.add(b.getId());
        return ids;
    }

    private Threat generateThreat(int missionsDone) {
        String[] names = new String[]{
                "Asteroid Storm", "Alien Raiders", "Solar Flare", "Fuel Leakage", "Kitchen Fire"
        };
        String name = names[random.nextInt(names.length)];
        int skill = 4 + missionsDone;
        int resilience = 1 + (missionsDone / 2);
        int maxEnergy = 18 + (missionsDone * 2);
        return new Threat(name, skill, resilience, maxEnergy);
    }

    public void trainCrew(List<Integer> ids) {
        for (Integer id : ids) {
            CrewMember cm = crew.get(id);
            if (cm != null && locations.get(id) == Location.SIMULATOR) {
                cm.gainExperience(1);
                cm.addTraining();
                totalTrainings++;
            }
        }
    }

    public int getCount(Location location) {
        int count = 0;
        for (Location value : locations.values()) {
            if (value == location) {
                count++;
            }
        }
        return count;
    }

    public String getStatisticsText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Colony totals\n")
                .append("Recruited: ").append(totalRecruited).append("\n")
                .append("Missions launched: ").append(missionCount).append("\n")
                .append("Mission wins: ").append(totalMissionWins).append("\n")
                .append("Training sessions: ").append(totalTrainings).append("\n")
                .append("Active crew: ").append(crew.size()).append("\n\n")
                .append("Crew details\n");
        for (CrewMember member : crew.values()) {
            sb.append(String.format(
                    Locale.US,
                    "#%d %s %s | missions=%d wins=%d training=%d xp=%d energy=%d/%d\n",
                    member.getId(),
                    member.getSpecialization().label,
                    member.getName(),
                    member.getMissions(),
                    member.getWins(),
                    member.getTrainings(),
                    member.getExperience(),
                    member.getEnergy(),
                    member.getMaxEnergy()
            ));
        }
        return sb.toString();
    }

    public int randomBonus() {
        return random.nextInt(3);
    }

    private String stats(int skill, int resilience, int energy, int maxEnergy) {
        return "(skill " + skill + ", res " + resilience + ", energy " + energy + "/" + maxEnergy + ")";
    }
}
