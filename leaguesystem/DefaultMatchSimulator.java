package leaguesystem;

import java.util.Random;

public class DefaultMatchSimulator implements MatchSimulator {
    private final Random random;

    public DefaultMatchSimulator() {
        this(new Random(42L));
    }

    public DefaultMatchSimulator(long seed) {
        this(new Random(seed));
    }

    public DefaultMatchSimulator(Random random) {
        this.random = random == null ? new Random(42L) : random;
    }

    @Override
    public Match simulate(Match match) {
        int homeGoals = generateGoals(1.5);
        int awayGoals = generateGoals(1.1);
        match.setScore(homeGoals, awayGoals);
        return match;
    }

    private int generateGoals(double lambda) {
        // Poisson-distributed goal count
        double l = Math.exp(-lambda);
        double p = 1.0;
        int k = 0;
        do {
            k++;
            p *= random.nextDouble();
        } while (p > l);
        return k - 1;
    }
}
