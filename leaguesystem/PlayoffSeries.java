package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.BiFunction;

public class PlayoffSeries {
    private final int legs;
    private final Team teamA;
    private final Team teamB;
    private final MatchSimulator simulator;
    private final Random random;
    private final List<Match> matches = new ArrayList<>();

    private int aggA;
    private int aggB;
    private boolean extraTimePlayed;
    private int extraTimeA;
    private int extraTimeB;
    private boolean penaltiesPlayed;
    private int penaltiesA;
    private int penaltiesB;
    private Team winner;
    private BiFunction<Team, Team, Team> customPenaltyDecider;

    public PlayoffSeries(int legs, Team teamA, Team teamB) {
        this(legs, teamA, teamB, new DefaultMatchSimulator(), new Random(42L));
    }

    public PlayoffSeries(int legs, Team teamA, Team teamB, MatchSimulator simulator) {
        this(legs, teamA, teamB, simulator, new Random(42L));
    }

    public PlayoffSeries(int legs, Team teamA, Team teamB, MatchSimulator simulator, Random random) {
        if (legs != 1 && legs != 2) {
            throw new IllegalArgumentException("Playoff series legs must be 1 or 2");
        }
        this.legs = legs;
        this.teamA = Objects.requireNonNull(teamA, "teamA must not be null");
        this.teamB = Objects.requireNonNull(teamB, "teamB must not be null");
        this.simulator = simulator == null ? new DefaultMatchSimulator() : simulator;
        this.random = random == null ? new Random(42L) : random;
    }

    public void setCustomPenaltyDecider(BiFunction<Team, Team, Team> decider) {
        this.customPenaltyDecider = decider;
    }

    public Team play() {
        matches.clear();
        extraTimePlayed = false;
        penaltiesPlayed = false;
        extraTimeA = 0;
        extraTimeB = 0;
        penaltiesA = 0;
        penaltiesB = 0;

        if (legs == 1) {
            Match m = new Match(teamA, teamB, 1, Stage.PLAYOFF);
            simulator.simulate(m);
            matches.add(m);
            aggA = m.getHomeGoals();
            aggB = m.getAwayGoals();
        } else {
            Match m1 = new Match(teamA, teamB, 1, Stage.PLAYOFF);
            simulator.simulate(m1);
            matches.add(m1);

            Match m2 = new Match(teamB, teamA, 2, Stage.PLAYOFF);
            simulator.simulate(m2);
            matches.add(m2);

            aggA = m1.getHomeGoals() + m2.getAwayGoals();
            aggB = m1.getAwayGoals() + m2.getHomeGoals();
        }

        if (aggA > aggB) {
            winner = teamA;
            return winner;
        }
        if (aggB > aggA) {
            winner = teamB;
            return winner;
        }

        // Aggregate tied: proceed to Extra Time
        extraTimePlayed = true;
        extraTimeA = simulateExtraTimeGoals();
        extraTimeB = simulateExtraTimeGoals();

        if (extraTimeA > extraTimeB) {
            winner = teamA;
            return winner;
        }
        if (extraTimeB > extraTimeA) {
            winner = teamB;
            return winner;
        }

        // Still tied: proceed to Penalties
        penaltiesPlayed = true;
        if (customPenaltyDecider != null) {
            winner = customPenaltyDecider.apply(teamA, teamB);
            if (winner.equals(teamA)) {
                penaltiesA = 5;
                penaltiesB = 4;
            } else {
                penaltiesA = 4;
                penaltiesB = 5;
            }
            return winner;
        }

        int scoreA = 0;
        int scoreB = 0;
        for (int i = 0; i < 5; i++) {
            if (random.nextDouble() < 0.75) scoreA++;
            if (random.nextDouble() < 0.75) scoreB++;
        }
        while (scoreA == scoreB) {
            if (random.nextDouble() < 0.75) scoreA++;
            if (random.nextDouble() < 0.75) scoreB++;
            if (scoreA == scoreB && random.nextBoolean()) {
                scoreA++;
                break;
            }
        }
        penaltiesA = scoreA;
        penaltiesB = scoreB;
        winner = (penaltiesA > penaltiesB) ? teamA : teamB;
        return winner;
    }

    private int simulateExtraTimeGoals() {
        double p = random.nextDouble();
        if (p < 0.65) return 0;
        if (p < 0.90) return 1;
        return 2;
    }

    public int getLegs() {
        return legs;
    }

    public Team getTeamA() {
        return teamA;
    }

    public Team getTeamB() {
        return teamB;
    }

    public int getAggA() {
        return aggA;
    }

    public int getAggB() {
        return aggB;
    }

    public boolean isExtraTimePlayed() {
        return extraTimePlayed;
    }

    public int getExtraTimeA() {
        return extraTimeA;
    }

    public int getExtraTimeB() {
        return extraTimeB;
    }

    public boolean isPenaltiesPlayed() {
        return penaltiesPlayed;
    }

    public int getPenaltiesA() {
        return penaltiesA;
    }

    public int getPenaltiesB() {
        return penaltiesB;
    }

    public Team getWinner() {
        return winner;
    }

    public List<Match> getMatches() {
        return Collections.unmodifiableList(matches);
    }
}
