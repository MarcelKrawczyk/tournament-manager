package esportTournamentManager.model;

import java.util.Objects;

public class Score extends ObjectPlus {

    private int teamAScore;
    private int teamBScore;
    private final Match match;

    Score(Match match) {
        super();
        this.match = Objects.requireNonNull(match, "mecz jest wymagany");
    }

    Score(int id, Match match) {
        super(id);
        this.match = Objects.requireNonNull(match, "mecz jest wymagany");
    }

    public Team getWinner() {
        if (!"Finished".equals(getStatus()) || teamAScore == teamBScore) {
            return null;
        }
        return teamAScore > teamBScore ? match.getTeamA() : match.getTeamB();
    }

    public String getStatus() {
        if (match.getStartTime() == null) {
            return "Pending";
        }
        if (match.getEndTime() == null) {
            return "Ongoing";
        }
        return "Finished";
    }

    void update(int teamAScore, int teamBScore) {
        this.teamAScore = teamAScore;
        this.teamBScore = teamBScore;
    }

    public int getTeamAScore() { return teamAScore; }
    public int getTeamBScore() { return teamBScore; }
    public Match getMatch() { return match; }
}
