package com.example.podborvuzov.utils;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.example.podborvuzov.R;

/**
 * Уровень шанса поступления. Порядок констант = порядок сортировки (сначала высокий).
 * Каждый уровень знает свои подписи, цвет текста и фон бейджа.
 */
public enum Chance {
    HIGH(R.string.chance_high, R.string.chance_high_short, R.color.chance_high,
            R.drawable.bg_badge_high),
    MEDIUM(R.string.chance_medium, R.string.chance_medium_short, R.color.chance_medium,
            R.drawable.bg_badge_medium),
    LOW(R.string.chance_low, R.string.chance_low_short, R.color.chance_low,
            R.drawable.bg_badge_low);

    @StringRes public final int label;
    @StringRes public final int shortLabel;
    @ColorRes public final int color;
    @DrawableRes public final int badgeBackground;

    Chance(int label, int shortLabel, int color, int badgeBackground) {
        this.label = label;
        this.shortLabel = shortLabel;
        this.color = color;
        this.badgeBackground = badgeBackground;
    }
}
