package leaguesystem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SplitLeagueFormat implements Format {
    public enum PointsMode {
        HALVE,
        RESET,
        KEEP
    }

    private final int splitAfterRound;
    private final PointsMode pointsMode;
    private final RoundRobinFormat roundRobin;
    private final Standings standings;
    private final MatchSimulator simulator;

    public SplitLeagueFormat(int splitAfterRound, PointsMode pointsMode) {
        this(splitAfterRound, pointsMode, new Standings(), new DefaultMatchSimulator());
    }

    public SplitLeagueFormat(int splitAfterRound, PointsMode pointsMode, Standings standings, MatchSimulator simulator) {
        this.splitAfterRound = splitAfterRound;
        this.pointsMode = pointsMode == null ? PointsMode.KEEP : pointsMode;
        this.standings = standings == null ? new Standings() : standings;
        this.simulator = simulator == null ? new DefaultMatchSimulator() : simulator;
        this.roundRobin = new RoundRobinFormat(false, this.standings);
    }

    public int getSplitAfterRound() {
        return splitAfterRound;
    }

    public PointsMode getPointsMode() {
        return pointsMode;
    }

    @Override
    public List<Fixture> generateFixtures(List<Team> teams) {
        List<Fixture> all = roundRobin.generateFixtures(teams);
        if (splitAfterRound > 0 && splitAfterRound < all.size()) {
            return all.subList(0, splitAfterRound);
        }
        return all;
    }

    @Override
    public Outcome resolve(List<Match> matches) {
        Set<Team> teamSet = new LinkedHashSet<>();
        for (Match m : matches) {
            teamSet.add(m.getHome());
            teamSet.add(m.getAway());
        }
        List<Team> phase1Teams = standings.sort(new ArrayList<>(teamSet), matches);

        int mid = (phase1Teams.size() + 1) / 2;
        List<Team> topHalf = new ArrayList<>(phase1Teams.subList(0, mid));
        List<Team> bottomHalf = new ArrayList<>(phase1Teams.subList(mid, phase1Teams.size()));

        applyPointsMode(topHalf);
        applyPointsMode(bottomHalf);

        List<Match> phase2Matches = new ArrayList<>();
        int startRound = matches.isEmpty() ? 1 : matches.get(matches.size() - 1).getRound() + 1;

        phase2Matches.addAll(playGroup(topHalf, startRound));
        phase2Matches.addAll(playGroup(bottomHalf, startRound));

        List<Team> sortedTop = standings.sort(topHalf, phase2Matches);
        List<Team> sortedBottom = standings.sort(bottomHalf, phase2Matches);

        List<Team> finalRanked = new ArrayList<>(sortedTop);
        finalRanked.addAll(sortedBottom);

        List<Team> qualifiers = sortedTop.isEmpty() ? List.of() : List.of(sortedTop.get(0));
        return new Outcome(finalRanked, qualifiers);
    }

    private void applyPointsMode(List<Team> teams) {
        for (Team t : teams) {
            switch (pointsMode) {
                case HALVE -> t.setPoints((t.getPoints() + 1) / 2);
                case RESET -> t.setPoints(0);
                case KEEP -> {}
            }
        }
    }

    private List<Match> playGroup(List<Team> group, int startRound) {
        List<Fixture> fixtures = roundRobin.generateFixtures(group);
        List<Match> played = new ArrayList<>();
        for (Fixture f : fixtures) {
            for (Match m : f.matches()) {
                m.setRound(startRound + f.round());
                simulator.simulate(m);
                standings.update(m);
                played.add(m);
            }
        }
        return played;
    }
}
