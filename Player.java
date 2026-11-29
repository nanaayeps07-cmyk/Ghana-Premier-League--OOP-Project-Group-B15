public class Player implements Rateable {
    private String name;
    private int age;
    private double height;
    private String nationality;
    private int jerseyNo;
    // these are the stats for each player
    private int goals;
    private int assists;
    private int passes;
    private int noOfShotsOnTarget;
    private int noOfYellowCards;
    private int noOfRedCards;
    // these are the matches played and minutes played for each player
    private int matchesPlayed;
    private int minutesPlayed;
    // injury status for each player and sent off status for each player
    private boolean isInjured;
    private boolean isSentOff;

    public Player(){}

    public Player(String name, int age, double height, String nationality, int jerseyNo) {
        this.name = name;
        setAge(age);
        this.height = height;
        this.nationality = nationality;
        setJerseyNo(jerseyNo);
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public int getAge() {
        return age;
    }
    public void setAge(int age) {
        if (age < 15 || age > 50) {
            throw new IllegalArgumentException("Age must be between 15 and 50.");
        }
        this.age = age;
    
    }
    public double getHeight() {
        return height;
    }
    public void setHeight(double height) {
        this.height = height;
    }
    public String getNationality() {
        return nationality;
    }
    public void setNationality(String nationality) {
        this.nationality = nationality;
    }
    public int getJerseyNo() {
        return jerseyNo;
    }
    public void setJerseyNo(int jerseyNo) {
        if (jerseyNo < 1 || jerseyNo > 99) {
            throw new IllegalArgumentException("Jersey number must be between 1 and 99.");
        }
        this.jerseyNo = jerseyNo;
    }

    public int getGoals() {
        return goals;
    }

    public void setGoals(int goals) {
        this.goals = checkNotNegative(goals);
    }

    public int getAssists() {
        return assists;
    }

    public void setAssists(int assists) {
        this.assists = checkNotNegative(assists);
    }

    public int getPasses() {
        return passes;
    }

    public void setPasses(int passes) {
        this.passes = checkNotNegative(passes);
    }

    public int getNoOfShotsOnTarget() {
        return noOfShotsOnTarget;
    }

    public void setNoOfShotsOnTarget(int noOfShotsOnTarget) {
        this.noOfShotsOnTarget = checkNotNegative(noOfShotsOnTarget);
    }

    public int getNoOfYellowCards() {
        return noOfYellowCards;
    }

    public void setNoOfYellowCards(int noOfYellowCards) {
        this.noOfYellowCards = checkNotNegative(noOfYellowCards);
    }

    public int getNoOfRedCards() {
        return noOfRedCards;
    }

    public void setNoOfRedCards(int noOfRedCards) {
        this.noOfRedCards = checkNotNegative(noOfRedCards);
    }
    public int getMatchesPlayed() {
        return matchesPlayed;
    }

    public void setMatchesPlayed(int matchesPlayed) {
        this.matchesPlayed = checkNotNegative(matchesPlayed);
    }

    public int getMinutesPlayed() {
        return minutesPlayed;
    }

    public void setMinutesPlayed(int minutesPlayed) {
        this.minutesPlayed = checkNotNegative(minutesPlayed);
    }
    public boolean isInjured() {
        return isInjured;
    }
    public void setInjured(boolean isInjured) {
        this.isInjured = isInjured;
    }


    public boolean isSentOff() {
        return isSentOff;
    }

    public void setSentOff(boolean isSentOff) {
        this.isSentOff = isSentOff;
    }

    // these are the methods that we are going to use to update the player stats
    public void scoreGoal() {
        goals++;
    }
    public void recordAssist() {
        assists++;
    }
    public void pass() {
        passes++;
    }
    public void shotsOnTarget() {
        noOfShotsOnTarget++;
    }
    public void yellowCards() {
        noOfYellowCards++;
    }
    public void redCards() {
        noOfRedCards++;
        setSentOff(true); // if a player gets a red card, they are sent off and cannot play in the next match
    }
    // now we are going to create the methods that will update the matches played and minutes played for each player

    public void playMatch(int minutes) {
        if (!isEligibleToPlay()) {
            throw new IllegalStateException(name + " is not eligible to play");
        }
        if (minutes < 1 || minutes > 120) { // i decided to set the max minutes to 120 to account for the additional extra time added due to stoppages
            throw new IllegalArgumentException("Minutes played must be between 1 and 120."); // and since we're in a league, there's no way a player can play more than 120 minutes in a match because matches would end in draws after 90 minutes regulation time 
        }
        matchesPlayed++;
        minutesPlayed += minutes;
    }
    public double getGoalsPerMatch() { //since we are going to be calculating the goals per match, we need to make sure that we are not dividing by zero, so we need to check if the matches played is equal to zero, if it is, we will return 0.0, otherwise we will return the goals per match
        if (matchesPlayed == 0) {
            return 0.0;
        }
        return (double) goals / matchesPlayed;
    }
    // now we are going to create the methods that will update the injury status and sent off status for each player

    public void serveBan() {
        isSentOff = false;
    }
    public boolean isEligibleToPlay() {
        return !isInjured && !isSentOff;
    }


    // now we are adding the method to calculate the rating of the players in our league
    @Override 
    public double calculateRating() {
        if (matchesPlayed == 0) {
            return 0.0;
        }
        double rating = 6.0; // the average rating of every player when they start the game it starts from 6.0
        rating  = rating + (goals * 1.0 + assists * 0.5) / matchesPlayed; // we are going to add 1.0 for every goal scored and 0.5 for every assist made, then we will divide it by the number of matches played to get the average rating)
        rating = rating - (noOfYellowCards * 0.2 + noOfRedCards * 1.0)/matchesPlayed; // we are going to subtract 0.2 for every yellow card and 1.0 for every red card, then we will divide it by the number of matches played to get the average rating
        return keepInRange(rating);
    }
    // we're using protected because the subclasses need to be able to access this method, but we don't want it to be public because we don't want other classes to be able to access it
    protected double keepInRange(double rating) { 
        if (rating < 0.0) {
            return 0.0;
        }
        if (rating > 10.0) {
            return 10.0;
        }
        return rating;
    }
        // stops a stat being set to a negative number
    protected int checkNotNegative(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("A stat can't be negative.");
        }
        return value;
    }
}
