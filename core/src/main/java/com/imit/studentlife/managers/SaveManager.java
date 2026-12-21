package com.imit.studentlife.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

public class SaveManager {
    private static final String SAVE_FILE = "save.json";

    public static class SaveData {
        public float x, y;
        public float hunger, sleep, knowledge, mood, money;
        public float timeInMinutes;
        public int day;
        public int missedClasses;
        public int faintCount;
        public boolean isLabPassed;
        public boolean isLab2Passed;
    }

    public static void saveGame(GameModel model) {
        SaveData data = new SaveData();
        data.x = model.player.getX();
        data.y = model.player.getY();

        Resource r = model.player.getResource();
        data.hunger = r.getHunger();
        data.sleep = r.getSleep();
        data.knowledge = r.getKnowledge();
        data.mood = r.getMood();
        data.money = r.getMoney();

        data.timeInMinutes = model.gameTime.getTimeInMinutes();
        data.day = model.gameTime.getDay();

        data.missedClasses = model.missedClasses;
        data.faintCount = model.faintCount;
        data.isLabPassed = model.isLabPassed;
        data.isLab2Passed = model.isLab2Passed;

        Json json = new Json();
        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(json.toJson(data), false);
    }

    public static boolean loadGame(GameModel model) {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (!file.exists()) return false;

        try {
            Json json = new Json();
            SaveData data = json.fromJson(SaveData.class, file.readString());

            model.player.setPosition(data.x, data.y);

            Resource r = model.player.getResource();
            r.setHunger(data.hunger);
            r.setSleep(data.sleep);
            r.setKnowledge(data.knowledge);
            r.setMood(data.mood);
            r.setMoney(data.money);

            model.gameTime.setTimeInMinutes(data.timeInMinutes);
            model.gameTime.setDay(data.day);
            model.eventManager.syncDay(data.day);
            model.schedule.syncDay(data.day);

            model.missedClasses = data.missedClasses;
            model.faintCount = data.faintCount;
            model.isLabPassed = data.isLabPassed;
            model.isLab2Passed = data.isLab2Passed;
            model.isExpelled = false;

            return true;
        } catch (Exception e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
            return false;
        }
    }
}
