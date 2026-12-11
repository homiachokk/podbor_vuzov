package com.example.podborvuzov.utils;

/**
 * Оценка шанса поступления по сумме баллов ЕГЭ и проходному баллу прошлого года.
 *
 *  Высокий — балл абитуриента выше проходного;
 *  Средний — не выше проходного, но отстаёт меньше чем на 10 баллов;
 *  Низкий  — отстаёт на 10 баллов и более.
 */
public final class ChanceCalculator {

    /** Ширина «средней» зоны в баллах. */
    public static final int MEDIUM_GAP = 10;

    private ChanceCalculator() {
    }

    public static Chance evaluate(int userScore, int passingScore) {
        int diff = userScore - passingScore;
        if (diff > 0) {
            return Chance.HIGH;
        }
        if (diff > -MEDIUM_GAP) {
            return Chance.MEDIUM;
        }
        return Chance.LOW;
    }
}
