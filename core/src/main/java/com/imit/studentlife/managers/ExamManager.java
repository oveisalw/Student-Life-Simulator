package com.imit.studentlife.managers;

public class ExamManager {
    private static final int EXAM_DAY = 30;
    private static final float PASS_KNOWLEDGE = 80f;

    public static boolean isExamDay(GameTime time) {
        return time.getDay() >= EXAM_DAY;
    }

    public static boolean takeExam(GameModel model) {
        Resource r = model.player.getResource();
        if (!model.isLabPassed && !model.isLab2Passed) {
            model.expulsionReason = "Причина: нет допуска к экзамену (не сданы обе лабораторные)";
            return false;
        }
        if (!model.isLabPassed) {
            model.expulsionReason = "Причина: нет допуска к экзамену (не сдана лаба в Корпусе №1)";
            return false;
        }
        if (!model.isLab2Passed) {
            model.expulsionReason = "Причина: нет допуска к экзамену (не сдана лаба в Корпусе №2)";
            return false;
        }
        if (r.getKnowledge() < PASS_KNOWLEDGE) {
            model.expulsionReason = "Причина: провал на экзамене (знаний: " + (int) r.getKnowledge() + " из " + (int) PASS_KNOWLEDGE + ")";
            return false;
        }
        if (r.isStarving()) {
            model.expulsionReason = "Причина: голодный обморок прямо на экзамене";
            return false;
        }
        if (r.isExhausted()) {
            model.expulsionReason = "Причина: уснул прямо на экзамене от недосыпа";
            return false;
        }
        if (r.isDepressed()) {
            model.expulsionReason = "Причина: нервный срыв на экзамене (настроение < 20)";
            return false;
        }
        return true;
    }
}
