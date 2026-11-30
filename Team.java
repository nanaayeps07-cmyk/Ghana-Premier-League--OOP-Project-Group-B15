public class Team extends League {
    private String teamName;
    private int noOfPlayers;
    private String managerName;
    private String assistantManagerName;
    private String stadium;
    private String city;
    private int losses;
    private int wins; 
    private int draws;
    private Player[] players;
    public Team() {
    }

    public Team(String[] teams, String leagueName, int currentSeason, String teamName, int noOfPlayers,
            String managerName, String assistantManagerName, String stadium, String city, int losses, int wins,
            int draws, Player[] players) {
        super(teams, leagueName, currentSeason);
        this.teamName = teamName;
        this.noOfPlayers = noOfPlayers;
        this.managerName = managerName;
        this.assistantManagerName = assistantManagerName;
        this.stadium = stadium;
        this.city = city;
        this.losses = losses;
        this.wins = wins;
        this.draws = draws;
        this.players = players;
    }

    //Creating the Getter and Setters
    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public int getNoOfPlayers() {
        return noOfPlayers;
    }

    public void setNoOfPlayers(int noOfPlayers) {
        this.noOfPlayers = noOfPlayers;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public String getAssistantManagerName() {
        return assistantManagerName;
    }

    public void setAssistantManagerName(String assistantManagerName) {
        this.assistantManagerName = assistantManagerName;
    }

    public String getStadium() {
        return stadium;
    }

    public void setStadium(String stadium) {
        this.stadium = stadium;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getDraws() {
        return draws;
    }

    public void setDraws(int draws) {
        this.draws = draws;
    }

    public Player[] getPlayers() {
        return players;
    }

    public void setPlayers(Player[] players) {
        if (players==null){
            throw new IllegalArgumentException("Invalid player array!");
        }
        this.players = players;
        noOfPlayers=0;
        for (Player p: players){
            if (p!= null){
                noOfPlayers++;
            }
        }
    }

    //Other Methods
    public void teamStats() { 
        System.out.println("Team Name: " + teamName);
        System.out.println("Manager: " + managerName);
        System.out.println("Assistant Manager: " + assistantManagerName);
        System.out.println("Stadium: " + stadium);
        System.out.println("City: " + city);
        System.out.println("Number of Players: " + noOfPlayers);
        System.out.println("Wins: " + wins);
        System.out.println("Draws: " + draws);
        System.out.println("Losses: " + losses);
        System.out.println("Matches Played: " + (wins+draws+losses));
        System.out.println("Points: " + ((wins*3)+draws));
        
    }

    public void resetStats() { 
        losses=0;
        wins=0;
        draws=0;  

    }

    public void addPlayer(Player player) { 
        if (player==null){
            throw new IllegalArgumentException("Players cannot be null!");  
        }
        if (isJerseyNoTaken(player.getJerseyNo())==true){
            throw new IllegalArgumentException("Jersey Number Taken!");  
        }
        for(int i=0;i<players.length; i++){
            if (players[i]==null){
                players[i]=player;
                noOfPlayers++;
                return;
            }
        }

        throw new IllegalStateException("The team is full!");     

    }

    public void removePlayer(Player player) { 
        if (player==null){
            throw new IllegalArgumentException("Players cannot be null!");  
        }
        for(int i=0;i<players.length; i++){
            if (players[i]==player){
                players[i]=null;
                noOfPlayers--;
                return;
            }
        }
        throw new IllegalArgumentException("Player not found in the team!");  
    }
        

    

    public boolean isJerseyNoTaken(int jerseyNo) { 
        for(Player p: players){
            if ( p == null){
                continue;
            }
            if (p.getJerseyNo()==jerseyNo){
                return true;
            } 
        }
            return false; 
            
}
    
}
