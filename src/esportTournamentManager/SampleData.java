package esportTournamentManager;

import esportTournamentManager.model.*;
import esportTournamentManager.model.enums.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class SampleData {

    private SampleData() {}

    public static Owner seed() {
        Owner owner = new Owner("kripp", "Maksym Krippa", "Ukraina");

        Team navi = owner.createTeam("NaVi Esports", Region.EU);
        Player s1mple = new Player("s1mple", "Ołeksandr Kostyliew", "Ukraina", PlayerRole.IGL, ReadyStatus.READY);
        Player b1t = new Player("b1t", "Walerij Wachowski", "Ukraina", PlayerRole.AWPER, ReadyStatus.READY);
        Player niko = new Player("niko", "Nikola Kovač", "BiH", PlayerRole.SUPPORT, ReadyStatus.NOT_READY);
        Player perfecto = new Player("perfecto", "Ilja Załutski", "Rosja", PlayerRole.LURKER, ReadyStatus.READY);
        Player electronic = new Player("electronic", "Denis Szarypow", "Rosja", PlayerRole.ENTRY, ReadyStatus.NOT_READY);
        Player flamez = new Player("flamez", "Adam Wolny", "Polska", PlayerRole.SUPPORT, ReadyStatus.READY);
        Player honor = new Player("HONOR", "Michał Borowski", "Polska", PlayerRole.SUPPORT, ReadyStatus.READY);
        Player almighty = new Player("almighty", "Jakub Nowak", "Polska", PlayerRole.ENTRY, ReadyStatus.READY);
        Player z4x = new Player("z4x", "Piotr Zieliński", "Polska", PlayerRole.LURKER, ReadyStatus.READY);
        for (Player p : List.of(s1mple, b1t, niko, perfecto, electronic, flamez, honor, almighty, z4x)) {
            navi.addPlayer(p);
        }
        navi.setActiveRoster(List.of(s1mple, b1t, niko, perfecto, electronic));
        navi.addCoach(new Coach("B1ad3", "Andrij Horodenski", "Ukraina", CoachSpecialization.TAKTYK));

        Team academy = owner.createTeam("NaVi Academy", Region.EU);
        Player[] academyPlayers = {
                new Player("kovu", "Ivan Petrov", "Bułgaria", PlayerRole.IGL, ReadyStatus.READY),
                new Player("drift", "Lukas Meyer", "Niemcy", PlayerRole.AWPER, ReadyStatus.READY),
                new Player("santo", "Marco Rossi", "Włochy", PlayerRole.SUPPORT, ReadyStatus.READY),
                new Player("rezo", "Tomas Dvořák", "Czechy", PlayerRole.ENTRY, ReadyStatus.READY),
                new Player("pixel", "Jan Kowalski", "Polska", PlayerRole.LURKER, ReadyStatus.READY)
        };
        for (Player p : academyPlayers) {
            academy.addPlayer(p);
        }
        academy.setActiveRoster(List.of(academyPlayers));

        Team youth = owner.createTeam("NaVi Youth", Region.EU);
        Player[] youthPlayers = {
                new Player("frost", "Oskar Lewandowski", "Polska", PlayerRole.IGL, ReadyStatus.READY),
                new Player("viper", "Kamil Mazur", "Polska", PlayerRole.AWPER, ReadyStatus.NOT_READY),
                new Player("ghost", "Eryk Wiśniewski", "Polska", PlayerRole.SUPPORT, ReadyStatus.READY),
                new Player("blaze", "Filip Wójcik", "Polska", PlayerRole.ENTRY, ReadyStatus.NOT_READY),
                new Player("storm", "Igor Kamiński", "Polska", PlayerRole.LURKER, ReadyStatus.READY)
        };
        for (Player p : youthPlayers) {
            youth.addPlayer(p);
        }
        Player youthReserve = new Player("echo", "Hubert Krawczyk", "Polska", PlayerRole.SUPPORT, ReadyStatus.NOT_READY);
        youth.addPlayer(youthReserve);
        youth.setActiveRoster(List.of(youthPlayers));

        Team legends = owner.createTeam("NaVi Legends", Region.EU);
        Player[] legendsPlayers = {
                new Player("zeus", "Daniił Tesłenko", "Ukraina", PlayerRole.IGL, ReadyStatus.READY),
                new Player("guardian", "Ladislav Kovács", "Słowacja", PlayerRole.AWPER, ReadyStatus.READY),
                new Player("edward", "Ioann Suchariew", "Ukraina", PlayerRole.SUPPORT, ReadyStatus.READY),
                new Player("seized", "Denis Kostin", "Rosja", PlayerRole.ENTRY, ReadyStatus.READY),
                new Player("flamie", "Jegor Wasiljew", "Rosja", PlayerRole.LURKER, ReadyStatus.READY),
                new Player("markeloff", "Jegor Markełow", "Ukraina", PlayerRole.AWPER, ReadyStatus.READY)
        };
        for (Player p : legendsPlayers) {
            legends.addPlayer(p);
        }
        legends.setActiveRoster(List.of(legendsPlayers));

        Organizer esl = new Organizer("ESL Gaming GmbH", "info@eslgaming.com", "https://eslgaming.com", "Niemcy");
        Organizer riot = new Organizer("Riot Games", "esports@riotgames.com", "https://riotgames.com", "USA");
        Organizer pgl = new Organizer("PGL Esports", "contact@pgl.ro", "https://pgl.ro", "Rumunia");
        Organizer valve = new Organizer("Valve Corporation", "esports@valvesoftware.com", null, "USA");
        Organizer blast = new Organizer("BLAST ApS", "hello@blast.tv", "https://blast.tv", "Dania");

        List<String> cs2Maps = List.of("Mirage", "Inferno", "Nuke", "Ancient", "Anubis", "Vertigo", "Dust2");
        Ruleset bo3 = new Ruleset(MatchFormat.BO3, cs2Maps, 2, true, 4, 5, 5);
        Ruleset bo5 = new Ruleset(MatchFormat.BO5, List.of("Ascent", "Bind", "Haven", "Split", "Lotus"), 1, true, 2, 3, 5);
        Ruleset bo3Dota = new Ruleset(MatchFormat.BO3, List.of("Summoner's Rift"), 0, false, 5, 10, 5);

        Tournament eslPro = esl.createTournament("ESL Pro League S22", "CS2", bo3,
                LocalDate.of(2027, 6, 15), LocalDate.of(2027, 6, 14));
        eslPro.setPrizePool(500_000.0);
        eslPro.setLocation("EU");

        Tournament vct = riot.createTournament("VCT EMEA Stage 2", "Valorant", bo5,
                LocalDate.of(2027, 6, 22), LocalDate.of(2027, 6, 20));
        vct.setPrizePool(200_000.0);
        vct.setLocation("EU/MENA");

        Tournament dreamLeague = esl.createTournament("DreamLeague S27", "Dota 2", bo3Dota,
                LocalDate.of(2027, 6, 19), LocalDate.of(2027, 6, 18));
        dreamLeague.setPrizePool(300_000.0);
        dreamLeague.setLocation("EU/CIS");

        Tournament blastOpen = blast.createTournament("BLAST Open Spring", "Valorant", bo5,
                LocalDate.of(2027, 7, 2), LocalDate.of(2027, 6, 30));
        blastOpen.setPrizePool(100_000.0);
        blastOpen.setLocation("NA");

        Owner rival = new Owner("ocelote", "Carlos Rodríguez", "Hiszpania");
        Team g2 = createFilledTeam(rival, "G2 Esports", Region.EU, "g2");
        Team faze = createFilledTeam(rival, "FaZe Clan", Region.NA, "faze");
        Team vitality = createFilledTeam(rival, "Team Vitality", Region.EU, "vit");
        Team spirit = createFilledTeam(rival, "Team Spirit", Region.EU, "spirit");

        Judge judge = new Judge("ref_anders", "Anders Blume");

        Tournament pglMajor = pgl.createTournament("PGL Bucharest Major", "CS2", bo3,
                LocalDate.of(2027, 6, 5), LocalDate.now());
        pglMajor.setPrizePool(1_250_000.0);
        pglMajor.setLocation("Global");
        registerTeams(pglMajor, g2, faze, vitality, spirit);
        pglMajor.changeStatus(TournamentStatus.ONGOING);
        pglMajor.getStages().get(0).getMatches().get(0).assignJudge(judge);

        Tournament iem = esl.createTournament("IEM Katowice 2027", "CS2", bo3,
                LocalDate.of(2027, 2, 1), LocalDate.now());
        iem.setPrizePool(1_000_000.0);
        iem.setLocation("Global");
        registerTeams(iem, g2, faze, vitality, spirit);
        iem.changeStatus(TournamentStatus.ONGOING);
        simulateAllStages(iem, judge);
        iem.changeStatus(TournamentStatus.FINISHED);
        iem.setEndDate(LocalDate.of(2027, 2, 9));

        return owner;
    }

    private static Team createFilledTeam(Owner owner, String name, Region region, String prefix) {
        Team team = owner.createTeam(name, region);
        PlayerRole[] roles = {PlayerRole.IGL, PlayerRole.AWPER, PlayerRole.SUPPORT, PlayerRole.ENTRY, PlayerRole.LURKER};
        Player[] roster = new Player[5];
        for (int i = 0; i < 5; i++) {
            roster[i] = new Player(prefix + "_p" + (i + 1), "Zawodnik " + (i + 1), "—", roles[i], ReadyStatus.READY);
            team.addPlayer(roster[i]);
        }
        team.setActiveRoster(List.of(roster));
        return team;
    }

    private static void registerTeams(Tournament tournament, Team... teams) {
        for (Team team : teams) {
            tournament.register(team, Map.of());
        }
    }

    private static void simulateAllStages(Tournament tournament, Judge judge) {
        Stage stage = tournament.getStages().get(0);
        while (stage != null) {
            int matchIndex = 0;
            for (Match match : stage.getMatches()) {
                if (!"Finished".equals(match.getScore().getStatus())) {
                    match.assignJudge(judge);
                    match.start();
                    judge.setMatchScore(match, matchIndex % 2 == 0 ? 2 : 1, matchIndex % 2 == 0 ? 1 : 2);
                    match.end();
                }
                matchIndex++;
            }
            stage.complete();
            if (stage.getNextStage() != null) {
                stage.generateNextStageMatches();
            }
            stage = stage.getNextStage();
        }
    }
}
