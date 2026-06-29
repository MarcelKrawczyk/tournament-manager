package esportTournamentManager.model;

import esportTournamentManager.model.enums.MatchFormat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Ruleset extends ObjectPlus {

    private MatchFormat matchFormat;
    private final List<String> mapPool = new ArrayList<>();
    private int mapBanCount;
    private boolean overtimeEnabled;
    private int maxPauses;
    private int pauseDuration;
    private int rosterSize;

    public Ruleset(MatchFormat matchFormat, List<String> mapPool, int mapBanCount, boolean overtimeEnabled, int maxPauses, int pauseDuration, int rosterSize) {
        super();
        init(matchFormat, mapPool, mapBanCount, overtimeEnabled, maxPauses, pauseDuration, rosterSize);
    }
    public Ruleset(int id, MatchFormat matchFormat, List<String> mapPool, int mapBanCount, boolean overtimeEnabled, int maxPauses, int pauseDuration, int rosterSize) {
        super(id);
        init(matchFormat, mapPool, mapBanCount, overtimeEnabled, maxPauses, pauseDuration, rosterSize);
    }

    private void init(MatchFormat matchFormat, List<String> mapPool, int mapBanCount, boolean overtimeEnabled, int maxPauses, int pauseDuration, int rosterSize) {
        if (mapPool == null || mapPool.isEmpty()) {
            throw new IllegalArgumentException("Pula map musi zawierać co najmniej jedną mapę");
        }
        this.matchFormat = Objects.requireNonNull(matchFormat, "format meczu jest wymagany");
        this.mapPool.addAll(mapPool);
        this.mapBanCount = mapBanCount;
        this.overtimeEnabled = overtimeEnabled;
        this.maxPauses = maxPauses;
        this.pauseDuration = pauseDuration;
        this.rosterSize = rosterSize;
    }

    public MatchFormat getMatchFormat() { return matchFormat; }
    public List<String> getMapPool() { return Collections.unmodifiableList(mapPool); }
    public int getMapBanCount() { return mapBanCount; }
    public boolean isOvertimeEnabled() { return overtimeEnabled; }
    public int getMaxPauses() { return maxPauses; }
    public int getPauseDuration() { return pauseDuration; }
    public int getRosterSize() { return rosterSize; }
}
