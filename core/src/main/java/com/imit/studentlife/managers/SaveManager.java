package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;

public class SaveManager {
    private static final String SAVE_FILE = "save.json";

    public static class SaveData {
        public float x, y;
        public float hunger, sleep, knowledge, mood, money;
        public float timeInMinutes;
        public int day;
    }

    public static void saveGame(Player player, GameTime gameTime) {
        SaveData data = new SaveData();
        data.x = player.getX();
        data.y = player.getY();

        Resource r = player.getResource();
        data.hunger = r.getHunger();
        data.sleep = r.getSleep();
        data.knowledge = r.getKnowledge();
        data.mood = r.getMood();
        data.money = r.getMoney();

        data.timeInMinutes = gameTime.getTimeInMinutes();
        data.day = gameTime.getDay();

        Json json = new Json();
        String jsonString = json.toJson(data);

        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(jsonString, false);
        System.out.println("Игра сохранена в " + file.file().getAbsolutePath());
    }

    public static boolean loadGame(Player player, GameTime gameTime) {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (!file.exists()) return false;

        try {
            Json json = new Json();
            SaveData data = json.fromJson(SaveData.class, file.readString());

            // восстанавливаем позицию
            player.setPosition(data.x, data.y);

            // восстанавливаем ресурсы
            Resource r = player.getResource();
            r.setHunger(data.hunger);
            r.setSleep(data.sleep);
            r.setKnowledge(data.knowledge);
            r.setMood(data.mood);
            r.setMoney(data.money);

            // восстанавливаем время
            gameTime.setTimeInMinutes(data.timeInMinutes);
            gameTime.setDay(data.day);

            return true;
        } catch (Exception e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
            return false;
        }
    }
}
