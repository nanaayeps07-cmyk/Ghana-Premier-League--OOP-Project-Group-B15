public class TestPlayers {
    public static void main(String[] args) {

        //  Test 1: ratings 
        Player kwame = new Player("Kwame", 24, 1.80, "Ghanaian", 9);
        kwame.playMatch(90);
        kwame.playMatch(90);
        kwame.scoreGoal();
        kwame.scoreGoal();
        kwame.scoreGoal();
        kwame.recordAssist();
        kwame.yellowCards();
        System.out.println("Kwame rating: " + kwame.calculateRating() + " (should be 7.65)");
        System.out.println("Kwame goals per match: " + kwame.getGoalsPerMatch() + " (should be 1.5)");

        Goalkeeper joseph = new Goalkeeper("Joseph", 27, 1.90, "Ghanaian", 1);
        joseph.playMatch(90);
        joseph.playMatch(90);
        for (int i = 0; i < 7; i++) {
            joseph.saves();
        }
        joseph.keepCleanSheet();
        joseph.yellowCards();
        System.out.println("Joseph rating: " + joseph.calculateRating() + " (should be 7.45)");

        Defender kofi = new Defender("Kofi", 25, 1.85, "Ghanaian", 4);
        kofi.playMatch(90);
        kofi.playMatch(90);
        kofi.scoreGoal();
        for (int i = 0; i < 5; i++) {
            kofi.successfulTackle();
        }
        kofi.keepCleanSheet();
        System.out.println("Kofi rating: " + kofi.calculateRating() + " (should be 8.25)");

        //  Test 2: the interface   
        Rateable[] rated = {kwame, joseph, kofi};
        for (Rateable r : rated) {
            System.out.println("Rateable rating: " + r.calculateRating());
        }

        //  Test 3: bad input should be caught 
        try {
            kwame.playMatch(150);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        try {
            new Player("Yaw", 22, 1.75, "Ghanaian", 120);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        try {
            new Goalkeeper("Esi", 9, 1.60, "Ghanaian", 1);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        try {
            kofi.setCleanSheets(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        //  Test 4: red cards and injuries 
        kwame.redCards();
        try {
            kwame.playMatch(90);
        } catch (IllegalStateException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        kwame.serveBan();
        System.out.println("Kwame eligible after ban: " + kwame.isEligibleToPlay() + " (should be true)");

        joseph.setInjured(true);
        System.out.println("Joseph eligible when injured: " + joseph.isEligibleToPlay() + " (should be false)");

        System.out.println("Kwame matches played: " + kwame.getMatchesPlayed() + " (should be 2)");
    }
}