package esportTournamentManager.model;

import esportTournamentManager.model.enums.Region;
import esportTournamentManager.util.Validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Team extends ObjectPlus {

    private String name;
    private Region region;
    private String logoUrl;
    private final List<Player> players = new ArrayList<>();
    private final List<Coach> coaches = new ArrayList<>();
    private final List<Player> activeRoster = new ArrayList<>();
    private final Owner owner;

    public Team(String name, Region region, Owner owner) {
        super();
        this.owner = Objects.requireNonNull(owner, "właściciel jest wymagany");
        this.name = Validator.requiredText(name, "nazwa drużyny");
        this.region = Objects.requireNonNull(region, "region jest wymagany");
        owner.attachTeam(this);
    }

    public Team(int id, String name, Region region, Owner owner) {
        super(id);
        this.owner = Objects.requireNonNull(owner, "właściciel jest wymagany");
        this.name = Validator.requiredText(name, "nazwa drużyny");
        this.region = Objects.requireNonNull(region, "region jest wymagany");
        owner.attachTeam(this);
    }
    public void addPlayer(Player player) {
        if (player == null || players.contains(player)) {
            return;
        }
        if (player.getTeam() != null) {
            throw new IllegalStateException("Gracz " + player.getNickname() + " należy już do drużyny " + player.getTeam().getName());
        }
        players.add(player);
        player.setTeam(this);
    }

    public void removePlayer(Player player) {
        if (players.remove(player)) {
            activeRoster.remove(player);
            player.setTeam(null);
        }
    }

    public void addCoach(Coach coach) {
        if (coach == null || coaches.contains(coach)) {
            return;
        }
        if (coach.getTeam() != null) {
            throw new IllegalStateException("Trener " + coach.getNickname() + " należy już do drużyny " + coach.getTeam().getName());
        }
        coaches.add(coach);
        coach.setTeam(this);
    }
    public void setActiveRoster(List<Player> roster) {
        for (Player player : roster) {
            if (!players.contains(player)) {
                throw new IllegalArgumentException("Gracz " + player.getNickname() + " nie należy do drużyny " + name);
            }
        }
        activeRoster.clear();
        activeRoster.addAll(roster);
    }
    public List<Player> getReservePlayers() {
        List<Player> reserves = new ArrayList<>(players);
        reserves.removeAll(activeRoster);
        return reserves;
    }

    public List<Player> getReadyReservePlayers() {
        List<Player> ready = new ArrayList<>();
        for (Player p : getReservePlayers()) {
            if (p.isReady()) {
                ready.add(p);
            }
        }
        return ready;
    }
    public String getName() { return name; }
    public void setName(String name) { this.name = Validator.requiredText(name, "nazwa drużyny"); }
    public void setRegion(Region region) { this.region = Objects.requireNonNull(region, "region jest wymagany"); }
    public Region getRegion() { return region; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }

    public List<Player> getPlayers() { return Collections.unmodifiableList(players); }
    public List<Coach> getCoaches() { return Collections.unmodifiableList(coaches); }
    public List<Player> getActiveRoster() { return Collections.unmodifiableList(activeRoster); }
    public Owner getOwner() { return owner; }

    @Override
    public String toString() {
        return name;
    }
}