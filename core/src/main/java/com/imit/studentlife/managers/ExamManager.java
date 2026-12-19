package com.imit.studentlife;

public class ExamManager {
    private static final int EXAM_DAY = 30;
    private static final float PASS_KNOWLEDGE = 80f;

    public static boolean isExamDay(GameTime time) {
        return time.getDay() >= EXAM_DAY;
    }

    public static boolean takeExam(GameModel model) {
        Resource r = model.player.getResource();
        if (!model.isLabPassed || !model.isLab2Passed) {
            System.out.println("Провал: нет допуска к экзамену (не сданы обе лабораторные)");
            return false;
        }
        if (r.getKnowledge() < PASS_KNOWLEDGE || r.isStarving() || r.isExhausted() || r.isDepressed()) {
            return false;
        }
        return true;
    }
}
