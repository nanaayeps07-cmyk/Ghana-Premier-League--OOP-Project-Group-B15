public class Fixture extends League{
    //Data Fields
    private int matchWeekNo;
    private Match[] listMatch;
    
    public Fixture() {
        this.matchWeekNo = 0;
        this.listMatch = new Match[0];
    }
    public Fixture(String[] teams, String leagueName, int currentSeason, int matchWeekNo, Match[] listMatch) {
        super(teams, leagueName, currentSeason);
        this.matchWeekNo = matchWeekNo;
        if (listMatch == null) {
            this.listMatch = new Match[0];
        } else {
            this.listMatch = listMatch;
        }
    }

    //Creating the Getter and Setters
    public int getMatchWeekNo() {
        return matchWeekNo;
    }
    public void setMatchWeekNo(int matchWeekNo) {
        this.matchWeekNo = matchWeekNo;
    }
    public Match[] getListMatch() {
        return listMatch;
    }
    public void setListMatch(Match[] listMatch) {
        this.listMatch = listMatch;
    }

    //Other Methods
    public void addMatch(Match match) {
        Match[] newList = new Match[listMatch.length + 1];
        for (int i = 0; i < listMatch.length; i++) {
            newList[i] = listMatch[i];
        }
        newList[newList.length - 1] = match;
        listMatch = newList;
    }
}
