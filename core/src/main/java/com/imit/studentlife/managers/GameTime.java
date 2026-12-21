package com.imit.studentlife.managers;

public class GameTime {
    private static final float GAME_MINUTES_PER_SECOND = 10f;
    private static final float MINUTES_PER_DAY = 24 * 60;

    private float timeInMinutes;
    private int day;

    public GameTime() {
        this.timeInMinutes = 8 * 60;
        this.day = 1;
    }

    public void update(float delta) {
        timeInMinutes += GAME_MINUTES_PER_SECOND * delta;

        if (timeInMinutes >= MINUTES_PER_DAY) {
            timeInMinutes -= MINUTES_PER_DAY;
            day++;
            System.out.println("=== Наступил день " + day + " ===");
        }
    }

    public void addHours(float hours) {
        timeInMinutes += hours * 60f;
        while (timeInMinutes >= MINUTES_PER_DAY) {
            timeInMinutes -= MINUTES_PER_DAY;
            day++;
            System.out.println("=== Наступил день " + day + " ===");
        }
    }

    public int getHour() { return (int) (timeInMinutes / 60); }
    public int getMinute() { return (int) (timeInMinutes % 60); }
    public int getDay() { return day; }
    public float getTimeInMinutes() { return timeInMinutes; }

    public void setTimeInMinutes(float v) { this.timeInMinutes = v; }
    public void setDay(int d) { this.day = d; }
}
