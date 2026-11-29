package com.imit.studentlife;

public class ExamManager {
    private static final int EXAM_DAY = 2; // Экзамен наступает на 30-й игровой день
    private static final float PASS_KNOWLEDGE = 80f; // Нужно 80 знаний для сдачи

    // Проверяем, наступил ли день экзамена
    public static boolean isExamDay(GameTime time) {
        return time.getDay() >= EXAM_DAY;
    }

    // Проводим экзамен и возвращаем результат (true - сдал, false - провалил)
    public static boolean takeExam(Player player) {
        Resource r = player.getResource();

        // 1. Проверяем базовые знания
        if (r.getKnowledge() < PASS_KNOWLEDGE) {
            System.out.println("Провал: мало знаний (" + r.getKnowledge() + " из " + PASS_KNOWLEDGE + ")");
            return false;
        }

        // 2. Проверяем состояние (стресс, голод, сон)
        if (r.isStarving() || r.isExhausted() || r.getMood() < 20) {
            System.out.println("Провал: плохое состояние (голод, недосып или депрессия)");
            return false;
        }

        // Если все проверки пройдены
        System.out.println("Экзамен сдан!");
        return true;
    }
}
