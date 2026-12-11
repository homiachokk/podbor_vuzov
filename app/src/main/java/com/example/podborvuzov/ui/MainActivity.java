package com.example.podborvuzov.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.podborvuzov.R;
import com.example.podborvuzov.data.Program;
import com.example.podborvuzov.data.SearchQuery;
import com.example.podborvuzov.utils.ScoreInputFilter;
import com.example.podborvuzov.utils.UserPrefs;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Главный экран «Подбор вузов»: поиск, фильтры (город, бюджет, формат) и баллы ЕГЭ.
 * Баллы и фильтры сохраняются в SharedPreferences и подставляются при следующем запуске.
 * При повороте экрана выбранные фильтры восстанавливаются из onSaveInstanceState
 * (текст полей Android сохраняет сам, т.к. у них есть id).
 */
public class MainActivity extends BaseActivity {

    private static final String STATE_CITY = "state_city";
    private static final String STATE_FORM = "state_form";

    private EditText etSearch;
    private EditText etMath;
    private EditText etRussian;
    private EditText etInformatics;
    private Chip chipCity;
    private Chip chipBudget;
    private Chip chipFormat;
    private TextView tvTotal;

    /** Выбранный город; null — все города. */
    @Nullable private String selectedCity;
    /** Выбранный формат (Program.FORM_*); null — любой. */
    @Nullable private String selectedForm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearch = findViewById(R.id.etSearch);
        etMath = findViewById(R.id.etMath);
        etRussian = findViewById(R.id.etRussian);
        etInformatics = findViewById(R.id.etInformatics);
        chipCity = findViewById(R.id.chipCity);
        chipBudget = findViewById(R.id.chipBudget);
        chipFormat = findViewById(R.id.chipFormat);

        InputFilter[] scoreFilters = {new ScoreInputFilter(), new InputFilter.LengthFilter(3)};
        etMath.setFilters(scoreFilters);
        etRussian.setFilters(scoreFilters);
        etInformatics.setFilters(scoreFilters);

        // Сумма баллов справа от «Мои баллы ЕГЭ» пересчитывается при вводе
        tvTotal = findViewById(R.id.tvTotal);
        TextWatcher totalWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateTotal();
            }
        };
        etMath.addTextChangedListener(totalWatcher);
        etRussian.addTextChangedListener(totalWatcher);
        etInformatics.addTextChangedListener(totalWatcher);

        // Нажатие на всю ячейку балла ставит курсор в поле
        findViewById(R.id.cellMath).setOnClickListener(v -> focus(etMath));
        findViewById(R.id.cellRussian).setOnClickListener(v -> focus(etRussian));
        findViewById(R.id.cellInformatics).setOnClickListener(v -> focus(etInformatics));

        if (savedInstanceState == null) {
            restoreFromPrefs();
        } else {
            selectedCity = savedInstanceState.getString(STATE_CITY);
            selectedForm = savedInstanceState.getString(STATE_FORM);
        }
        updateChips();
        updateTotal();

        chipCity.setOnClickListener(v -> loadCitiesAndShowDialog());
        chipFormat.setOnClickListener(v -> showFormatDialog());
        findViewById(R.id.btnFind).setOnClickListener(v -> onFindClicked());
        findViewById(R.id.btnProfile).setOnClickListener(this::showProfileMenu);

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                onFindClicked();
                return true;
            }
            return false;
        });
        etInformatics.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                onFindClicked();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_CITY, selectedCity);
        outState.putString(STATE_FORM, selectedForm);
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveToPrefs();
    }

    /** Подставляет баллы и фильтры, сохранённые в прошлый раз. */
    private void restoreFromPrefs() {
        setScore(etMath, UserPrefs.getMath(this));
        setScore(etRussian, UserPrefs.getRussian(this));
        setScore(etInformatics, UserPrefs.getInformatics(this));
        selectedCity = UserPrefs.getCity(this);
        selectedForm = UserPrefs.getForm(this);
        chipBudget.setChecked(UserPrefs.isBudgetOnly(this));
    }

    private void saveToPrefs() {
        UserPrefs.saveScores(this,
                ScoreInputFilter.parse(etMath.getText()),
                ScoreInputFilter.parse(etRussian.getText()),
                ScoreInputFilter.parse(etInformatics.getText()));
        UserPrefs.saveFilters(this, selectedCity, selectedForm, chipBudget.isChecked());
    }

    /** «Сумма: 245» — сумма введённых баллов (пустые поля считаются как 0). */
    private void updateTotal() {
        if (tvTotal == null) {
            return;
        }
        int total = Math.max(0, ScoreInputFilter.parse(etMath.getText()))
                + Math.max(0, ScoreInputFilter.parse(etRussian.getText()))
                + Math.max(0, ScoreInputFilter.parse(etInformatics.getText()));
        tvTotal.setText(getString(R.string.scores_total, total));
    }

    private static void setScore(EditText field, int score) {
        field.setText(score >= 0 ? String.valueOf(score) : "");
    }

    /** Текст чипов: «Город» / «Город: Москва», «Формат» / «Формат: очно». */
    private void updateChips() {
        chipCity.setText(selectedCity == null
                ? getString(R.string.chip_city)
                : getString(R.string.chip_city_selected, selectedCity));

        if (selectedForm == null) {
            chipFormat.setText(R.string.chip_format);
        } else {
            String form = getString(Program.FORM_FULL_TIME.equals(selectedForm)
                    ? R.string.form_full_time_lower : R.string.form_part_time_lower);
            chipFormat.setText(getString(R.string.chip_format_selected, form));
        }
    }

    /** Города берутся из базы в фоне, затем показывается диалог выбора. */
    private void loadCitiesAndShowDialog() {
        repository().getCities(cities -> {
            if (isAlive()) {
                showCityDialog(cities);
            }
        });
    }

    private void showCityDialog(List<String> cities) {
        String[] items = new String[cities.size() + 1];
        items[0] = getString(R.string.all_cities);
        int checked = 0;
        for (int i = 0; i < cities.size(); i++) {
            items[i + 1] = cities.get(i);
            if (cities.get(i).equals(selectedCity)) {
                checked = i + 1;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_city_title)
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    selectedCity = which == 0 ? null : items[which];
                    updateChips();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showFormatDialog() {
        String[] items = {
                getString(R.string.all_formats),
                getString(R.string.form_full_time),
                getString(R.string.form_part_time)
        };
        String[] values = {null, Program.FORM_FULL_TIME, Program.FORM_PART_TIME};
        int checked = 0;
        for (int i = 1; i < values.length; i++) {
            if (values[i].equals(selectedForm)) {
                checked = i;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_format_title)
                .setSingleChoiceItems(items, checked, (dialog, which) -> {
                    selectedForm = values[which];
                    updateChips();
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** Меню иконки профиля: переход в «Избранное» и «Сравнение». */
    private void showProfileMenu(android.view.View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenuInflater().inflate(R.menu.menu_profile, menu.getMenu());
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
                return true;
            } else if (item.getItemId() == R.id.action_compare) {
                startActivity(new Intent(this, CompareActivity.class));
                return true;
            }
            return false;
        });
        menu.show();
    }

    /**
     * Проверяет баллы и открывает экран результатов.
     * Пустое поле не роняет приложение: показываем подсказку и ставим фокус в пустое поле.
     */
    private void onFindClicked() {
        int math = ScoreInputFilter.parse(etMath.getText());
        int russian = ScoreInputFilter.parse(etRussian.getText());
        int informatics = ScoreInputFilter.parse(etInformatics.getText());

        EditText firstEmpty = math < 0 ? etMath
                : russian < 0 ? etRussian
                : informatics < 0 ? etInformatics
                : null;
        if (firstEmpty != null) {
            focus(firstEmpty);
            Snackbar.make(firstEmpty, R.string.error_fill_scores, Snackbar.LENGTH_LONG).show();
            return;
        }

        saveToPrefs();
        SearchQuery query = new SearchQuery(etSearch.getText().toString(), selectedCity,
                selectedForm, chipBudget.isChecked(), math, russian, informatics);
        Intent intent = new Intent(this, ResultsActivity.class);
        intent.putExtra(ResultsActivity.EXTRA_QUERY, query);
        startActivity(intent);
    }

    private void focus(EditText field) {
        field.requestFocus();
        field.setSelection(field.getText().length());
        android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        }
    }
}
