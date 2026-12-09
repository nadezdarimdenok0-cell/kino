// итоги за месяц: сколько фильмов, средняя оценка, лучший фильм
public class MonthStats {
    private int count;
    private double avgRating;
    private String bestTitle;
    private int bestRating;

    public MonthStats(int count, double avgRating, String bestTitle, int bestRating) {
        this.count = count;
        this.avgRating = avgRating;
        this.bestTitle = bestTitle;
        this.bestRating = bestRating;
    }

    public int getCount() { return count; }
    public double getAvgRating() { return avgRating; }
    public String getBestTitle() { return bestTitle; }
    public int getBestRating() { return bestRating; }
}