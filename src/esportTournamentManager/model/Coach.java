package esportTournamentManager.model;

import esportTournamentManager.model.enums.CoachSpecialization;

import java.util.Objects;

public class Coach extends ClubMember {

    private CoachSpecialization specialization;
    private Team team;

    public Coach(String nickname, String realName, String country, CoachSpecialization specialization) {
        super(nickname, realName, country);
        this.specialization = Objects.requireNonNull(specialization, "specjalizacja trenera jest wymagana");
    }

    public Coach(int id, String nickname, String realName, String country, CoachSpecialization specialization) {
        super(id, nickname, realName, country);
        this.specialization = Objects.requireNonNull(specialization, "specjalizacja trenera jest wymagana");
    }

    @Override
    public String getMemberDescription() {
        return getNickname() + " (trener: " + specialization + ")";
    }

    public CoachSpecialization getSpecialization() { return specialization; }
    public void setSpecialization(CoachSpecialization specialization) { this.specialization = Objects.requireNonNull(specialization, "specjalizacja trenera jest wymagana"); }

    public Team getTeam() { return team; }

    void setTeam(Team team) { this.team = team; }
}
