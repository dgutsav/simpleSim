package leaguesystem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LeagueSpec {
    private String id;
    private String name;
    private int tier;
    private String format = "RoundRobin";
    private Map<String, Object> formatParams = new HashMap<>();
    private List<TeamSpec> teams = new ArrayList<>();
    private List<RegionSpec> regions = new ArrayList<>();

    public LeagueSpec() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = tier;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public Map<String, Object> getFormatParams() {
        return formatParams;
    }

    public void setFormatParams(Map<String, Object> formatParams) {
        this.formatParams = formatParams;
    }

    public List<TeamSpec> getTeams() {
        return teams;
    }

    public void setTeams(List<TeamSpec> teams) {
        this.teams = teams;
    }

    public List<RegionSpec> getRegions() {
        return regions;
    }

    public void setRegions(List<RegionSpec> regions) {
        this.regions = regions;
    }
}
