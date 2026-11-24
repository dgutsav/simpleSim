package leaguesystem;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PyramidSpec {
    private String name;
    private List<TierSpec> tiers = new ArrayList<>();

    public PyramidSpec() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<TierSpec> getTiers() {
        return tiers;
    }

    public void setTiers(List<TierSpec> tiers) {
        this.tiers = tiers;
    }
}
