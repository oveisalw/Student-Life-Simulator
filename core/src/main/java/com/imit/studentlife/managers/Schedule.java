package com.imit.studentlife;

public class Schedule {
    private int lastCheckedDay = 1;
    private boolean class1Attended = false;
    private boolean class2Attended = false;
    private boolean class3Attended = false;

    private boolean class1Checked = false;
    private boolean class2Checked = false;
    private boolean class3Checked = false;

    // Вызывается каждый кадр из GameModel
    public void update(GameModel model) {
        GameTime time = model.gameTime;

        // С наступлением нового дня сбрасываем отметки за вчерашние пары
        if (time.getDay() > lastCheckedDay) {
            lastCheckedDay = time.getDay();
            class1Attended = class2Attended = class3Attended = false;
            class1Checked = class2Checked = class3Checked = false;
        }

        int totalMinutes = time.getHour() * 60 + time.getMinute();

        // Проверка 1-й пары (закончилась в 10:30 = 630 мин)
        if (totalMinutes > 10 * 60 + 30 && !class1Checked) {
            class1Checked = true;
            if (!class1Attended) registerAbsence(model, "Математику");
        }

        // Проверка 2-й пары (закончилась в 12:30 = 750 мин)
        if (totalMinutes > 12 * 60 + 30 && !class2Checked) {
            class2Checked = true;
            if (!class2Attended) registerAbsence(model, "Программирование");
        }

        // Проверка 3-й пары (закончилась в 14:30 = 870 мин)
        if (totalMinutes > 14 * 60 + 30 && !class3Checked) {
            class3Checked = true;
            if (!class3Attended) registerAbsence(model, "Физику");
        }
    }

    // Вызываем этот метод, когда игрок отсидел пару в корпусе
    public void markCurrentClassAttended(GameTime time) {
        int totalMinutes = time.getHour() * 60 + time.getMinute();
        if (totalMinutes >= 9 * 60 && totalMinutes <= 10 * 60 + 30) class1Attended = true;
        else if (totalMinutes >= 11 * 60 && totalMinutes <= 12 * 60 + 30) class2Attended = true;
        else if (totalMinutes >= 13 * 60 && totalMinutes <= 14 * 60 + 30) class3Attended = true;
    }

    private void registerAbsence(GameModel model, String subjectName) {
        model.missedClasses++;
        Resource r = model.player.getResource();
        r.setMood(r.getMood() - 5f);
        model.pushNotification("Вы прогуляли " + subjectName + "! Пропусков: " + model.missedClasses + "/" + GameModel.MAX_MISSED_CLASSES);
    }

    public boolean isClassTimeNow(GameTime time) {
        int totalMinutes = time.getHour() * 60 + time.getMinute();
        if (totalMinutes >= 9 * 60 && totalMinutes <= 10 * 60 + 30) return true;
        if (totalMinutes >= 11 * 60 && totalMinutes <= 12 * 60 + 30) return true;
        if (totalMinutes >= 13 * 60 && totalMinutes <= 14 * 60 + 30) return true;
        return false;
    }

    public String getCurrentClassName(GameTime time) {
        int totalMinutes = time.getHour() * 60 + time.getMinute();
        if (totalMinutes >= 9 * 60 && totalMinutes <= 10 * 60 + 30) return "Сейчас пара: Математика (9:00-10:30)";
        if (totalMinutes >= 11 * 60 && totalMinutes <= 12 * 60 + 30) return "Сейчас пара: Программирование (11:00-12:30)";
        if (totalMinutes >= 13 * 60 && totalMinutes <= 14 * 60 + 30) return "Сейчас пара: Физика (13:00-14:30)";
        return "Сейчас нет пар. Свободное время.";
    }
}
