package leaguesystem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AperturaClausuraFormat implements Format {
    private final Standings standings;
    private final MatchSimulator simulator;
    private final int finalLegs;

    public AperturaClausuraFormat() {
        this(new Standings(), new DefaultMatchSimulator(), 2);
    }

    public AperturaClausuraFormat(Standings standings, MatchSimulator simulator, int finalLegs) {
        this.standings = standings == null ? new Standings() : standings;
        this.simulator = simulator == null ? new DefaultMatchSimulator() : simulator;
        this.finalLegs = finalLegs <= 0 ? 2 : finalLegs;
    }

    @Override
    public List<Fixture> generateFixtures(List<Team> teams) {
        RoundRobinFormat rr = new RoundRobinFormat(false, standings);
        List<Fixture> aperturaFixtures = rr.generateFixtures(teams);
        List<Fixture> all = new ArrayList<>();

        // Apertura stage
        for (Fixture f : aperturaFixtures) {
            List<Match> ms = new ArrayList<>();
            for (Match m : f.matches()) {
                ms.add(new Match(m.getHome(), m.getAway(), m.getRound(), Stage.APERTURA));
            }
            all.add(new Fixture(f.round(), ms));
        }

        // Clausura stage: mirrored reverse home/away
        int roundOffset = aperturaFixtures.size();
        for (Fixture f : aperturaFixtures) {
            int round = roundOffset + f.round();
            List<Match> ms = new ArrayList<>();
            for (Match m : f.matches()) {
                ms.add(new Match(m.getAway(), m.getHome(), round, Stage.CLAUSURA));
            }
            all.add(new Fixture(round, ms));
        }

        return all;
    }

    @Override
    public Outcome resolve(List<Match> matches) {
        List<Match> aperturaMatches = new ArrayList<>();
        List<Match> clausuraMatches = new ArrayList<>();
        Set<Team> allTeamsSet = new LinkedHashSet<>();

        for (Match m : matches) {
            allTeamsSet.add(m.getHome());
            allTeamsSet.add(m.getAway());
            if (m.getStage() == Stage.APERTURA) {
                aperturaMatches.add(m);
            } else if (m.getStage() == Stage.CLAUSURA) {
                clausuraMatches.add(m);
            }
        }

        List<Team> allTeams = new ArrayList<>(allTeamsSet);
        if (allTeams.isEmpty()) {
            return new Outcome(List.of(), List.of());
        }

        List<Team> aperturaRanked = standings.sort(allTeams, aperturaMatches);
        List<Team> clausuraRanked = standings.sort(allTeams, clausuraMatches);
        List<Team> aggregateRanked = standings.sort(allTeams, matches);

        Team aperturaWinner = aperturaRanked.get(0);
        Team clausuraWinner = clausuraRanked.get(0);

        Team champion;
        Team runnerUp;

        if (aperturaWinner.equals(clausuraWinner)) {
            champion = aperturaWinner;
            runnerUp = (aggregateRanked.size() > 1 && aggregateRanked.get(0).equals(champion))
                    ? aggregateRanked.get(1)
                    : aggregateRanked.get(0);
        } else {
            PlayoffSeries finalSeries = new PlayoffSeries(finalLegs, aperturaWinner, clausuraWinner, simulator);
            champion = finalSeries.play();
            runnerUp = champion.equals(aperturaWinner) ? clausuraWinner : aperturaWinner;
        }

        List<Team> ranked = new ArrayList<>();
        ranked.add(champion);
        if (runnerUp != null && !ranked.contains(runnerUp)) {
            ranked.add(runnerUp);
        }
        for (Team t : aggregateRanked) {
            if (!ranked.contains(t)) {
                ranked.add(t);
            }
        }

        return new Outcome(ranked, List.of(champion));
    }
}
