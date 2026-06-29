package esportTournamentManager.persistence;

import esportTournamentManager.model.*;
import esportTournamentManager.model.enums.*;
import esportTournamentManager.util.Json;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Storage {

    private static final Path EXTENT_FILE = Path.of("extent.json");
    private static final int MAX_BACKUPS = 3;

    private Storage() {}

    public static boolean extentFileExists() {
        return Files.exists(EXTENT_FILE);
    }

    public static void save() {
        Map<String, Object> root = new LinkedHashMap<>();

        List<Object> organizers = new ArrayList<>();
        for (Organizer o : ObjectPlus.getExtent(Organizer.class)) {
            organizers.add(organizerToMap(o));
        }
        root.put("organizers", organizers);

        List<Object> rulesets = new ArrayList<>();
        for (Ruleset r : ObjectPlus.getExtent(Ruleset.class)) {
            rulesets.add(rulesetToMap(r));
        }
        root.put("rulesets", rulesets);

        List<Object> judges = new ArrayList<>();
        for (Judge j : ObjectPlus.getExtent(Judge.class)) {
            judges.add(judgeToMap(j));
        }
        root.put("judges", judges);

        List<Object> owners = new ArrayList<>();
        for (Owner o : ObjectPlus.getExtent(Owner.class)) {
            owners.add(ownerToMap(o));
        }
        root.put("owners", owners);

        List<Object> players = new ArrayList<>();
        for (Player p : ObjectPlus.getExtent(Player.class)) {
            players.add(playerToMap(p));
        }
        root.put("players", players);

        List<Object> coaches = new ArrayList<>();
        for (Coach c : ObjectPlus.getExtent(Coach.class)) {
            coaches.add(coachToMap(c));
        }
        root.put("coaches", coaches);

        List<Object> teams = new ArrayList<>();
        for (Team t : ObjectPlus.getExtent(Team.class)) {
            teams.add(teamToMap(t));
        }
        root.put("teams", teams);

        List<Object> tournaments = new ArrayList<>();
        for (Tournament t : ObjectPlus.getExtent(Tournament.class)) {
            tournaments.add(tournamentToMap(t));
        }
        root.put("tournaments", tournaments);

        List<Object> registrations = new ArrayList<>();
        for (Registration reg : ObjectPlus.getExtent(Registration.class)) {
            registrations.add(registrationToMap(reg));
        }
        root.put("registrations", registrations);

        List<Object> stages = new ArrayList<>();
        for (Stage s : ObjectPlus.getExtent(Stage.class)) {
            stages.add(stageToMap(s));
        }
        root.put("stages", stages);

        List<Object> matches = new ArrayList<>();
        for (Match mt : ObjectPlus.getExtent(Match.class)) {
            matches.add(matchToMap(mt));
        }
        root.put("matches", matches);

        try {
            Path temp = EXTENT_FILE.resolveSibling(EXTENT_FILE.getFileName() + ".tmp");
            Files.writeString(temp, Json.write(root));
            rotateBackups();
            Files.move(temp, EXTENT_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new RuntimeException("Nie udało się zapisać pliku ekstensji: " + e.getMessage(), e);
        }
    }

    private static void rotateBackups() throws IOException {
        if (!Files.exists(EXTENT_FILE)) {
            return;
        }
        Path oldest = backupPath(MAX_BACKUPS);
        Files.deleteIfExists(oldest);
        for (int i = MAX_BACKUPS - 1; i >= 1; i--) {
            Path from = backupPath(i);
            if (Files.exists(from)) {
                Files.move(from, backupPath(i + 1), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        Files.copy(EXTENT_FILE, backupPath(1), StandardCopyOption.REPLACE_EXISTING);
    }

    private static Path backupPath(int index) {
        return EXTENT_FILE.resolveSibling("extent.bak" + index + ".json");
    }

    private static Map<String, Object> organizerToMap(Organizer o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getId());
        m.put("name", o.getName());
        m.put("email", o.getEmail());
        m.put("website", o.getWebsite());
        m.put("country", o.getCountry());
        return m;
    }

    private static Map<String, Object> rulesetToMap(Ruleset r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("matchFormat", r.getMatchFormat().name());
        m.put("mapPool", r.getMapPool());
        m.put("mapBanCount", r.getMapBanCount());
        m.put("overtimeEnabled", r.isOvertimeEnabled());
        m.put("maxPauses", r.getMaxPauses());
        m.put("pauseDuration", r.getPauseDuration());
        m.put("rosterSize", r.getRosterSize());
        return m;
    }

    private static Map<String, Object> judgeToMap(Judge j) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", j.getId());
        m.put("nickname", j.getNickname());
        m.put("realName", j.getRealName());
        return m;
    }

    private static Map<String, Object> ownerToMap(Owner o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getId());
        m.put("nickname", o.getNickname());
        m.put("realName", o.getRealName());
        m.put("country", o.getCountry());
        return m;
    }

    private static Map<String, Object> playerToMap(Player p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("nickname", p.getNickname());
        m.put("realName", p.getRealName());
        m.put("country", p.getCountry());
        m.put("gameRole", p.getGameRole().name());
        m.put("stats", p.getStats());
        m.put("status", p.getStatus().name());
        return m;
    }

    private static Map<String, Object> coachToMap(Coach c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("nickname", c.getNickname());
        m.put("realName", c.getRealName());
        m.put("country", c.getCountry());
        m.put("specialization", c.getSpecialization().name());
        return m;
    }

    private static Map<String, Object> teamToMap(Team t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("name", t.getName());
        m.put("region", t.getRegion().name());
        m.put("logoUrl", t.getLogoUrl());
        m.put("ownerId", t.getOwner().getId());
        m.put("playerIds", ids(t.getPlayers()));
        m.put("coachIds", ids(t.getCoaches()));
        m.put("activeRosterIds", ids(t.getActiveRoster()));
        return m;
    }

    private static Map<String, Object> tournamentToMap(Tournament t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("name", t.getName());
        m.put("game", t.getGame());
        m.put("prizePool", t.getPrizePool());
        m.put("startDate", dateToString(t.getStartDate()));
        m.put("endDate", dateToString(t.getEndDate()));
        m.put("location", t.getLocation());
        m.put("status", t.getStatus().name());
        m.put("organizerId", t.getOrganizer().getId());
        m.put("rulesetId", t.getRuleset().getId());
        m.put("registrationDeadline", dateToString(t.getRegistrationDeadline()));
        return m;
    }

    private static Map<String, Object> registrationToMap(Registration r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("tournamentId", r.getTournament().getId());
        m.put("teamId", r.getTeam().getId());
        m.put("rosterIds", ids(r.getRoster()));
        m.put("registrationDate", r.getRegistrationDate().toString());
        m.put("confirmed", r.isConfirmed());
        return m;
    }

    private static Map<String, Object> stageToMap(Stage s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.getId());
        m.put("tournamentId", s.getTournament().getId());
        m.put("name", s.getName());
        m.put("roundNumber", s.getRoundNumber());
        m.put("startDate", dateToString(s.getStartDate()));
        m.put("endDate", dateToString(s.getEndDate()));
        m.put("completed", s.isCompleted());
        m.put("nextStageId", s.getNextStage() != null ? s.getNextStage().getId() : null);
        return m;
    }

    private static Map<String, Object> matchToMap(Match m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", m.getId());
        map.put("stageId", m.getStage().getId());
        map.put("teamAId", m.getTeamA() != null ? m.getTeamA().getId() : null);
        map.put("teamBId", m.getTeamB() != null ? m.getTeamB().getId() : null);
        map.put("maxMaps", m.getMaxMaps());
        map.put("startTime", m.getStartTime() != null ? m.getStartTime().toString() : null);
        map.put("endTime", m.getEndTime() != null ? m.getEndTime().toString() : null);
        map.put("judgeId", m.getJudge() != null ? m.getJudge().getId() : null);
        map.put("teamAScore", m.getScore().getTeamAScore());
        map.put("teamBScore", m.getScore().getTeamBScore());
        return map;
    }

    private static List<Integer> ids(List<? extends ObjectPlus> objects) {
        List<Integer> result = new ArrayList<>();
        for (ObjectPlus o : objects) {
            result.add(o.getId());
        }
        return result;
    }

    private static String dateToString(LocalDate date) {
        return date != null ? date.toString() : null;
    }

    @SuppressWarnings("unchecked")
    public static void load() {
        String content;
        try {
            content = Files.readString(EXTENT_FILE);
        } catch (IOException e) {
            throw new RuntimeException("Nie udało się odczytać pliku ekstensji: " + e.getMessage(), e);
        }
        Map<String, Object> root = (Map<String, Object>) Json.parse(content);
        ObjectPlus.clearAllExtents();

        Map<Integer, Organizer> organizers = new HashMap<>();
        for (Object item : list(root, "organizers")) {
            Map<String, Object> m = (Map<String, Object>) item;
            Organizer o = new Organizer(intOf(m, "id"), str(m, "name"), str(m, "email"), str(m, "website"), str(m, "country"));
            organizers.put(o.getId(), o);
        }

        Map<Integer, Ruleset> rulesets = new HashMap<>();
        for (Object item : list(root, "rulesets")) {
            Map<String, Object> m = (Map<String, Object>) item;
            // odtwarzam listę map z zapisanych napisów
            List<String> mapPool = new ArrayList<>();
            for (Object map : (List<Object>) m.get("mapPool")) {
                mapPool.add(map.toString());
            }
            Ruleset r = new Ruleset(intOf(m, "id"), MatchFormat.valueOf(str(m, "matchFormat")), mapPool,
                    intOf(m, "mapBanCount"), (Boolean) m.get("overtimeEnabled"),
                    intOf(m, "maxPauses"), intOf(m, "pauseDuration"), intOf(m, "rosterSize"));
            rulesets.put(r.getId(), r);
        }

        Map<Integer, Judge> judges = new HashMap<>();
        for (Object item : list(root, "judges")) {
            Map<String, Object> m = (Map<String, Object>) item;
            Judge j = new Judge(intOf(m, "id"), str(m, "nickname"), str(m, "realName"));
            judges.put(j.getId(), j);
        }

        Map<Integer, Owner> owners = new HashMap<>();
        for (Object item : list(root, "owners")) {
            Map<String, Object> m = (Map<String, Object>) item;
            Owner o = new Owner(intOf(m, "id"), str(m, "nickname"), str(m, "realName"), str(m, "country"));
            owners.put(o.getId(), o);
        }

        Map<Integer, Player> players = new HashMap<>();
        for (Object item : list(root, "players")) {
            Map<String, Object> m = (Map<String, Object>) item;
            Player p = new Player(intOf(m, "id"), str(m, "nickname"), str(m, "realName"), str(m, "country"),
                    PlayerRole.valueOf(str(m, "gameRole")), ReadyStatus.valueOf(str(m, "status")));
            p.setStats(str(m, "stats"));
            players.put(p.getId(), p);
        }

        Map<Integer, Coach> coaches = new HashMap<>();
        for (Object item : list(root, "coaches")) {
            Map<String, Object> m = (Map<String, Object>) item;
            Coach c = new Coach(intOf(m, "id"), str(m, "nickname"), str(m, "realName"), str(m, "country"),
                    CoachSpecialization.valueOf(str(m, "specialization")));
            coaches.put(c.getId(), c);
        }

        Map<Integer, Team> teams = new HashMap<>();
        for (Object item : list(root, "teams")) {
            Map<String, Object> m = (Map<String, Object>) item;
            Team t = new Team(intOf(m, "id"), str(m, "name"), Region.valueOf(str(m, "region")),
                    owners.get(intOf(m, "ownerId")));
            t.setLogoUrl(str(m, "logoUrl"));
            for (Integer pid : intList(m, "playerIds")) {
                t.addPlayer(players.get(pid));
            }
            for (Integer cid : intList(m, "coachIds")) {
                t.addCoach(coaches.get(cid));
            }
            List<Player> roster = new ArrayList<>();
            for (Integer pid : intList(m, "activeRosterIds")) {
                roster.add(players.get(pid));
            }
            t.setActiveRoster(roster);
            teams.put(t.getId(), t);
        }

        Map<Integer, Tournament> tournaments = new HashMap<>();
        for (Object item : list(root, "tournaments")) {
            Map<String, Object> m = (Map<String, Object>) item;
            Tournament t = new Tournament(intOf(m, "id"), str(m, "name"), str(m, "game"),
                    dateOf(m, "startDate"), dateOf(m, "registrationDeadline"),
                    organizers.get(intOf(m, "organizerId")), rulesets.get(intOf(m, "rulesetId")));
            Object prize = m.get("prizePool");
            if (prize != null) {
                t.setPrizePool(((Number) prize).doubleValue());
            }
            t.setEndDate(dateOf(m, "endDate"));
            t.setLocation(str(m, "location"));
            Restorer.setTournamentStatus(t, TournamentStatus.valueOf(str(m, "status")));
            tournaments.put(t.getId(), t);
        }

        for (Object item : list(root, "registrations")) {
            Map<String, Object> m = (Map<String, Object>) item;
            List<Player> roster = new ArrayList<>();
            for (Integer pid : intList(m, "rosterIds")) {
                roster.add(players.get(pid));
            }
            Restorer.restoreRegistration(intOf(m, "id"), tournaments.get(intOf(m, "tournamentId")),
                    teams.get(intOf(m, "teamId")), roster, LocalDateTime.parse(str(m, "registrationDate")), (Boolean) m.get("confirmed"));
        }

        Map<Integer, Stage> stages = new HashMap<>();
        Map<Integer, Integer> nextStageLinks = new HashMap<>();
        for (Object item : list(root, "stages")) {
            Map<String, Object> m = (Map<String, Object>) item;
            Stage s = Restorer.restoreStage(intOf(m, "id"), tournaments.get(intOf(m, "tournamentId")),
                    str(m, "name"), intOf(m, "roundNumber"),
                    dateOf(m, "startDate"), dateOf(m, "endDate"), (Boolean) m.get("completed"));
            stages.put(s.getId(), s);
            if (m.get("nextStageId") != null) {
                nextStageLinks.put(s.getId(), intOf(m, "nextStageId"));
            }
        }
        nextStageLinks.forEach((from, to) -> Restorer.linkNextStage(stages.get(from), stages.get(to)));

        for (Object item : list(root, "matches")) {
            Map<String, Object> m = (Map<String, Object>) item;
            Team teamA = m.get("teamAId") != null ? teams.get(intOf(m, "teamAId")) : null;
            Team teamB = m.get("teamBId") != null ? teams.get(intOf(m, "teamBId")) : null;
            Judge judge = m.get("judgeId") != null ? judges.get(intOf(m, "judgeId")) : null;
            LocalDateTime start = m.get("startTime") != null ? LocalDateTime.parse(str(m, "startTime")) : null;
            LocalDateTime end = m.get("endTime") != null ? LocalDateTime.parse(str(m, "endTime")) : null;
            Restorer.restoreMatch(intOf(m, "id"), stages.get(intOf(m, "stageId")), teamA, teamB, intOf(m, "maxMaps"), start, end, judge, intOf(m, "teamAScore"), intOf(m, "teamBScore"));
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Object> list(Map<String, Object> root, String key) {
        Object value = root.get(key);
        return value != null ? (List<Object>) value : List.of();
    }

    private static String str(Map<String, Object> m, String key) {
        Object value = m.get(key);
        return value != null ? value.toString() : null;
    }
    private static int intOf(Map<String, Object> m, String key) {
        return ((Number) m.get(key)).intValue();
    }

    @SuppressWarnings("unchecked")
    private static List<Integer> intList(Map<String, Object> m, String key) {
        List<Integer> result = new ArrayList<>();
        for (Object o : (List<Object>) m.get(key)) {
            result.add(((Number) o).intValue());
        }
        return result;
    }

    private static LocalDate dateOf(Map<String, Object> m, String key) {
        String value = str(m, key);
        return value != null ? LocalDate.parse(value) : null;
    }
}