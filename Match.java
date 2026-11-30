public class Match extends League {
    private Team homeTeam;
    private Team awayTeam;
    private String date;
    private int homeGoals;
    private int awayGoals;
    
    
    public Match() {
    }
    
    public Match(String[] teams, String leagueName, int currentSeason, Team homeTeam, Team awayTeam, String date,
            int homeGoals, int awayGoals) {
        super(teams, leagueName, currentSeason);
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.date = date;
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
    }

    //Creating the Getter and Setters
    
    public Team getHomeTeam() {
        return homeTeam;
    }

    public void setHomeTeam(Team homeTeam) {
        this.homeTeam = homeTeam;
    }

    public Team getAwayTeam() {
        return awayTeam;
    }

    public void setAwayTeam(Team awayTeam) {
        this.awayTeam = awayTeam;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getHomeGoals() {
        return homeGoals;
    }

    public void setHomeGoals(int homeGoals) {
        this.homeGoals = homeGoals;
    }

    public int getAwayGoals() {
        return awayGoals;
    }

    public void setAwayGoals(int awayGoals) {
        this.awayGoals = awayGoals;
    }
    //Other Methods
    public void recordScore(int homeGoals, int awayGoals) { 
        if (homeGoals<0 || awayGoals <0){
            throw new IllegalArgumentException("Goals cannot be negative!");
        }
        this.homeGoals=homeGoals;
        this.awayGoals=awayGoals;

    }

    public Team getWinner() { 
        if (homeGoals>awayGoals){
            return homeTeam;
        } else if(awayGoals>homeGoals){
            return awayTeam;
        } else{
        return null; 
        }
    }
}
