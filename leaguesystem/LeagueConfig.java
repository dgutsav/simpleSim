package leaguesystem;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class LeagueConfig {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static PyramidSpec load(Path path) throws IOException {
        Objects.requireNonNull(path, "path must not be null");
        return MAPPER.readValue(path.toFile(), PyramidSpec.class);
    }

    public static Pyramid build(PyramidSpec spec) {
        Objects.requireNonNull(spec, "spec must not be null");
        Pyramid pyramid = new Pyramid();

        for (TierSpec tierSpec : spec.getTiers()) {
            Tier tier = new Tier(
                    tierSpec.getLevel(),
                    new ArrayList<>(),
                    tierSpec.getAutoPromote(),
                    tierSpec.getPlayoffPromote(),
                    tierSpec.getAutoRelegate(),
                    tierSpec.getPlayoffRelegate()
            );

            for (LeagueSpec leagueSpec : tierSpec.getLeagues()) {
                List<Team> teams = new ArrayList<>();
                Map<String, Team> teamMap = new HashMap<>();

                for (TeamSpec ts : leagueSpec.getTeams()) {
                    Team t = new Team(ts.getId(), ts.getName(), ts.getRegion(), ts.getTier() == 0 ? tierSpec.getLevel() : ts.getTier());
                    teams.add(t);
                    teamMap.put(t.getId(), t);
                }

                List<Region> regions = new ArrayList<>();
                for (RegionSpec rs : leagueSpec.getRegions()) {
                    List<Team> regionTeams = new ArrayList<>();
                    for (String tid : rs.getTeamIds()) {
                        Team t = teamMap.get(tid);
                        if (t != null) regionTeams.add(t);
                    }
                    Region r = new Region(rs.getId(), rs.getName(), regionTeams, null);
                    regions.add(r);
                }

                Format format = buildFormat(leagueSpec.getFormat(), leagueSpec.getFormatParams(), regions);
                League league = new League(leagueSpec.getId(), leagueSpec.getName(), tierSpec.getLevel(), teams, format, new ArrayList<>(), new Standings());

                for (Region r : regions) {
                    r.setLeague(league);
                }

                tier.addLeague(league);
            }

            pyramid.addTier(tier);
        }

        return pyramid;
    }

    public static Format buildFormat(String formatName, Map<String, Object> params, List<Region> regions) {
        String name = (formatName == null || formatName.isBlank()) ? "RoundRobin" : formatName.trim();
        Map<String, Object> p = (params == null) ? Map.of() : params;

        switch (name.toLowerCase()) {
            case "splitleague", "split" -> {
                int splitAfter = getInt(p, "splitAfterRound", 3);
                String modeStr = getString(p, "pointsMode", "KEEP");
                SplitLeagueFormat.PointsMode mode;
                try {
                    mode = SplitLeagueFormat.PointsMode.valueOf(modeStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    mode = SplitLeagueFormat.PointsMode.KEEP;
                }
                return new SplitLeagueFormat(splitAfter, mode);
            }
            case "playoff", "playoffs" -> {
                int seeds = getInt(p, "seeds", 4);
                int legs = getInt(p, "legs", 1);
                return new PlayoffFormat(seeds, legs, new DefaultMatchSimulator());
            }
            case "finalgroup" -> {
                int qualifiers = getInt(p, "qualifiers", 4);
                boolean dbl = getBoolean(p, "doubleRound", false);
                return new FinalGroupFormat(qualifiers, dbl, new Standings());
            }
            case "aperturaclausura" -> {
                int legs = getInt(p, "finalLegs", 2);
                return new AperturaClausuraFormat(new Standings(), new DefaultMatchSimulator(), legs);
            }
            case "groupknockout" -> {
                int groupCount = getInt(p, "groupCount", 2);
                int advance = getInt(p, "advancePerGroup", 2);
                return new GroupKnockoutFormat(groupCount, advance);
            }
            case "swiss" -> {
                int rounds = getInt(p, "rounds", 5);
                return new SwissFormat(rounds);
            }
            case "regional" -> {
                Format national = new PlayoffFormat(4);
                return new RegionalFormat(regions, national);
            }
            case "roundrobin" -> {
                boolean doubleRound = getBoolean(p, "doubleRound", true);
                return new RoundRobinFormat(doubleRound);
            }
            default -> {
                boolean doubleRound = getBoolean(p, "doubleRound", true);
                return new RoundRobinFormat(doubleRound);
            }
        }
    }

    private static int getInt(Map<String, Object> map, String key, int def) {
        Object v = map.get(key);
        if (v instanceof Number n) return n.intValue();
        if (v instanceof String s) {
            try { return Integer.parseInt(s); } catch (NumberFormatException ignored) {}
        }
        return def;
    }

    private static boolean getBoolean(Map<String, Object> map, String key, boolean def) {
        Object v = map.get(key);
        if (v instanceof Boolean b) return b;
        if (v instanceof String s) return Boolean.parseBoolean(s);
        return def;
    }

    private static String getString(Map<String, Object> map, String key, String def) {
        Object v = map.get(key);
        return v == null ? def : v.toString();
    }
}
