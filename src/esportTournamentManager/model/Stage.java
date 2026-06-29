package esportTournamentManager.model;

import esportTournamentManager.model.enums.MatchFormat;
import esportTournamentManager.util.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Stage extends ObjectPlus {

    private String name;
    private int roundNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean isCompleted;
    private Stage nextStage;
    private final List<Match> matches = new ArrayList<>();
    private final Tournament tournament;

    Stage(Tournament tournament, String name, int roundNumber) {
        super();
        this.tournament = Objects.requireNonNull(tournament, "turniej jest wymagany");
        this.name = Validator.requiredText(name, "nazwa etapu");
        this.roundNumber = roundNumber;
    }

    Stage(int id, Tournament tournament, String name, int roundNumber) {
        super(id);
        this.tournament = Objects.requireNonNull(tournament, "turniej jest wymagany");
        this.name = Validator.requiredText(name, "nazwa etapu");
        this.roundNumber = roundNumber;
    }

    public Match addMatch(Team teamA, Team teamB, int maxMaps) {
        Match match = new Match(this, teamA, teamB, maxMaps);
        matches.add(match);
        return match;
    }

    Match restoreMatch(int id, Team teamA, Team teamB, int maxMaps) {
        Match match = new Match(id, this, teamA, teamB, maxMaps);
        matches.add(match);
        return match;
    }

    public boolean allMatchesFinished() {
        for (Match m : matches) {
            if (!"Finished".equals(m.getScore().getStatus())) {
                return false;
            }
        }
        return true;
    }
    public void generateNextStageMatches() {
        if (nextStage == null) {
            throw new IllegalStateException("Etap " + name + " jest finałem — brak kolejnego etapu");
        }
        if (!allMatchesFinished()) {
            throw new IllegalStateException("Nie wszystkie mecze etapu " + name + " zostały zakończone");
        }
        List<Team> winners = new ArrayList<>();
        for (Match m : matches) {
            winners.add(m.getScore().getWinner());
        }
        int maxMaps = tournament.getRuleset().getMatchFormat() == MatchFormat.BO5 ? 5
                : tournament.getRuleset().getMatchFormat() == MatchFormat.BO3 ? 3 : 1;
        for (int i = 0; i + 1 < winners.size(); i += 2) {
            nextStage.addMatch(winners.get(i), winners.get(i + 1), maxMaps);
        }
    }

    public void complete() {
        if (!allMatchesFinished()) {
            throw new IllegalStateException("Nie można zamknąć etapu — trwają mecze");
        }
        isCompleted = true;
        endDate = LocalDate.now();
    }

    public String getName() { return name; }
    public int getRoundNumber() { return roundNumber; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public boolean isCompleted() { return isCompleted; }
    public Stage getNextStage() { return nextStage; }
    public List<Match> getMatches() { return Collections.unmodifiableList(matches); }
    public Tournament getTournament() { return tournament; }
    void setNextStage(Stage nextStage) { this.nextStage = nextStage; }
    void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    void setCompleted(boolean completed) { isCompleted = completed; }

    @Override
    public String toString() {
        return name;
    }
}