package com.imit.studentlife.managers;

import java.util.Random;

public class EventManager {
    private Random random = new Random();
    private int lastEventDay = 1;

    public void update(GameModel model) {
        int currentDay = model.gameTime.getDay();

        if (currentDay > lastEventDay) {
            lastEventDay = currentDay;
            Resource r = model.player.getResource();

            if (currentDay % 7 == 0) {
                if (model.isLabPassed && model.isLab2Passed) {
                    r.setMoney(r.getMoney() + 2500f);
                    model.pushNotification("Недельная стипендия: +2500 руб. (лаба сдана)!");
                    return;
                } else {
                    model.pushNotification("Стипендия не начислена: не сдана лабораторная!");
                    return;
                }
            }

            if (random.nextInt(100) < 35) {
                triggerRandomEvent(model);
            }
        }
    }

    private void triggerRandomEvent(GameModel model) {
        int eventId = random.nextInt(4);
        Resource r = model.player.getResource();

        switch (eventId) {
            case 0:
                r.setSleep(r.getSleep() - 25f);
                model.pushNotification("Событие: Сосед всю ночь играл в Доту! (Сон -25)");
                break;
            case 1:
                r.setHunger(r.getHunger() + 35f);
                r.setMood(r.getMood() + 10f);
                model.pushNotification("Событие: В общаге угостили домашней едой! (Сытость +35)");
                break;
            case 2:
                r.setMood(r.getMood() - 20f);
                model.pushNotification("Событие: Внезапная проверка посещаемости! (Настроение -20)");
                break;
            case 3:
                r.setMoney(r.getMoney() + 500f);
                r.setMood(r.getMood() + 10f);
                model.pushNotification("Событие: Родители перевели на обеды! (+500 руб.)");
                break;
        }
    }

    public void syncDay(int day) {
        this.lastEventDay = day;
    }
}
