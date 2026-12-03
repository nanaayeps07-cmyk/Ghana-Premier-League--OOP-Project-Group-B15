public class Striker extends Player {

    public Striker() {
    }

    public Striker(String name, int age, double height,
            String nationality, int jerseyNo) {
        super(name, age, height, nationality, jerseyNo);
    }
    
    @Override
    public double calculateRating() { 
        double rating = 4.5 + getGoalsPerMatch() * 3;
        if(rating > 10.0){
            rating = 10.0;
        }
       return rating;
    }
}
