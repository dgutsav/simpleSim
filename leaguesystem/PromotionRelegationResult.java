package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PromotionRelegationResult {
    private final List<Team> autoPromoted = new ArrayList<>();
    private final List<Team> autoRelegated = new ArrayList<>();
    private final List<Team> playoffPromoted = new ArrayList<>();
    private final List<Team> playoffRelegated = new ArrayList<>();

    public void addAutoPromoted(Team t) {
        autoPromoted.add(t);
    }

    public void addAutoRelegated(Team t) {
        autoRelegated.add(t);
    }

    public void addPlayoffPromoted(Team t) {
        playoffPromoted.add(t);
    }

    public void addPlayoffRelegated(Team t) {
        playoffRelegated.add(t);
    }

    public List<Team> getAutoPromoted() {
        return Collections.unmodifiableList(autoPromoted);
    }

    public List<Team> getAutoRelegated() {
        return Collections.unmodifiableList(autoRelegated);
    }

    public List<Team> getPlayoffPromoted() {
        return Collections.unmodifiableList(playoffPromoted);
    }

    public List<Team> getPlayoffRelegated() {
        return Collections.unmodifiableList(playoffRelegated);
    }

    public int getTotalPromotedCount() {
        return autoPromoted.size() + playoffPromoted.size();
    }

    public int getTotalRelegatedCount() {
        return autoRelegated.size() + playoffRelegated.size();
    }
}
