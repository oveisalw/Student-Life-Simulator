package com.imit.studentlife;

public class GameTime {
    private static final float GAME_MINUTES_PER_SECOND = 1f;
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
            onNewDay();
        }
    }

    private void onNewDay() {
        System.out.println("День " + day + " начался");
        // СЮДА МОЖНО ДОАВИТЬ ЛОГИКУ НОВОГО ДНЯ
    }

    public int getHour() {
        return (int) (timeInMinutes / 60);
    }
    public int getMinute() {
        return (int) (timeInMinutes % 60);
    }
    public int getDay() {
        return day;
    }

    //ГЕТТЕРЫ И СЕТТЕРЫ ДЛЯ СОХРАНЕНИЯ
    public float getTimeInMinutes() { return timeInMinutes; }
    public void setTimeInMinutes(float v) { this.timeInMinutes = v; }
    public void setDay(int d) { this.day = d; }
}
