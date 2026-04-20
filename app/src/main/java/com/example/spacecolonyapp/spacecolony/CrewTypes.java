package com.example.spacecolonyapp.spacecolony;

final class CrewTypes {
    private CrewTypes() {
    }

    static class Pilot extends CrewMember {
        Pilot(int id, String name) {
            super(id, name, Specialization.PILOT);
        }
    }

    static class Engineer extends CrewMember {
        Engineer(int id, String name) {
            super(id, name, Specialization.ENGINEER);
        }
    }

    static class Medic extends CrewMember {
        Medic(int id, String name) {
            super(id, name, Specialization.MEDIC);
        }
    }

    static class Scientist extends CrewMember {
        Scientist(int id, String name) {
            super(id, name, Specialization.SCIENTIST);
        }
    }

    static class Soldier extends CrewMember {
        Soldier(int id, String name) {
            super(id, name, Specialization.SOLDIER);
        }
    }
}
