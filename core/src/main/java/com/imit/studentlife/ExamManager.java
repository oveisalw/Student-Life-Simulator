package com.imit.studentlife;

public class ExamManager {
    private static final int EXAM_DAY = 30;
    private static final float PASS_KNOWLEDGE = 80f;

    public static boolean isExamDay(GameTime time) {
        return time.getDay() >= EXAM_DAY;
    }

    public static boolean takeExam(Player player) {
        Resource r = player.getResource();

        if (r.getKnowledge() < PASS_KNOWLEDGE) {
            System.out.println("Провал: мало знаний (" + r.getKnowledge() + " из " + PASS_KNOWLEDGE + ")");
            return false;
        }

        if (r.isStarving() || r.isExhausted() || r.getMood() < 20) {
            System.out.println("Провал: плохое состояние (голод, недосып или депрессия)");
            return false;
        }

        System.out.println("Экзамен сдан!");
        return true;
    }
}
