package leaguesystem;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TierSpec {
    private int level;
    private int autoPromote;
    private int playoffPromote;
    private int autoRelegate;
    private int playoffRelegate;
    private List<LeagueSpec> leagues = new ArrayList<>();

    public TierSpec() {
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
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

    public List<LeagueSpec> getLeagues() {
        return leagues;
    }

    public void setLeagues(List<LeagueSpec> leagues) {
        this.leagues = leagues;
    }
}
