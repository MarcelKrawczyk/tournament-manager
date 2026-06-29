package esportTournamentManager.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Registration extends ObjectPlus {

    private final LocalDateTime registrationDate;
    private final List<Player> roster = new ArrayList<>();
    private final Tournament tournament;
    private final Team team;
    private boolean confirmed = true;
    Registration(Tournament tournament, Team team, List<Player> roster) {
        super();
        this.tournament = Objects.requireNonNull(tournament, "turniej jest wymagany");
        this.team = Objects.requireNonNull(team, "drużyna jest wymagana");
        this.roster.addAll(Objects.requireNonNull(roster, "skład zgłoszenia jest wymagany"));
        this.registrationDate = LocalDateTime.now();
    }

    Registration(int id, Tournament tournament, Team team, List<Player> roster, LocalDateTime registrationDate) {
        super(id);
        this.tournament = Objects.requireNonNull(tournament, "turniej jest wymagany");
        this.team = Objects.requireNonNull(team, "drużyna jest wymagana");
        this.roster.addAll(Objects.requireNonNull(roster, "skład zgłoszenia jest wymagany"));
        this.registrationDate = Objects.requireNonNull(registrationDate, "data zgłoszenia jest wymagana");
    }

    public void confirm() {
        confirmed = true;
    }

    public void reject() {
        confirmed = false;
    }

    public void replacePlayer(Player notReady, Player substitute) {
        int index = roster.indexOf(notReady);
        if (index < 0) {
            throw new IllegalArgumentException("Gracz " + notReady.getNickname() + " nie znajduje się w zgłoszonym rosterze");
        }
        if (!substitute.isReady()) {
            throw new IllegalStateException("Zastępca " + substitute.getNickname() + " ma status NotReady");
        }
        if (roster.contains(substitute)) {
            throw new IllegalStateException("Gracz " + substitute.getNickname() + " jest już w zgłoszonym rosterze");
        }
        roster.set(index, substitute);
    }
    public String getRegistrationCode() {
        return String.format("REG-%d-%05d", registrationDate.getYear(), getId());
    }

    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public List<Player> getRoster() { return Collections.unmodifiableList(roster); }
    public Tournament getTournament() { return tournament; }
    public Team getTeam() { return team; }
    public boolean isConfirmed() { return confirmed; }
}
