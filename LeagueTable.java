public class LeagueTable extends League{
    //Data Fields
    private Team[] teamStandings;

    public LeagueTable() {
        this.teamStandings = new Team[0];
    }

    public LeagueTable(String[] teams, String leagueName, int currentSeason, Team[] teamStandings) {
        super(teams, leagueName, currentSeason);
        if (teamStandings == null) {
            this.teamStandings = new Team[0];
        } else {
            this.teamStandings = teamStandings;
        }
    }

    //Craeting the Getter and Setters

    public Team[] getTeamStandings() {
        return teamStandings;
    }

    public void setTeamStandings(Team[] teamStandings) {
        this.teamStandings = teamStandings;
    }
    
    //Other Methods
    public void update(Match match) {
        if (match == null) {
            return;
        }

        Team home = findTeam(match.getHomeTeam().getTeamName());
        Team away = findTeam(match.getAwayTeam().getTeamName());
        if (home == null || away == null) {
            return; // team not in this table
        }

        if (match.getHomeGoals() > match.getAwayGoals()) {
            home.setWins(home.getWins() + 1);
            away.setLosses(away.getLosses() + 1);
        } else if (match.getHomeGoals() < match.getAwayGoals()) {
            away.setWins(away.getWins() + 1);
            home.setLosses(home.getLosses() + 1);
        } else {
            home.setDraws(home.getDraws() + 1);
            away.setDraws(away.getDraws() + 1);
        }

        sortStandings();
    }

    private Team findTeam(String name) {
        for (Team t : teamStandings) {
            if (t != null && t.getTeamName().equalsIgnoreCase(name)) {
                return t;
            }
        }
        return null;
    }
    private int getPoints(Team t) {
        return t.getWins() * 3 + t.getDraws();
    }

    private void sortStandings() {
        for (int i = 0; i < teamStandings.length - 1; i++) {
            for (int j = 0; j < teamStandings.length - 1 - i; j++) {
                if (getPoints(teamStandings[j]) < getPoints(teamStandings[j + 1])) {
                    Team temp = teamStandings[j];
                    teamStandings[j] = teamStandings[j + 1];
                    teamStandings[j + 1] = temp;
                }
            }
        }
    }
    public void printTable() {
        System.out.println("Pos | Team | W | D | L | Pts");
        for (int i = 0; i < teamStandings.length; i++) {
            Team t = teamStandings[i];
            System.out.println((i + 1) + " | " + t.getTeamName() + " | " + t.getWins() + " | " + t.getDraws() + " | " + t.getLosses() + " | " + getPoints(t));
        }
    }
}
