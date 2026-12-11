package com.example.podborvuzov.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

/**
 * Настройки пользователя в SharedPreferences: баллы ЕГЭ и выбранные фильтры.
 * Подставляются на главный экран при следующем запуске.
 */
public final class UserPrefs {

    private static final String FILE = "user_prefs";
    private static final String KEY_MATH = "score_math";
    private static final String KEY_RUSSIAN = "score_russian";
    private static final String KEY_INFORMATICS = "score_informatics";
    private static final String KEY_CITY = "filter_city";
    private static final String KEY_FORM = "filter_form";
    private static final String KEY_BUDGET = "filter_budget";

    /** Значение «балл не введён». */
    public static final int NO_SCORE = -1;

    private UserPrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static void saveScores(Context context, int math, int russian, int informatics) {
        prefs(context).edit()
                .putInt(KEY_MATH, math)
                .putInt(KEY_RUSSIAN, russian)
                .putInt(KEY_INFORMATICS, informatics)
                .apply();
    }

    public static int getMath(Context context) {
        return prefs(context).getInt(KEY_MATH, NO_SCORE);
    }

    public static int getRussian(Context context) {
        return prefs(context).getInt(KEY_RUSSIAN, NO_SCORE);
    }

    public static int getInformatics(Context context) {
        return prefs(context).getInt(KEY_INFORMATICS, NO_SCORE);
    }

    /** Сумма введённых баллов; NO_SCORE, если хоть один предмет не заполнен. */
    public static int getTotalScore(Context context) {
        int m = getMath(context);
        int r = getRussian(context);
        int i = getInformatics(context);
        if (m < 0 || r < 0 || i < 0) {
            return NO_SCORE;
        }
        return m + r + i;
    }

    public static void saveFilters(Context context, @Nullable String city, @Nullable String form,
                                   boolean budgetOnly) {
        prefs(context).edit()
                .putString(KEY_CITY, city)
                .putString(KEY_FORM, form)
                .putBoolean(KEY_BUDGET, budgetOnly)
                .apply();
    }

    @Nullable
    public static String getCity(Context context) {
        return prefs(context).getString(KEY_CITY, null);
    }

    @Nullable
    public static String getForm(Context context) {
        return prefs(context).getString(KEY_FORM, null);
    }

    public static boolean isBudgetOnly(Context context) {
        return prefs(context).getBoolean(KEY_BUDGET, false);
    }
}
