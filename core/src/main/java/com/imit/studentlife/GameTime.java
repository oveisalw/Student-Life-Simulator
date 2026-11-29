package com.imit.studentlife;

public class GameTime {
    // 1 игровая минута = 1 реальная секунда (можешь сделать 0.5f, чтобы бежало быстрее)
    private static final float GAME_MINUTES_PER_SECOND = 10f;
    private static final float MINUTES_PER_DAY = 24 * 60;

    private float timeInMinutes;
    private int day;

    public GameTime() {
        this.timeInMinutes = 8 * 60; // Старт в 8:00 утра
        this.day = 1;
    }

    public void update(float delta) {
        timeInMinutes += GAME_MINUTES_PER_SECOND * delta;

        if (timeInMinutes >= MINUTES_PER_DAY) {
            timeInMinutes -= MINUTES_PER_DAY;
            day++;
            System.out.println("=== Наступил день " + day + " ==="); // Для проверки в консоли
        }
    }

    // --- Эти методы уже должны быть ---
    public int getHour() { return (int) (timeInMinutes / 60); }
    public int getMinute() { return (int) (timeInMinutes % 60); }
    public int getDay() { return day; }
    public float getTimeInMinutes() { return timeInMinutes; }

    // Для сохранения
    public void setTimeInMinutes(float v) { this.timeInMinutes = v; }
    public void setDay(int d) { this.day = d; }
}
