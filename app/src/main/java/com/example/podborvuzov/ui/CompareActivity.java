package com.example.podborvuzov.ui;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;

import com.example.podborvuzov.R;
import com.example.podborvuzov.data.Program;
import com.example.podborvuzov.data.ProgramRepository;
import com.example.podborvuzov.utils.Chance;
import com.example.podborvuzov.utils.ChanceCalculator;
import com.example.podborvuzov.utils.Formatters;
import com.example.podborvuzov.utils.UserPrefs;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Экран «Сравнение»: таблица, где первая колонка — параметры, остальные — направления
 * (до трёх). Таблица строится в коде, потому что число колонок зависит от данных.
 * Нажатие на название вуза в шапке позволяет убрать направление из сравнения.
 */
public class CompareActivity extends BaseActivity {

    /** Как получить значение ячейки для направления. */
    private interface ValueProvider {
        String get(Program p);
    }

    private LinearLayout table;
    private TextView tvCounter;
    private TextView tvEmpty;
    private MaterialButton btnAdd;
    private TextView tvHint;
    private int currentCount;
    private float paramWeight = 1.25f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compare);

        table = findViewById(R.id.tableContainer);
        tvCounter = findViewById(R.id.tvCounter);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnAdd = findViewById(R.id.btnAddCompare);
        tvHint = findViewById(R.id.tvHint);

        // Направления добавляются с карточки направления: показываем подсказку
        // и возвращаемся на главный экран «Подбор вузов» к новому поиску
        btnAdd.setOnClickListener(v -> onAddClicked());
        render(java.util.Collections.emptyList());
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        repository().getCompareList(list -> {
            if (isAlive()) {
                currentCount = list.size();
                render(list);
            }
        });
    }

    /**
     * «Добавить вуз для сравнения»: направления выбираются на карточке направления,
     * поэтому возвращаем пользователя на главный экран к поиску. Если мест нет —
     * подсказываем, как освободить.
     */
    private void onAddClicked() {
        if (currentCount >= ProgramRepository.MAX_COMPARE) {
            Snackbar.make(btnAdd, R.string.compare_full_hint, Snackbar.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, R.string.compare_add_hint, Toast.LENGTH_LONG).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void render(List<Program> items) {
        table.removeAllViews();
        tvCounter.setText(getString(R.string.compare_counter, items.size(),
                ProgramRepository.MAX_COMPARE));

        if (items.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvHint.setVisibility(View.GONE);
            return;
        }
        tvEmpty.setVisibility(View.GONE);
        tvHint.setVisibility(View.VISIBLE);

        // При трёх колонках колонка параметров уже, чтобы всё влезло на узкий экран
        paramWeight = items.size() >= 3 ? 1f : 1.25f;
        int userScore = UserPrefs.getTotalScore(this);

        // Шапка: вуз (жирным) + направление (серым). Нажатие — убрать из сравнения
        LinearLayout header = newRow();
        header.addView(paramCell(""));
        for (Program p : items) {
            header.addView(headerCell(p));
        }
        table.addView(header);

        addRow(R.string.compare_passing, items, p -> String.valueOf(p.getPassingScore()));
        addRow(R.string.compare_cost, items, p -> Formatters.cost(this, p.getCostPerYear()));
        addRow(R.string.compare_dorm, items,
                p -> getString(p.hasDorm() ? R.string.dorm_yes : R.string.dorm_no));
        addRow(R.string.compare_distance, items,
                p -> getString(R.string.distance_km, p.getDistanceKm()));

        // Шанс поступления — цветом
        addDivider();
        LinearLayout chanceRow = newRow();
        chanceRow.addView(paramCell(getString(R.string.compare_chance)));
        for (Program p : items) {
            if (userScore < 0) {
                chanceRow.addView(valueCell(getString(R.string.no_value), R.color.text_secondary));
            } else {
                Chance chance = ChanceCalculator.evaluate(userScore, p.getPassingScore());
                chanceRow.addView(valueCell(getString(chance.shortLabel), chance.color));
            }
        }
        table.addView(chanceRow);
    }

    private void addRow(@StringRes int label, List<Program> items, ValueProvider provider) {
        addDivider();
        LinearLayout row = newRow();
        row.addView(paramCell(getString(label)));
        for (Program p : items) {
            row.addView(valueCell(provider.get(p), R.color.text_primary));
        }
        table.addView(row);
    }

    private LinearLayout newRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int v = dp(14);
        row.setPadding(0, v, 0, v);
        return row;
    }

    /** Колонка с названиями параметров: переносится по словам. */
    private TextView paramCell(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, paramWeight));
        return tv;
    }

    /**
     * Значение: одна строка, которая при нехватке места уменьшает шрифт
     * (от 17sp до 11sp), а не ломается посреди слова.
     */
    private TextView valueCell(String text, @ColorRes int color) {
        AppCompatTextView tv = autoSizeText(text, color, 1, 11, 17);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(26), 1f);
        lp.setMarginStart(dp(8));
        tv.setLayoutParams(lp);
        return tv;
    }

    /** Шапка колонки: вуз (до 2 строк, ужимается) и направление серым (до 3 строк). */
    private View headerCell(Program p) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginStart(dp(8));
        cell.setLayoutParams(lp);

        AppCompatTextView uni = autoSizeText(p.getUniversityName(), R.color.text_primary, 2, 11, 16);
        uni.setTypeface(Typeface.DEFAULT_BOLD);
        uni.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(44)));
        cell.addView(uni);

        TextView program = new TextView(this);
        program.setText(p.getName());
        program.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        program.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        program.setMaxLines(3);
        program.setEllipsize(TextUtils.TruncateAt.END);
        cell.addView(program);

        cell.setOnClickListener(v -> askRemove(p));
        return cell;
    }

    private AppCompatTextView autoSizeText(String text, @ColorRes int color, int maxLines,
                                           int minSp, int maxSp) {
        AppCompatTextView tv = new AppCompatTextView(this);
        tv.setText(text);
        tv.setTextColor(ContextCompat.getColor(this, color));
        tv.setMaxLines(maxLines);
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(tv, minSp, maxSp, 1,
                TypedValue.COMPLEX_UNIT_SP);
        return tv;
    }

    private void addDivider() {
        View divider = new View(this);
        divider.setBackgroundColor(ContextCompat.getColor(this, R.color.divider));
        table.addView(divider, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
    }

    private void askRemove(Program p) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(p.getName())
                .setMessage(getString(R.string.university_city, p.getUniversityName(), p.getCity()))
                .setPositiveButton(R.string.compare_remove, (d, w) ->
                        repository().removeFromCompare(p.getId(), ok -> {
                            if (isAlive()) {
                                load();
                            }
                        }))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
