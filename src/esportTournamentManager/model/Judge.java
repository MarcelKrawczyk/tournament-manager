package esportTournamentManager.model;

import esportTournamentManager.util.Validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Judge extends ObjectPlus {

    private String nickname;
    private String realName;
    private final List<Match> assignedMatches = new ArrayList<>();

    public Judge(String nickname, String realName) {
        super();
        this.nickname = Validator.requiredText(nickname, "nickname sędziego");
        this.realName = Validator.requiredText(realName, "imię i nazwisko sędziego");
    }

    public Judge(int id, String nickname, String realName) {
        super(id);
        this.nickname = Validator.requiredText(nickname, "nickname sędziego");
        this.realName = Validator.requiredText(realName, "imię i nazwisko sędziego");
    }

    void attachMatch(Match match) {
        if (!assignedMatches.contains(match)) {
            assignedMatches.add(match);
        }
    }

    void detachMatch(Match match) {
        assignedMatches.remove(match);
    }

    public List<Match> getAssignedMatches() {
        return Collections.unmodifiableList(assignedMatches);
    }

    public void setMatchScore(Match match, int teamAScore, int teamBScore) {
        if (!assignedMatches.contains(match)) {
            throw new IllegalStateException("Sędzia " + nickname + " nie jest przypisany do tego meczu");
        }
        match.updateScore(teamAScore, teamBScore);
    }

    public String getNickname() { return nickname; }
    public String getRealName() { return realName; }

    @Override
    public String toString() {
        return nickname;
    }
}
