package esportTournamentManager.model.enums;

public enum PlayerRole {
    IGL("IGL"),
    AWPER("AWPER"),
    SUPPORT("Support"),
    ENTRY("Entry Fragger"),
    LURKER("Lurker"),
    OTHER("Other");

    private final String displayName;

    PlayerRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
