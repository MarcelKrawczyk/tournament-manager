package esportTournamentManager.model;

import esportTournamentManager.model.enums.PlayerRole;
import esportTournamentManager.model.enums.ReadyStatus;

import java.util.Objects;

public class Player extends ClubMember {

    private PlayerRole gameRole;
    private String stats;
    private ReadyStatus status;
    private Team team;

    public Player(String nickname, String realName, String country, PlayerRole gameRole, ReadyStatus status) {
        super(nickname, realName, country);
        this.gameRole = Objects.requireNonNull(gameRole, "rola gracza jest wymagana");
        this.status = Objects.requireNonNull(status, "status gracza jest wymagany");
    }

    public Player(int id, String nickname, String realName, String country, PlayerRole gameRole, ReadyStatus status) {
        super(id, nickname, realName, country);
        this.gameRole = Objects.requireNonNull(gameRole, "rola gracza jest wymagana");
        this.status = Objects.requireNonNull(status, "status gracza jest wymagany");
    }
    public void toggleStatus() {
        status = (status == ReadyStatus.READY) ? ReadyStatus.NOT_READY : ReadyStatus.READY;
    }

    public boolean isReady() {
        return status == ReadyStatus.READY;
    }
    @Override
    public String getMemberDescription() {
        return getNickname() + " (" + gameRole.getDisplayName() + ")";
    }

    public PlayerRole getGameRole() { return gameRole; }
    public void setGameRole(PlayerRole gameRole) { this.gameRole = Objects.requireNonNull(gameRole, "rola gracza jest wymagana"); }

    public String getStats() { return stats; }
    public void setStats(String stats) { this.stats = stats; }

    public ReadyStatus getStatus() { return status; }
    public void setStatus(ReadyStatus status) { this.status = Objects.requireNonNull(status, "status gracza jest wymagany"); }

    public Team getTeam() { return team; }

    void setTeam(Team team) { this.team = team; }
}
