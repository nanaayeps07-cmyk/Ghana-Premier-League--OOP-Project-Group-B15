public class Goalkeeper extends Player {
    private int noOfSaves;
    private int cleanSheets;

    public Goalkeeper() {
    }

    public Goalkeeper(String name, int age, double height, String nationality, int jerseyNo) {
        super(name, age, height, nationality, jerseyNo);
        this.noOfSaves = 0;
        this.cleanSheets = 0;
    }

    public int getNoOfSaves() {
        return noOfSaves;
    }

    public void setNoOfSaves(int noOfSaves) {
        this.noOfSaves = checkNotNegative(noOfSaves);
    }

    public int getCleanSheets() {
        return cleanSheets;
    }

    public void setCleanSheets(int cleanSheets) {
        this.cleanSheets = checkNotNegative(cleanSheets);
    }
    // each save or clean sheet adds 1
    public void saves() {
        noOfSaves++;
    }

    public void keepCleanSheet() {
        cleanSheets++;
    }
    @Override
    public double calculateRating() {
        if (getMatchesPlayed() == 0) {
            return 0.0;
        }
        double rating = super.calculateRating();
        rating = rating + (noOfSaves * 0.3 + cleanSheets * 1.0) / getMatchesPlayed();
        return keepInRange(rating);
    }
}