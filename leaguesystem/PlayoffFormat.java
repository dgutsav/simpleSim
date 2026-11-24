package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class PlayoffFormat implements Format {
    private final int seeds;
    private final int legs;
    private final MatchSimulator simulator;

    public PlayoffFormat(int seeds) {
        this(seeds, 1, new DefaultMatchSimulator());
    }

    public PlayoffFormat(int seeds, int legs, MatchSimulator simulator) {
        this.seeds = seeds;
        this.legs = legs <= 0 ? 1 : legs;
        this.simulator = simulator == null ? new DefaultMatchSimulator() : simulator;
    }

    public int getSeeds() {
        return seeds;
    }

    @Override
    public List<Fixture> generateFixtures(List<Team> teams) {
        if (teams == null || teams.isEmpty()) {
            return List.of();
        }
        int count = Math.min(seeds, teams.size());
        List<Team> participants = teams.subList(0, count);

        List<Match> roundMatches = new ArrayList<>();
        int half = count / 2;
        for (int i = 0; i < half; i++) {
            Team higherSeed = participants.get(i);
            Team lowerSeed = participants.get(count - 1 - i);
            roundMatches.add(new Match(higherSeed, lowerSeed, 1, Stage.PLAYOFF));
        }

        return List.of(new Fixture(1, roundMatches));
    }

    @Override
    public Outcome resolve(List<Match> matches) {
        Set<Team> seedSet = new LinkedHashSet<>();
        for (Match m : matches) {
            seedSet.add(m.getHome());
            seedSet.add(m.getAway());
        }
        List<Team> currentRound = new ArrayList<>(seedSet);
        if (currentRound.isEmpty()) {
            return new Outcome(List.of(), List.of());
        }

        List<Team> eliminated = new ArrayList<>();
        Team champion = null;
        Team runnerUp = null;

        while (currentRound.size() > 1) {
            List<Team> nextRound = new ArrayList<>();
            List<Team> roundEliminated = new ArrayList<>();

            int n = currentRound.size();
            for (int i = 0; i < n / 2; i++) {
                Team t1 = currentRound.get(i);
                Team t2 = currentRound.get(n - 1 - i);
                PlayoffSeries series = new PlayoffSeries(legs, t1, t2, simulator);
                Team winner = series.play();
                Team loser = winner.equals(t1) ? t2 : t1;

                nextRound.add(winner);
                roundEliminated.add(loser);
            }

            if (currentRound.size() % 2 != 0) {
                // Odd team byes to next round
                nextRound.add(currentRound.get(n / 2));
            }

            if (nextRound.size() == 1) {
                champion = nextRound.get(0);
                runnerUp = roundEliminated.isEmpty() ? null : roundEliminated.get(0);
            } else {
                eliminated.addAll(roundEliminated);
            }

            currentRound = nextRound;
        }

        List<Team> ranked = new ArrayList<>();
        if (champion != null) ranked.add(champion);
        if (runnerUp != null) ranked.add(runnerUp);
        Collections.reverse(eliminated);
        ranked.addAll(eliminated);

        List<Team> qualifiers = champion == null ? List.of() : List.of(champion);
        return new Outcome(ranked, qualifiers);
    }
}
