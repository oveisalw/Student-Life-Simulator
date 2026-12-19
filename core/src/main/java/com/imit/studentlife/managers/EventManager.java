package com.imit.studentlife;

import java.util.Random;

public class EventManager {
    private Random random = new Random();
    private int lastEventDay = 1; // Запоминаем, в какой день было последнее событие

    // Вызывается каждый кадр из GameModel
    public void update(GameModel model) {
        // Проверяем, наступил ли новый день
        if (model.gameTime.getDay() > lastEventDay) {
            lastEventDay = model.gameTime.getDay();

            // Раз в новый день начисляем стипендию (если сдана лаба)
            if (model.isLabPassed) {
                Resource r = model.player.getResource();
                r.setMoney(r.getMoney() + 3000); // Стипендия 3000 руб.
                System.out.println("=== НАЧИСЛЕНА СТИПЕНДИЯ: +3000 руб. ===");
            }

            // С шансом 30% запускаем случайное событие
            if (random.nextInt(100) < 30) {
                triggerRandomEvent(model);
            }
        }
    }

    private void triggerRandomEvent(GameModel model) {
        int eventId = random.nextInt(3); // Выбираем событие от 0 до 2
        Resource r = model.player.getResource();

        switch (eventId) {
            case 0: // Плохое событие
                System.out.println("=== СОБЫТИЕ: Сосед всю ночь играл в Доту! ===");
                System.out.println("Сон -30");
                r.setSleep(r.getSleep() - 30);
                break;
            case 1: // Хорошее событие
                System.out.println("=== СОБЫТИЕ: В столовой давали бесплатную пиццу! ===");
                System.out.println("Сытость +40");
                r.setHunger(r.getHunger() + 40);
                break;
            case 2: // Нейтральное/Стресс
                System.out.println("=== СОБЫТИЕ: Внезапная проверка посещаемости! ===");
                System.out.println("Настроение -20");
                r.setMood(r.getMood() - 20);
                break;
        }
    }
}
