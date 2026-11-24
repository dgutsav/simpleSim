package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tier {
    private final int level;
    private final List<League> leagues;
    private int autoPromote;
    private int playoffPromote;
    private int autoRelegate;
    private int playoffRelegate;

    public Tier(int level) {
        this(level, new ArrayList<>(), 0, 0, 0, 0);
    }

    public Tier(int level, List<League> leagues, int autoPromote, int playoffPromote, int autoRelegate, int playoffRelegate) {
        this.level = level;
        this.leagues = leagues == null ? new ArrayList<>() : new ArrayList<>(leagues);
        this.autoPromote = autoPromote;
        this.playoffPromote = playoffPromote;
        this.autoRelegate = autoRelegate;
        this.playoffRelegate = playoffRelegate;
    }

    public int getLevel() {
        return level;
    }

    public List<League> getLeagues() {
        return leagues;
    }

    public void addLeague(League league) {
        if (!leagues.contains(league)) {
            leagues.add(league);
        }
    }

    public int getAutoPromote() {
        return autoPromote;
    }

    public void setAutoPromote(int autoPromote) {
        this.autoPromote = autoPromote;
    }

    public int getPlayoffPromote() {
        return playoffPromote;
    }

    public void setPlayoffPromote(int playoffPromote) {
        this.playoffPromote = playoffPromote;
    }

    public int getAutoRelegate() {
        return autoRelegate;
    }

    public void setAutoRelegate(int autoRelegate) {
        this.autoRelegate = autoRelegate;
    }

    public int getPlayoffRelegate() {
        return playoffRelegate;
    }

    public void setPlayoffRelegate(int playoffRelegate) {
        this.playoffRelegate = playoffRelegate;
    }

    public List<Team> getAllTeams() {
        List<Team> all = new ArrayList<>();
        for (League l : leagues) {
            all.addAll(l.getTeams());
        }
        return all;
    }

    @Override
    public String toString() {
        return "Tier %d (leagues=%d, autoPromote=%d, playoffPromote=%d, autoRelegate=%d, playoffRelegate=%d)".formatted(
                level, leagues.size(), autoPromote, playoffPromote, autoRelegate, playoffRelegate
        );
    }
}
