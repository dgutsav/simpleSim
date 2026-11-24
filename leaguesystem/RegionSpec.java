package leaguesystem;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RegionSpec {
    private String id;
    private String name;
    private List<String> teamIds = new ArrayList<>();

    public RegionSpec() {
    }

    public RegionSpec(String id, String name, List<String> teamIds) {
        this.id = id;
        this.name = name;
        this.teamIds = teamIds == null ? new ArrayList<>() : teamIds;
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

    public List<String> getTeamIds() {
        return teamIds;
    }

    public void setTeamIds(List<String> teamIds) {
        this.teamIds = teamIds;
    }
}
