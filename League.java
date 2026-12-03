public class League {
    // data fields
    private String[] teams;
    private String leagueName;
    private int currentSeason;

    public League(){
        this.teams = new String[0];
        this.leagueName = "Ghana Premier League";
        this.currentSeason = 1;

    }

    public League(String[] teams, String leagueName, int currentSeason){
        this.currentSeason = currentSeason;
        this.teams=teams;
        this.leagueName=leagueName;
    }

    //Craeting the Getter and Setters
    
    public String[] getTeams() {
        return teams;
    }

    public void setTeams(String[] teams) {
        this.teams = teams;
    }

    public String getLeagueName() {
        return leagueName;
    }

    public void setLeagueName(String leagueName) {
        this.leagueName = leagueName;
    }

    public int getCurrentSeason() {
        return currentSeason;
    }

    public void setCurrentSeason(int currentSeason) {
        this.currentSeason = currentSeason;
    }

    //Other Methods
    public void addTeam(Team team) { 
        String[] newTeams = new String[teams.length + 1];

        for (int i = 0; i < teams.length; i++){
            newTeams[i] = teams[i];
        }
        newTeams[teams.length] = team.getTeamName();
        teams = newTeams;

    }

    public void removeTeam(Team team) {
        String nameToRemove = team.getTeamName();
        int count = 0;
        for (int i = 0; i < teams.length; i++) {
            if (!teams[i].equals(nameToRemove)) {
                count++;
            }
        }
        String[] newTeams = new String[count];
        int index = 0;
        for (int i = 0; i < teams.length; i++) {
            if (!teams[i].equals(nameToRemove)) {
                newTeams[index] = teams[i];
                index++;
            }
        }
        teams = newTeams;
    }

    public int matchweek() { 
        if(teams.length < 2){
            return 0;
        }
        return (teams.length -1) * 2; 
    }
}
