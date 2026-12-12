import java.time.LocalDate;

public class Movie {
    private String title;        // название
    private String genre;        // жанр
    private int year;            // год выхода
    private int duration;        // длительность в минутах
    private String description;  // краткое описание
    private boolean light;       // true = лёгкое, false = серьёзное

    private boolean watched;     // посмотрен или нет
    private boolean watchLater;  // добавлен в список Посмотреть позже
    private int rating;          // оценка 1-10
    private LocalDate watchedDate; // когда посмотрела
    private int id;              // номер фильма в БД

    public Movie(String title, String genre, int year, int duration,
                 String description, boolean light) {
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.duration = duration;
        this.description = description;
        this.light = light;
        this.watched = false;
        this.watchLater = false;
        this.rating = 0;
        this.watchedDate = null;
    }

    public void markWatched(int rating, LocalDate date) {
        this.watched = true;
        this.rating = rating;
        this.watchedDate = date;
        this.watchLater = false;
    }

    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getYear() { return year; }
    public int getDuration() { return duration; }
    public String getDescription() { return description; }
    public boolean isLight() { return light; }
    public boolean isWatched() { return watched; }
    public boolean isWatchLater() { return watchLater; }
    public int getRating() { return rating; }
    public LocalDate getWatchedDate() { return watchedDate; }
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public void setWatchLater(boolean watchLater) {
        this.watchLater = watchLater;
    }

    @Override
    public String toString() {
        return title + " (" + year + "), " + genre + ", " + duration + " мин";
    }
}
