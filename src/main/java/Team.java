// Team.java
// هذه الفئة تمثل فريق كرة قدم مع إحصائياته.

public class Team {
    private String name;
    private int points;
    private int wins;
    private int draws;
    private int losses;
    private int goalsFor; // أهداف مسجلة
    private int goalsAgainst; // أهداف في مرماه

    public Team(String name) {
        this.name = name;
        this.points = 0;
        this.wins = 0;
        this.draws = 0;
        this.losses = 0;
        this.goalsFor = 0;
        this.goalsAgainst = 0;
    }

    // إضافة نقاط الفوز
    public void addWin(int goalsScored, int goalsConceded) {
        this.wins++;
        this.points += 3;
        this.goalsFor += goalsScored;
        this.goalsAgainst += goalsConceded;
    }

    // إضافة نقاط التعادل
    public void addDraw(int goalsScored, int goalsConceded) {
        this.draws++;
        this.points += 1;
        this.goalsFor += goalsScored;
        this.goalsAgainst += goalsConceded;
    }

    // إضافة نقاط الخسارة
    public void addLoss(int goalsScored, int goalsConceded) {
        this.losses++;
        this.goalsFor += goalsScored;
        this.goalsAgainst += goalsConceded;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }

    public int getWins() {
        return wins;
    }

    public int getDraws() {
        return draws;
    }

    public int getLosses() {
        return losses;
    }

    public int getGoalsFor() {
        return goalsFor;
    }

    public int getGoalsAgainst() {
        return goalsAgainst;
    }

    public int getGoalDifference() {
        return goalsFor - goalsAgainst;
    }
}
