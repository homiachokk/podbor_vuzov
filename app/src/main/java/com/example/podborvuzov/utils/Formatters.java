package com.example.podborvuzov.utils;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.podborvuzov.R;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Calendar;
import java.util.Locale;

/**
 * Форматирование денег и дат. java.time не используется, потому что minSdk = 24
 * (java.time появился в API 26), поэтому работаем через Calendar.
 */
public final class Formatters {

    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private Formatters() {
    }

    /** 310000 → «310 000» (с неразрывным пробелом между разрядами). */
    public static String money(int value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(' ');
        return new DecimalFormat("#,##0", symbols).format(value);
    }

    /** Стоимость для карточки и сравнения: «310 000 ₽» или «Бюджет», если платного нет. */
    public static String cost(Context context, int costPerYear) {
        if (costPerYear <= 0) {
            return context.getString(R.string.cost_budget);
        }
        return context.getString(R.string.cost_rub, money(costPerYear));
    }

    /** Сегодняшняя дата без времени. */
    public static Calendar today() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    /** Calendar → «yyyy-MM-dd» (формат хранения дат в базе). */
    public static String toIso(Calendar c) {
        return String.format(Locale.US, "%04d-%02d-%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    /** «yyyy-MM-dd» → Calendar; null, если строка битая. */
    @Nullable
    public static Calendar parseIso(@Nullable String iso) {
        if (iso == null) {
            return null;
        }
        String[] parts = iso.split("-");
        if (parts.length != 3) {
            return null;
        }
        try {
            Calendar c = today();
            c.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[2]));
            return c;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** «2027-07-20» → «20 июля». */
    public static String dayMonth(Context context, @Nullable String iso) {
        Calendar c = parseIso(iso);
        if (c == null) {
            return context.getString(R.string.no_value);
        }
        String[] months = context.getResources().getStringArray(R.array.months_genitive);
        return c.get(Calendar.DAY_OF_MONTH) + " " + months[c.get(Calendar.MONTH)];
    }

    /**
     * Сколько дней осталось до даты (0 — сегодня, отрицательное — дата прошла).
     * Math.round сглаживает переход на летнее/зимнее время.
     */
    public static int daysUntil(@Nullable String iso) {
        Calendar target = parseIso(iso);
        if (target == null) {
            return Integer.MAX_VALUE;
        }
        long diff = target.getTimeInMillis() - today().getTimeInMillis();
        return (int) Math.round(diff / (double) DAY_MS);
    }
}
