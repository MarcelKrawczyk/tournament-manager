package esportTournamentManager.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Match extends ObjectPlus {

    private Team teamA;
    private Team teamB;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int maxMaps;
    private Judge judge;
    private final Score score;
    private final Stage stage;

    Match(Stage stage, Team teamA, Team teamB, int maxMaps) {
        super();
        this.stage = Objects.requireNonNull(stage, "etap jest wymagany");
        this.teamA = teamA;
        this.teamB = teamB;
        this.maxMaps = maxMaps;
        this.score = new Score(this);
    }

    Match(int id, Stage stage, Team teamA, Team teamB, int maxMaps) {
        super(id);
        this.stage = Objects.requireNonNull(stage, "etap jest wymagany");
        this.teamA = teamA;
        this.teamB = teamB;
        this.maxMaps = maxMaps;
        this.score = new Score(this);
    }

    public boolean isBye() {
        return teamA == null || teamB == null;
    }

    public void resolveBye() {
        if (!isBye()) {
            throw new IllegalStateException("Mecz nie jest meczem typu BYE");
        }
        start();
        score.update(teamA != null ? 2 : 0, teamB != null ? 2 : 0);
        end();
    }

    public void start() {
        if (startTime != null) {
            throw new IllegalStateException("Mecz już się rozpoczął");
        }
        startTime = LocalDateTime.now();
    }
    public void end() {
        if (startTime == null) {
            throw new IllegalStateException("Mecz jeszcze się nie rozpoczął");
        }
        endTime = LocalDateTime.now();
    }

    public void assignJudge(Judge judge) {
        if (this.judge != null) {
            this.judge.detachMatch(this);
        }
        this.judge = judge;
        if (judge != null) {
            judge.attachMatch(this);
        }
    }
    public void updateScore(int teamAScore, int teamBScore) {
        score.update(teamAScore, teamBScore);
    }

    public Team getTeamA() { return teamA; }
    public Team getTeamB() { return teamB; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public int getMaxMaps() { return maxMaps; }
    public Judge getJudge() { return judge; }
    public Score getScore() { return score; }
    public Stage getStage() { return stage; }

    void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    @Override
    public String toString() {
        String a = teamA != null ? teamA.getName() : "BYE";
        String b = teamB != null ? teamB.getName() : "BYE";
        return a + " vs " + b;
    }
}
