package esportTournamentManager.model;

import esportTournamentManager.model.enums.Region;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Owner extends ClubMember {
    private final List<Team> teams = new ArrayList<>();
    public Owner(String nickname, String realName, String country) {
        super(nickname, realName, country);
    }
    public Owner(int id, String nickname, String realName, String country) {
        super(id, nickname, realName, country);
    }
    public Team createTeam(String name, Region region) {
        return new Team(name, region, this);
    }
    void attachTeam(Team team) {
        if (!teams.contains(team)) {
            teams.add(team);
        }
    }
    public List<Team> getTeams() {
        return Collections.unmodifiableList(teams);
    }

    @Override
    public String getMemberDescription() {
        return getNickname() + " (właściciel, drużyn: " + teams.size() + ")";
    }
}
