package leaguesystem;

public record TeamSeasonRecord(
        int year,
        int tier,
        String leagueId,
        String leagueName,
        int rank,
        int points,
        int won,
        int drawn,
        int lost,
        int goalsFor,
        int goalsAgainst,
        int goalDifference
) {
    @Override
    public String toString() {
        return "%d | Tier %d %s | Rank %d | Pts: %d (W:%d D:%d L:%d GF:%d GA:%d GD:%+d)".formatted(
                year, tier, leagueName, rank, points, won, drawn, lost, goalsFor, goalsAgainst, goalDifference
        );
    }
}
