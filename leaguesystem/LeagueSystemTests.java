package leaguesystem;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LeagueSystemTests {
    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        System.out.println("Running LeagueSystemTests...\n");

        testRoundRobinFixtureCount();
        testTiebreakers();
        testPlayoffSeriesAggregateAndPenalties();
        testPromotionRelegationCounts();
        testLeagueConfigLoadingPreset();
        testAdditionalFormats();

        System.out.printf("%n========================================%n");
        System.out.printf("Test Results: %d passed, %d failed%n", testsPassed, testsFailed);
        System.out.printf("========================================%n");

        if (testsFailed > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(boolean condition, String testName) {
        if (condition) {
            System.out.println("  [PASS] " + testName);
            testsPassed++;
        } else {
            System.err.println("  [FAIL] " + testName);
            testsFailed++;
        }
    }

    private static void assertEquals(Object expected, Object actual, String testName) {
        if (expected == null && actual == null || (expected != null && expected.equals(actual))) {
            System.out.println("  [PASS] " + testName);
            testsPassed++;
        } else {
            System.err.printf("  [FAIL] %s: Expected [%s] but got [%s]%n", testName, expected, actual);
            testsFailed++;
        }
    }

    private static void testRoundRobinFixtureCount() {
        System.out.println("1. Testing RoundRobinFormat fixture count...");

        // 4 teams
        List<Team> teams4 = List.of(
                new Team("T1", "Team 1", "R", 1),
                new Team("T2", "Team 2", "R", 1),
                new Team("T3", "Team 3", "R", 1),
                new Team("T4", "Team 4", "R", 1)
        );

        RoundRobinFormat singleRR = new RoundRobinFormat(false);
        List<Fixture> singleFixtures = singleRR.generateFixtures(teams4);
        int singleMatchCount = singleFixtures.stream().mapToInt(f -> f.matches().size()).sum();

        // In standard single round-robin with n teams:
        // Fixtures (rounds) = n - 1 = 3
        // Total matches = n * (n - 1) / 2 = 6
        assertEquals(3, singleFixtures.size(), "Single round-robin 4 teams: 3 rounds");
        assertEquals(6, singleMatchCount, "Single round-robin 4 teams: 6 matches (n*(n-1)/2)");

        RoundRobinFormat doubleRR = new RoundRobinFormat(true);
        List<Fixture> doubleFixtures = doubleRR.generateFixtures(teams4);
        int doubleMatchCount = doubleFixtures.stream().mapToInt(f -> f.matches().size()).sum();

        // In double round-robin with n teams:
        // Fixtures (rounds) = 2 * (n - 1) = 6
        // Total matches = n * (n - 1) = 12 (double the single round count)
        assertEquals(6, doubleFixtures.size(), "Double round-robin 4 teams: 6 rounds");
        assertEquals(12, doubleMatchCount, "Double round-robin 4 teams: 12 matches (n*(n-1), double of single)");

        // 6 teams
        List<Team> teams6 = List.of(
                new Team("T1", "Team 1", "R", 1),
                new Team("T2", "Team 2", "R", 1),
                new Team("T3", "Team 3", "R", 1),
                new Team("T4", "Team 4", "R", 1),
                new Team("T5", "Team 5", "R", 1),
                new Team("T6", "Team 6", "R", 1)
        );
        List<Fixture> single6 = singleRR.generateFixtures(teams6);
        int single6Matches = single6.stream().mapToInt(f -> f.matches().size()).sum();
        assertEquals(15, single6Matches, "Single round-robin 6 teams: 15 matches (6*5/2)");

        List<Fixture> double6 = doubleRR.generateFixtures(teams6);
        int double6Matches = double6.stream().mapToInt(f -> f.matches().size()).sum();
        assertEquals(30, double6Matches, "Double round-robin 6 teams: 30 matches (6*5, double of single)");
    }

    private static void testTiebreakers() {
        System.out.println("\n2. Testing each Tiebreaker...");

        Team a = new Team("A", "Team A", "R", 1);
        Team b = new Team("B", "Team B", "R", 1);

        // --- GoalDifferenceTiebreaker ---
        GoalDifferenceTiebreaker gdTb = new GoalDifferenceTiebreaker();
        a.setGoalsFor(10);
        a.setGoalsAgainst(4); // GD = +6
        b.setGoalsFor(8);
        b.setGoalsAgainst(5); // GD = +3

        assertTrue(gdTb.compare(a, b, List.of()) < 0, "GoalDifferenceTiebreaker: A (+6) ranks higher than B (+3)");
        assertTrue(gdTb.compare(b, a, List.of()) > 0, "GoalDifferenceTiebreaker: B (+3) ranks lower than A (+6)");

        // Equal GD
        b.setGoalsFor(9);
        b.setGoalsAgainst(3); // GD = +6
        assertEquals(0, gdTb.compare(a, b, List.of()), "GoalDifferenceTiebreaker: equal GD returns 0");

        // --- GoalsScoredTiebreaker ---
        GoalsScoredTiebreaker gsTb = new GoalsScoredTiebreaker();
        a.setGoalsFor(12);
        b.setGoalsFor(9);
        assertTrue(gsTb.compare(a, b, List.of()) < 0, "GoalsScoredTiebreaker: A (12 GF) ranks higher than B (9 GF)");
        assertTrue(gsTb.compare(b, a, List.of()) > 0, "GoalsScoredTiebreaker: B (9 GF) ranks lower than A (12 GF)");
        b.setGoalsFor(12);
        assertEquals(0, gsTb.compare(a, b, List.of()), "GoalsScoredTiebreaker: equal GF returns 0");

        // --- HeadToHeadTiebreaker ---
        HeadToHeadTiebreaker h2hTb = new HeadToHeadTiebreaker();
        Match m1 = new Match(a, b, 2, 1, 1, Stage.LEAGUE, true); // A beats B 2-1
        Match m2 = new Match(b, a, 1, 1, 2, Stage.LEAGUE, true); // B draws with A 1-1
        List<Match> h2hMatches = List.of(m1, m2);

        // A has 4 pts H2H (1W 1D), B has 1 pt H2H (1D 1L)
        assertTrue(h2hTb.compare(a, b, h2hMatches) < 0, "HeadToHeadTiebreaker: A (4 pts) ranks higher than B (1 pt)");
        assertTrue(h2hTb.compare(b, a, h2hMatches) > 0, "HeadToHeadTiebreaker: B ranks lower than A");

        // Tied H2H points, tested by GD
        Match m3 = new Match(a, b, 1, 0, 1, Stage.LEAGUE, true);
        Match m4 = new Match(b, a, 3, 0, 2, Stage.LEAGUE, true);
        // Each won 1 match (3 pts each). Aggregate goals: B scored 3, A scored 1. B has better H2H GD.
        assertTrue(h2hTb.compare(b, a, List.of(m3, m4)) < 0, "HeadToHeadTiebreaker: B (GD +2) ranks higher than A (GD -2)");
    }

    private static void testPlayoffSeriesAggregateAndPenalties() {
        System.out.println("\n3. Testing PlayoffSeries aggregate and penalty handling...");

        Team teamA = new Team("A", "Team A", "R", 1);
        Team teamB = new Team("B", "Team B", "R", 1);

        // Case 1: Decided on aggregate (2 legs)
        FixedMatchSimulator simAgg = new FixedMatchSimulator()
                .setScore(teamA, teamB, 2, 0)  // Leg 1: Team A 2 - 0 Team B
                .setScore(teamB, teamA, 1, 1); // Leg 2: Team B 1 - 1 Team A
        PlayoffSeries seriesAgg = new PlayoffSeries(2, teamA, teamB, simAgg);
        Team winnerAgg = seriesAgg.play();

        assertEquals(teamA, winnerAgg, "PlayoffSeries aggregate: Team A wins 3-1 aggregate");
        assertEquals(3, seriesAgg.getAggA(), "Team A aggregate is 3");
        assertEquals(1, seriesAgg.getAggB(), "Team B aggregate is 1");
        assertTrue(!seriesAgg.isPenaltiesPlayed(), "No penalties required when aggregate differs");

        // Case 2: Aggregate tied, extra time tied, decided on penalties
        FixedMatchSimulator simPen = new FixedMatchSimulator()
                .setScore(teamA, teamB, 1, 0)  // Leg 1: A 1 - 0 B
                .setScore(teamB, teamA, 1, 0); // Leg 2: B 1 - 0 A
        PlayoffSeries seriesPen = new PlayoffSeries(2, teamA, teamB, simPen);
        // Deterministic penalty decider: Team B wins
        seriesPen.setCustomPenaltyDecider((t1, t2) -> t2);
        Team winnerPen = seriesPen.play();

        assertEquals(teamB, winnerPen, "PlayoffSeries penalties: Team B wins penalty shootout");
        assertTrue(seriesPen.isExtraTimePlayed(), "Extra time played when aggregate tied");
        assertTrue(seriesPen.isPenaltiesPlayed(), "Penalties played when still tied");

        // Case 3: Single leg playoff series
        FixedMatchSimulator simSingle = new FixedMatchSimulator(3, 1);
        PlayoffSeries seriesSingle = new PlayoffSeries(1, teamA, teamB, simSingle);
        Team winnerSingle = seriesSingle.play();
        assertEquals(teamA, winnerSingle, "PlayoffSeries 1-leg: Team A wins 3-1");
    }

    private static void testPromotionRelegationCounts() {
        System.out.println("\n4. Testing PromotionRelegation counts...");

        Tier t1 = new Tier(1, new ArrayList<>(), 0, 0, 2, 1);
        Tier t2 = new Tier(2, new ArrayList<>(), 2, 1, 0, 0);

        List<Team> tier1Teams = List.of(
                new Team("T1_1", "T1 First", "R", 1),
                new Team("T1_2", "T1 Second", "R", 1),
                new Team("T1_3", "T1 Third", "R", 1),
                new Team("T1_4", "T1 Fourth", "R", 1)
        );
        // Assign points so ranking is fixed
        tier1Teams.get(0).setPoints(30);
        tier1Teams.get(1).setPoints(20);
        tier1Teams.get(2).setPoints(10); // Playoff relegation spot (3rd out of 4)
        tier1Teams.get(3).setPoints(5);  // Auto relegation spot (4th out of 4)

        League l1 = new League("L1", "Top League", 1, new RoundRobinFormat(false));
        l1.setTeams(tier1Teams);
        t1.addLeague(l1);

        List<Team> tier2Teams = List.of(
                new Team("T2_1", "T2 First", "R", 2),
                new Team("T2_2", "T2 Second", "R", 2),
                new Team("T2_3", "T2 Third", "R", 2),
                new Team("T2_4", "T2 Fourth", "R", 2)
        );
        tier2Teams.get(0).setPoints(25); // Auto promotion spot 1
        tier2Teams.get(1).setPoints(18); // Auto promotion spot 2
        tier2Teams.get(2).setPoints(12); // Playoff promotion spot
        tier2Teams.get(3).setPoints(4);

        League l2 = new League("L2", "Lower League", 2, new RoundRobinFormat(false));
        l2.setTeams(tier2Teams);
        t2.addLeague(l2);

        Pyramid pyramid = new Pyramid(List.of(t1, t2));
        Map<League, Standings> standingsMap = Map.of(
                l1, l1.getStandings(),
                l2, l2.getStandings()
        );

        // Simulator where lower team wins both legs of the playoff tie
        FixedMatchSimulator sim = new FixedMatchSimulator()
                .setScore(tier1Teams.get(1), tier2Teams.get(2), 0, 2)  // Leg 1: Lower team wins 2-0 away
                .setScore(tier2Teams.get(2), tier1Teams.get(1), 2, 0); // Leg 2: Lower team wins 2-0 home
        PromotionRelegation pr = new PromotionRelegation(false, sim);
        PromotionRelegationResult res = pr.apply(pyramid, standingsMap);

        assertEquals(2, res.getAutoPromoted().size(), "Auto promoted count is 2");
        assertEquals(2, res.getAutoRelegated().size(), "Auto relegated count is 2");
        assertEquals(1, res.getPlayoffPromoted().size(), "Playoff promoted count is 1");
        assertEquals(1, res.getPlayoffRelegated().size(), "Playoff relegated count is 1");
        assertEquals(3, res.getTotalPromotedCount(), "Total promoted count is 3");
        assertEquals(3, res.getTotalRelegatedCount(), "Total relegated count is 3");
    }

    private static void testLeagueConfigLoadingPreset() {
        System.out.println("\n5. Testing LeagueConfig loading preset...");

        try {
            Path presetPath = Path.of("presets/sample_pyramid.json");
            PyramidSpec spec = LeagueConfig.load(presetPath);

            assertEquals("English Football Pyramid", spec.getName(), "Loaded pyramid spec name matches");
            assertEquals(2, spec.getTiers().size(), "Preset contains 2 tiers");

            Pyramid pyramid = LeagueConfig.build(spec);
            assertEquals(2, pyramid.getTiers().size(), "Built pyramid has 2 tiers");

            Tier tier1 = pyramid.getTier(1);
            assertEquals(1, tier1.getLeagues().size(), "Tier 1 has 1 league");
            assertEquals(6, tier1.getLeagues().get(0).getTeams().size(), "Tier 1 league has 6 teams");

            Tier tier2 = pyramid.getTier(2);
            assertEquals(1, tier2.getLeagues().size(), "Tier 2 has 1 league");
            assertEquals(6, tier2.getLeagues().get(0).getTeams().size(), "Tier 2 league has 6 teams");

            AdjacentTiers adj = pyramid.adjacent(1);
            assertEquals(null, adj.upper(), "Tier 1 has no upper tier");
            assertEquals(2, adj.lower().getLevel(), "Tier 1 lower tier is level 2");

        } catch (Exception e) {
            assertTrue(false, "LeagueConfig loading failed with exception: " + e.getMessage());
        }
    }

    private static void testAdditionalFormats() {
        System.out.println("\n6. Testing other formats (Split, Playoff, FinalGroup, AperturaClausura, GroupKnockout, Swiss, Regional)...");

        List<Team> teams = List.of(
                new Team("A", "Team A", "North", 1),
                new Team("B", "Team B", "North", 1),
                new Team("C", "Team C", "South", 1),
                new Team("D", "Team D", "South", 1)
        );

        // SplitLeagueFormat
        SplitLeagueFormat splitFormat = new SplitLeagueFormat(2, SplitLeagueFormat.PointsMode.HALVE);
        List<Fixture> splitFix = splitFormat.generateFixtures(teams);
        assertEquals(2, splitFix.size(), "SplitLeagueFormat generates fixtures up to splitAfterRound");
        List<Match> splitMatches = new ArrayList<>();
        DefaultMatchSimulator sim = new DefaultMatchSimulator();
        for (Fixture f : splitFix) {
            for (Match m : f.matches()) {
                sim.simulate(m);
                splitMatches.add(m);
            }
        }
        Outcome splitOutcome = splitFormat.resolve(splitMatches);
        assertEquals(4, splitOutcome.rankedTeams().size(), "SplitLeagueFormat ranks all 4 teams");
        assertTrue(!splitOutcome.qualifiers().isEmpty(), "SplitLeagueFormat produces qualifiers");

        // PlayoffFormat
        PlayoffFormat playoffFormat = new PlayoffFormat(4, 1, sim);
        List<Fixture> poFix = playoffFormat.generateFixtures(teams);
        assertEquals(1, poFix.size(), "PlayoffFormat creates 1st round bracket");
        assertEquals(2, poFix.get(0).matches().size(), "4 teams in playoff produces 2 semi-final matches");
        Outcome poOutcome = playoffFormat.resolve(poFix.get(0).matches());
        assertEquals(4, poOutcome.rankedTeams().size(), "PlayoffFormat ranks champion, runner-up, and semifinalists");
        assertEquals(1, poOutcome.qualifiers().size(), "PlayoffFormat produces 1 champion qualifier");

        // FinalGroupFormat
        FinalGroupFormat fgFormat = new FinalGroupFormat(3);
        List<Fixture> fgFix = fgFormat.generateFixtures(teams);
        int fgMatches = fgFix.stream().mapToInt(f -> f.matches().size()).sum();
        assertEquals(3, fgMatches, "FinalGroupFormat for top 3 teams produces 3 matches");

        // AperturaClausuraFormat
        AperturaClausuraFormat acFormat = new AperturaClausuraFormat();
        List<Fixture> acFix = acFormat.generateFixtures(teams);
        assertEquals(6, acFix.size(), "AperturaClausura produces 3 Apertura rounds + 3 Clausura rounds");

        // GroupKnockoutFormat
        GroupKnockoutFormat gkFormat = new GroupKnockoutFormat(2, 1);
        List<Fixture> gkFix = gkFormat.generateFixtures(teams);
        assertTrue(!gkFix.isEmpty(), "GroupKnockout generates group fixtures");
        List<Match> gkMatches = new ArrayList<>();
        for (Fixture f : gkFix) {
            for (Match m : f.matches()) {
                sim.simulate(m);
                gkMatches.add(m);
            }
        }
        Outcome gkOutcome = gkFormat.resolve(gkMatches);
        assertEquals(4, gkOutcome.rankedTeams().size(), "GroupKnockout ranks all teams");

        // SwissFormat
        SwissFormat swissFormat = new SwissFormat(3);
        List<Fixture> swFix = swissFormat.generateFixtures(teams);
        assertEquals(1, swFix.size(), "SwissFormat generates round 1 fixtures");
        List<Match> swMatches = new ArrayList<>();
        for (Match m : swFix.get(0).matches()) {
            sim.simulate(m);
            swMatches.add(m);
        }
        Outcome swOutcome = swissFormat.resolve(swMatches);
        assertEquals(4, swOutcome.rankedTeams().size(), "SwissFormat resolves full 3 rounds and ranks teams");

        // RegionalFormat
        Region rNorth = new Region("reg_n", "North", List.of(teams.get(0), teams.get(1)), null);
        Region rSouth = new Region("reg_s", "South", List.of(teams.get(2), teams.get(3)), null);
        RegionalFormat regFormat = new RegionalFormat(List.of(rNorth, rSouth), new PlayoffFormat(2));
        List<Fixture> regFix = regFormat.generateFixtures(teams);
        assertTrue(!regFix.isEmpty(), "RegionalFormat generates regional fixtures");
        List<Match> regMatches = new ArrayList<>();
        for (Fixture f : regFix) {
            for (Match m : f.matches()) {
                sim.simulate(m);
                regMatches.add(m);
            }
        }
        Outcome regOutcome = regFormat.resolve(regMatches);
        assertEquals(4, regOutcome.rankedTeams().size(), "RegionalFormat ranks regional and national teams");
    }
}
