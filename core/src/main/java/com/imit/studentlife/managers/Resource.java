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
        this.money = 1200f;
    }

    public void update(float delta) {
        hunger = clamp(hunger - HUNGER_RATE * delta);
        sleep = clamp(sleep - SLEEP_RATE * delta);
        mood = clamp(mood - MOOD_RATE * delta);
    }

    private float clamp(float value) {
        return Math.max(MIN, Math.min(MAX, value));
    }

    public boolean eat(float amount, float cost) {
        if (money < cost) {
            return false; // Денег нет — поесть нельзя
        }
        money -= cost;
        hunger = clamp(hunger + amount);
        mood = clamp(mood + 5f); // Вкусная еда немного поднимает настроение
        return true;
    }
    public void eat(float amount) {
        hunger = clamp(hunger + amount);
        money -= 150f;
    }
    public void rest(float hours) {
        sleep = clamp(sleep + hours * 10f);
    }
    public void study(float baseAmount) {
        // Настроение влияет на эффективность учебы
        float multiplier = 1.0f;
        if (mood >= 70f) {
            multiplier = 1.25f; // На позитиве учится на 25% быстрее
        } else if (mood < 30f) {
            multiplier = 0.5f;  // В тильте усваивает только половину материала
        }

        float gainedKnowledge = baseAmount * multiplier;
        knowledge = clamp(knowledge + gainedKnowledge);
        sleep = clamp(sleep - baseAmount * 1.5f);
        hunger = clamp(hunger - baseAmount * 0.8f); // Учеба тратит калории
    }

    public void recoverFromFaint() {
        if (isStarving()) hunger = 40f;
        if (isExhausted()) sleep = 50f;
        mood = clamp(mood - 30f);       // Сильный стресс
        knowledge = clamp(knowledge - 10f); // Вылетело из головы после обморока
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
