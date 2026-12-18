package com.imit.studentlife;

public class Resource {
    public static final float MIN = 0f;
    public static final float MAX = 100f;

    private float hunger;
    private float sleep;
    private float knowledge;
    private float mood;

    private float money;

    private static final float HUNGER_RATE = 0.5f;
    private static final float SLEEP_RATE = 0.3f;
    private static final float MOOD_RATE = 0.1F;

    public Resource() {
        this.hunger = 100f;
        this.sleep = 100f;
        this.knowledge = 0f;
        this.mood = 100f;
        this.money = 5000f;
    }

    public void update(float delta) {
        hunger = clamp(hunger - HUNGER_RATE * delta);
        sleep = clamp(sleep - SLEEP_RATE * delta);
        mood = clamp(mood - MOOD_RATE * delta);
    }

    private float clamp(float value) {
        return Math.max(MIN, Math.min(MAX, value));
    }

    public void eat(float amount) {
        hunger = clamp(hunger + amount);
        money -= 150f;
    }
    public void rest(float hours) {
        sleep = clamp(sleep + hours * 10f);
    }
    public void study(float amount) {
        knowledge = clamp(knowledge + amount);
        sleep = clamp(sleep - amount * 2f);
    }


    public float getHunger() { return hunger; }
    public float getSleep() { return sleep; }
    public float getMood() { return mood; }
    public float getKnowledge() { return knowledge; }
    public float getMoney() { return money; }

    // Сеттеры для загрузки сохранения
    public void setHunger(float v) { this.hunger = clamp(v); }
    public void setSleep(float v) { this.sleep = clamp(v); }
    public void setMood(float v) { this.mood = clamp(v); }
    public void setKnowledge(float v) { this.knowledge = clamp(v); }
    public void setMoney(float v) { this.money = Math.max(0, v); }

    // Проверка на голод (нужна для экзамена)
    public boolean isStarving() {
        return hunger <= 0f;
    }

    // Проверка на усталость (нужна для экзамена)
    public boolean isExhausted() {
        return sleep <= 0f;
    }

    // Проверка на плохое настроение (нужна для экзамена)
    public boolean isDepressed() {
        return mood < 20f;
    }
}
