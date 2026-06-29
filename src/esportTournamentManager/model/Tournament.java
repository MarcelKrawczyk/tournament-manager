package esportTournamentManager.model;

import esportTournamentManager.model.enums.MatchFormat;
import esportTournamentManager.model.enums.TournamentStatus;
import esportTournamentManager.util.Validator;

import java.time.LocalDate;
import java.util.*;

public class Tournament extends ObjectPlus {

    private String name;
    private String game;
    private Double prizePool;
    private LocalDate startDate;
    private LocalDate endDate;
    private String location;
    private TournamentStatus status;
    private final Organizer organizer;
    private final Ruleset ruleset;
    private final List<Stage> stages = new ArrayList<>();
    private final List<Registration> registrations = new ArrayList<>();
    private LocalDate registrationDeadline;

    public Tournament(String name, String game, LocalDate startDate,
                      LocalDate registrationDeadline, Organizer organizer, Ruleset ruleset) {
        super();
        this.name = Validator.requiredText(name, "nazwa turnieju");
        this.game = Validator.requiredText(game, "gra");
        this.startDate = Objects.requireNonNull(startDate, "data startu jest wymagana");
        this.registrationDeadline = Objects.requireNonNull(registrationDeadline, "termin rejestracji jest wymagany");
        this.organizer = Objects.requireNonNull(organizer, "organizator jest wymagany");
        this.ruleset = Objects.requireNonNull(ruleset, "regulamin jest wymagany");
        this.status = TournamentStatus.UPCOMING;
    }

    public Tournament(int id, String name, String game, LocalDate startDate,
                      LocalDate registrationDeadline, Organizer organizer, Ruleset ruleset) {
        super(id);
        this.name = Validator.requiredText(name, "nazwa turnieju");
        this.game = Validator.requiredText(game, "gra");
        this.startDate = Objects.requireNonNull(startDate, "data startu jest wymagana");
        this.registrationDeadline = Objects.requireNonNull(registrationDeadline, "termin rejestracji jest wymagany");
        this.organizer = Objects.requireNonNull(organizer, "organizator jest wymagany");
        this.ruleset = Objects.requireNonNull(ruleset, "regulamin jest wymagany");
        this.status = TournamentStatus.UPCOMING;
    }

    public boolean isRegistrationOpen() {
        boolean beforeDeadline = registrationDeadline == null || !LocalDate.now().isAfter(registrationDeadline);
        return status == TournamentStatus.UPCOMING && beforeDeadline;
    }

    public boolean isTeamRegistered(Team team) {
        for (Registration r : registrations) {
            if (r.getTeam() == team) {
                return true;
            }
        }
        return false;
    }

    public Registration register(Team team, List<Player> finalRoster) {
        if (!isRegistrationOpen()) {
            throw new IllegalStateException("Turniej " + name + " już się rozpoczął lub rejestracja została zamknięta");
        }
        if (isTeamRegistered(team)) {
            throw new IllegalStateException("Drużyna " + team.getName() + " jest już zarejestrowana na ten turniej");
        }
        if (finalRoster.size() != ruleset.getRosterSize()) {
            throw new IllegalStateException("Zgłaszany skład liczy " + finalRoster.size() + " graczy, a regulamin wymaga dokładnie " + ruleset.getRosterSize());
        }
        for (Player player : finalRoster) {
            if (!player.isReady()) {
                throw new IllegalStateException("Gracz " + player.getNickname() + " ma status NotReady");
            }
            if (!team.getPlayers().contains(player)) {
                throw new IllegalStateException("Gracz " + player.getNickname() + " nie należy do drużyny " + team.getName());
            }
        }
        Registration registration = new Registration(this, team, finalRoster);
        registrations.add(registration);
        return registration;
    }

    public Registration register(Team team, Map<Player, Player> substitutions) {
        List<Player> finalRoster = new ArrayList<>(team.getActiveRoster());
        for (Map.Entry<Player, Player> entry : substitutions.entrySet()) {
            int index = finalRoster.indexOf(entry.getKey());
            if (index < 0) {
                throw new IllegalArgumentException("Zastępowany gracz " + entry.getKey().getNickname() + " nie jest w składzie aktywnym");
            }
            finalRoster.set(index, entry.getValue());
        }
        return register(team, finalRoster);
    }

    public void generateBracket() {
        List<Team> teams = new ArrayList<>(getRegisteredTeams());
        if (teams.size() < 2) {
            throw new IllegalStateException("Do wygenerowania drabinki potrzeba co najmniej 2 drużyn");
        }
        Collections.shuffle(teams);
        int rounds = (int) Math.ceil(Math.log(teams.size()) / Math.log(2));
        int slots = (int) Math.pow(2, rounds);
        while (teams.size() < slots) {
            teams.add(null);
        }

        Stage previous = null;
        for (int round = 1; round <= rounds; round++) {
            Stage stage = new Stage(this, stageName(round, rounds), round);
            stages.add(stage);
            if (previous != null) {
                previous.setNextStage(stage);
            }
            previous = stage;
        }

        int maxMaps = ruleset.getMatchFormat() == MatchFormat.BO5 ? 5 : ruleset.getMatchFormat() == MatchFormat.BO3 ? 3 : 1;
        Stage firstStage = stages.get(0);
        for (int i = 0; i < slots; i += 2) {
            Match match = firstStage.addMatch(teams.get(i), teams.get(i + 1), maxMaps);
            if (match.isBye()) {
                match.resolveBye();
            }
        }
    }
    private String stageName(int round, int totalRounds) {
        int remaining = totalRounds - round;
        return switch (remaining) {
            case 0 -> "Finał";
            case 1 -> "Półfinały";
            case 2 -> "Ćwierćfinały";
            default -> "Runda " + round;
        };
    }

    public List<Team> getRegisteredTeams() {
        List<Team> teams = new ArrayList<>();
        for (Registration r : registrations) {
            teams.add(r.getTeam());
        }
        return teams;
    }

    public boolean allStagesCompleted() {
        if (stages.isEmpty()) {
            return false;
        }
        for (Stage stage : stages) {
            if (!stage.isCompleted()) {
                return false;
            }
        }
        return true;
    }

    public void changeStatus(TournamentStatus newStatus) {
        if (status == TournamentStatus.UPCOMING && newStatus == TournamentStatus.ONGOING) {
            if (registrationDeadline != null && LocalDate.now().isBefore(registrationDeadline)) {
                throw new IllegalStateException("Nie można rozpocząć turnieju przed terminem zamknięcia rejestracji");
            }
            generateBracket();
        }
        if (status == TournamentStatus.ONGOING && newStatus == TournamentStatus.FINISHED && !allStagesCompleted()) {
            throw new IllegalStateException("Nie można zakończyć turnieju — nie wszystkie etapy są ukończone");
        }
        status = newStatus;
    }

    public String getName() { return name; }
    public String getGame() { return game; }
    public Double getPrizePool() { return prizePool; }
    public void setPrizePool(Double prizePool) { this.prizePool = prizePool; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public TournamentStatus getStatus() { return status; }
    public Organizer getOrganizer() { return organizer; }
    public Ruleset getRuleset() { return ruleset; }
    public List<Stage> getStages() { return Collections.unmodifiableList(stages); }
    public List<Registration> getRegistrations() { return Collections.unmodifiableList(registrations); }
    public LocalDate getRegistrationDeadline() { return registrationDeadline; }
    void setStatus(TournamentStatus status) { this.status = status; }
    void attachStage(Stage stage) { stages.add(stage); }
    void attachRegistration(Registration registration) { registrations.add(registration); }

    @Override
    public String toString() {
        return name;
    }
}