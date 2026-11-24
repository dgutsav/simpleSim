package leaguesystem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SwissFormat implements Format {
    private final int rounds;
    private final Standings standings;
    private final MatchSimulator simulator;

    public SwissFormat(int rounds) {
        this(rounds, new Standings(), new DefaultMatchSimulator());
    }

    public SwissFormat(int rounds, Standings standings, MatchSimulator simulator) {
        this.rounds = Math.max(1, rounds);
        this.standings = standings == null ? new Standings() : standings;
        this.simulator = simulator == null ? new DefaultMatchSimulator() : simulator;
    }

    public int getRounds() {
        return rounds;
    }

    @Override
    public List<Fixture> generateFixtures(List<Team> teams) {
        if (teams == null || teams.size() < 2) {
            return List.of();
        }

        List<Team> list = new ArrayList<>(teams);
        int half = list.size() / 2;
        List<Match> matches = new ArrayList<>();
        for (int i = 0; i < half; i++) {
            Team home = list.get(i);
            Team away = list.get(i + half);
            matches.add(new Match(home, away, 1, Stage.LEAGUE));
        }
        return List.of(new Fixture(1, matches));
    }

    @Override
    public Outcome resolve(List<Match> initialMatches) {
        Set<Team> teamSet = new LinkedHashSet<>();
        Map<Team, Set<Team>> opponents = new HashMap<>();
        List<Match> allMatches = new ArrayList<>(initialMatches);

        for (Match m : initialMatches) {
            teamSet.add(m.getHome());
            teamSet.add(m.getAway());
            opponents.computeIfAbsent(m.getHome(), k -> new HashSet<>()).add(m.getAway());
            opponents.computeIfAbsent(m.getAway(), k -> new HashSet<>()).add(m.getHome());
        }

        List<Team> teams = new ArrayList<>(teamSet);
        for (Team t : teams) {
            opponents.computeIfAbsent(t, k -> new HashSet<>());
        }

        int completedRounds = initialMatches.stream().mapToInt(Match::getRound).max().orElse(0);

        for (int r = completedRounds + 1; r <= rounds; r++) {
            List<Team> sorted = standings.sort(teams, allMatches);
            List<Match> roundMatches = pairRound(sorted, opponents, r);
            for (Match m : roundMatches) {
                simulator.simulate(m);
                standings.update(m);
                allMatches.add(m);
                opponents.get(m.getHome()).add(m.getAway());
                opponents.get(m.getAway()).add(m.getHome());
            }
        }

        List<Team> finalRanked = standings.sort(teams, allMatches);
        List<Team> qualifiers = finalRanked.isEmpty() ? List.of() : List.of(finalRanked.get(0));
        return new Outcome(finalRanked, qualifiers);
    }

    private List<Match> pairRound(List<Team> sorted, Map<Team, Set<Team>> opponents, int roundNum) {
        List<Team> pool = new ArrayList<>(sorted);
        List<Match> round = new ArrayList<>();

        while (pool.size() >= 2) {
            Team t1 = pool.remove(0);
            Team bestOpponent = null;

            for (int i = 0; i < pool.size(); i++) {
                Team candidate = pool.get(i);
                if (!opponents.get(t1).contains(candidate)) {
                    bestOpponent = pool.remove(i);
                    break;
                }
            }

            if (bestOpponent == null) {
                // If every remaining opponent was already played, pair with closest rank
                bestOpponent = pool.remove(0);
            }

            round.add(new Match(t1, bestOpponent, roundNum, Stage.LEAGUE));
        }

        return round;
    }
}
