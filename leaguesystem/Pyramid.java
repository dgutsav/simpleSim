package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

public class Pyramid {
    private final List<Tier> tiers;

    public Pyramid() {
        this(new ArrayList<>());
    }

    public Pyramid(List<Tier> tiers) {
        this.tiers = tiers == null ? new ArrayList<>() : new ArrayList<>(tiers);
        this.tiers.sort(Comparator.comparingInt(Tier::getLevel));
    }

    public List<Tier> getTiers() {
        return Collections.unmodifiableList(tiers);
    }

    public void addTier(Tier tier) {
        if (!tiers.contains(tier)) {
            tiers.add(tier);
            tiers.sort(Comparator.comparingInt(Tier::getLevel));
        }
    }

    public Tier getTier(int level) {
        for (Tier t : tiers) {
            if (t.getLevel() == level) {
                return t;
            }
        }
        throw new NoSuchElementException("No tier found with level %d".formatted(level));
    }

    public AdjacentTiers adjacent(int level) {
        Tier upper = null;
        Tier lower = null;
        for (Tier t : tiers) {
            if (t.getLevel() == level - 1) {
                upper = t;
            } else if (t.getLevel() == level + 1) {
                lower = t;
            }
        }
        return new AdjacentTiers(upper, lower);
    }

    public int size() {
        return tiers.size();
    }
}
