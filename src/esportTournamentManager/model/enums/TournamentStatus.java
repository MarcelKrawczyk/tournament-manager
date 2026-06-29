package esportTournamentManager.model.enums;

public enum TournamentStatus {
    UPCOMING("Upcoming"),
    ONGOING("Ongoing"),
    FINISHED("Finished");

    private final String displayName;
    TournamentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
