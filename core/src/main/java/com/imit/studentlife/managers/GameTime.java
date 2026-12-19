package com.imit.studentlife;

public class GameTime {
    // скорость времени: 20 игровых минут за 1 реальную секунду (1 день = 72 секунды)
    private static final float GAME_MINUTES_PER_SECOND = 10f;

    // количество минут в сутках (24 часа * 60 минут)
    private static final float MINUTES_PER_DAY = 24 * 60;

    private float timeInMinutes; // текущее время в минутах с начала дня (0 - 1440)
    private int day;             // текущий игровой день

    public GameTime() {
        this.timeInMinutes = 8 * 60; // старт в 8:00 утра
        this.day = 1;                // начинаем с первого дня
    }

    public void update(float delta) {
        // прибавляем прошедшее время (delta) с учётом скорости
        timeInMinutes += GAME_MINUTES_PER_SECOND * delta;

        // если прошли все сутки — начинается новый день
        if (timeInMinutes >= MINUTES_PER_DAY) {
            timeInMinutes -= MINUTES_PER_DAY; // отнимаем сутки (остаток переходит на новый день)
            day++;                            // увеличиваем счётчик дней
            System.out.println("=== Наступил день " + day + " ==="); // сообщение в консоль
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

    public int getHour() {
        return (int) (timeInMinutes / 60); // вычисляем часы
    }

    public int getMinute() {
        return (int) (timeInMinutes % 60); // вычисляем минуты
    }

    public int getDay() {
        return day; // возвращаем номер текущего дня
    }

    public float getTimeInMinutes() {
        return timeInMinutes; // возвращаем полное время в минутах (для сохранения)
    }

    public void setTimeInMinutes(float v) {
        this.timeInMinutes = v; // восстанавливаем время из файла
    }

    public void setDay(int d) {
        this.day = d; // восстанавливаем номер дня из файла
    }
}
