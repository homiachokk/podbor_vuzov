package com.example.podborvuzov.utils;

import android.text.InputFilter;
import android.text.Spanned;

/**
 * Фильтр ввода для полей баллов: пропускает только целые числа от 0 до 100.
 * Проверяется итоговый текст поля после вставки, поэтому нельзя ни набрать «101»,
 * ни вставить из буфера «abc».
 */
public class ScoreInputFilter implements InputFilter {

    public static final int MAX_SCORE = 100;

    @Override
    public CharSequence filter(CharSequence source, int start, int end,
                               Spanned dest, int dstart, int dend) {
        String result = dest.subSequence(0, dstart).toString()
                + source.subSequence(start, end)
                + dest.subSequence(dend, dest.length());
        if (result.isEmpty()) {
            return null;
        }
        if (result.length() > 3) {
            return "";
        }
        for (int i = 0; i < result.length(); i++) {
            if (!Character.isDigit(result.charAt(i))) {
                return "";
            }
        }
        return Integer.parseInt(result) <= MAX_SCORE ? null : "";
    }

    /** Текст поля → балл; NO_SCORE для пустого поля. */
    public static int parse(CharSequence text) {
        if (text == null || text.toString().trim().isEmpty()) {
            return UserPrefs.NO_SCORE;
        }
        try {
            int value = Integer.parseInt(text.toString().trim());
            return (value >= 0 && value <= MAX_SCORE) ? value : UserPrefs.NO_SCORE;
        } catch (NumberFormatException e) {
            return UserPrefs.NO_SCORE;
        }
    }
}
