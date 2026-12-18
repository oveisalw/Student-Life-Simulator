package com.imit.studentlife;

import com.badlogic.gdx.utils.Array;

public class Schedule {
    // Простое расписание: с 9:00 до 10:30 — пара, с 11:00 до 12:30 — пара и т.д.
    private Array<String> todayClasses;

    public Schedule() {
        todayClasses = new Array<>();
        todayClasses.add("Математика (9:00 - 10:30)");
        todayClasses.add("Программирование (11:00 - 12:30)");
        todayClasses.add("Физика (13:00 - 14:30)");
    }

    // Проверяем, идет ли сейчас пара (по игровому времени)
    public boolean isClassTimeNow(GameTime time) {
        int hour = time.getHour();
        int minute = time.getMinute();
        int totalMinutes = hour * 60 + minute;

        // Например, если время с 9:00 (540 мин) до 10:30 (630 мин)
        if (totalMinutes >= 9 * 60 && totalMinutes <= 10 * 60 + 30) return true;
        if (totalMinutes >= 11 * 60 && totalMinutes <= 12 * 60 + 30) return true;
        if (totalMinutes >= 13 * 60 && totalMinutes <= 14 * 60 + 30) return true;

        return false;
    }

    // Получить название текущей пары
    public String getCurrentClassName(GameTime time) {
        if (isClassTimeNow(time)) {
            return "Идет пара! Срочно беги в корпус!";
        }
        return "Сейчас нет пар. Свободное время.";
    }
}
