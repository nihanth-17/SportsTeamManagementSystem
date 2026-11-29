package sportsteam;

public abstract class Player {
    private final int id;
    private final String name;
    private final int jerseyNumber;
    private int[] ratings; // Fitness, Speed, Teamwork

    public Player(int id, String name, int jerseyNumber, int[] ratings) {
        this.id = id;
        this.name = name;
        this.jerseyNumber = jerseyNumber;
        setRatings(ratings);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getJerseyNumber() { return jerseyNumber; }
    public int[] getRatings() { return ratings.clone(); }

    public void setRatings(int[] ratings) {
        if (ratings == null || ratings.length != 3) {
            throw new IllegalArgumentException("Exactly three ratings are required.");
        }
        for (int rating : ratings) {
            if (rating < 0 || rating > 10) {
                throw new IllegalArgumentException("Ratings must be from 0 to 10.");
            }
        }
        this.ratings = ratings.clone();
    }

    public int totalRating() {
        return ratings[0] + ratings[1] + ratings[2];
    }

    public abstract String getRoleLabel();
}
