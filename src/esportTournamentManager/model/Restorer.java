package esportTournamentManager.model;

import esportTournamentManager.model.enums.TournamentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class Restorer {

    private Restorer() {}

    public static void setTournamentStatus(Tournament tournament, TournamentStatus status) {
        tournament.setStatus(status);
    }
    public static Registration restoreRegistration(int id, Tournament tournament, Team team,
                                                   List<Player> roster, LocalDateTime date, boolean confirmed) {
        Registration registration = new Registration(id, tournament, team, roster, date);
        if (!confirmed) {
            registration.reject();
        }
        tournament.attachRegistration(registration);
        return registration;
    }
    public static Stage restoreStage(int id, Tournament tournament, String name, int roundNumber,
                                     LocalDate startDate, LocalDate endDate, boolean completed) {
        Stage stage = new Stage(id, tournament, name, roundNumber);
        stage.setStartDate(startDate);
        stage.setEndDate(endDate);
        stage.setCompleted(completed);
        tournament.attachStage(stage);
        return stage;
    }

    public static void linkNextStage(Stage stage, Stage next) {
        stage.setNextStage(next);
    }

    public static Match restoreMatch(int id, Stage stage, Team teamA, Team teamB, int maxMaps, LocalDateTime startTime, LocalDateTime endTime, Judge judge, int teamAScore, int teamBScore) {
        Match match = stage.restoreMatch(id, teamA, teamB, maxMaps);
        match.setStartTime(startTime);
        match.setEndTime(endTime);
        if (judge != null) {
            match.assignJudge(judge);
        }
        match.getScore().update(teamAScore, teamBScore);
        return match;
    }
}
