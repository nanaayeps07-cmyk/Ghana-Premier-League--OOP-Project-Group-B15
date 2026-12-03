public class Defender extends Player {
    private int noOfSuccessfulTackles;
    private int cleanSheets;

    public Defender() {
    }

    public Defender(String name, int age, double height, String nationality, int jerseyNo) {
        super(name, age, height, nationality, jerseyNo);
        this.noOfSuccessfulTackles = 0;
        this.cleanSheets = 0;
    }

    public int getNoOfSuccessfulTackles() {
        return noOfSuccessfulTackles;
    }

    public void setNoOfSuccessfulTackles(int noOfSuccessfulTackles) {
        this.noOfSuccessfulTackles = checkNotNegative(noOfSuccessfulTackles);
    }

    public int getCleanSheets() {
        return cleanSheets;
    }

    public void setCleanSheets(int cleanSheets) {
        this.cleanSheets = checkNotNegative(cleanSheets);
    }

    public void successfulTackle() {
        noOfSuccessfulTackles++;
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
        rating = rating + (noOfSuccessfulTackles * 0.5 + cleanSheets * 1.0) / getMatchesPlayed();
        return keepInRange(rating);
    }
}