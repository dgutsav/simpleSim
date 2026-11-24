package leaguesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class SeasonHistory {
    private final Map<Integer, Season> seasons = new TreeMap<>();

    public void record(Season season) {
        if (season != null) {
            seasons.put(season.getYear(), season);
        }
    }

    public Map<Integer, Season> getSeasons() {
        return Collections.unmodifiableMap(seasons);
    }

    public List<TeamSeasonRecord> teamHistory(Team team) {
        List<TeamSeasonRecord> history = new ArrayList<>();
        for (Season season : seasons.values()) {
            TeamSeasonRecord rec = season.getTeamRecords().get(team);
            if (rec != null) {
                history.add(rec);
            }
        }
        return history;
    }
}
