package com.example.podborvuzov.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;

import com.example.podborvuzov.R;
import com.example.podborvuzov.data.Program;
import com.example.podborvuzov.data.ProgramRepository;
import com.example.podborvuzov.utils.Chance;
import com.example.podborvuzov.utils.ChanceCalculator;
import com.example.podborvuzov.utils.Formatters;
import com.example.podborvuzov.utils.UserPrefs;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

/**
 * Экран «Карточка направления»: сетка 2×2 (проходной, ваш балл, бюджетные места, стоимость),
 * сроки, экзамены, общежитие и кнопки «В избранное» / «Сравнить».
 * Направление приходит через Intent как Parcelable.
 */
public class ProgramDetailActivity extends BaseActivity {

    public static final String EXTRA_PROGRAM = "extra_program";
    public static final String EXTRA_USER_SCORE = "extra_user_score";

    private Program program;
    private boolean isFavorite;
    private MaterialButton btnFavorite;
    private View root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_program_detail);

        program = IntentCompat.getParcelableExtra(getIntent(), EXTRA_PROGRAM, Program.class);
        if (program == null) {
            finish();
            return;
        }
        int userScore = getIntent().getIntExtra(EXTRA_USER_SCORE, UserPrefs.getTotalScore(this));

        root = findViewById(android.R.id.content);
        btnFavorite = findViewById(R.id.btnFavorite);
        // Стрелку «назад» подключает BaseActivity

        bindProgram(userScore);

        btnFavorite.setOnClickListener(v -> toggleFavorite());
        findViewById(R.id.btnCompare).setOnClickListener(v -> addToCompare());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Состояние могло измениться на экране «Избранное» — перечитываем
        repository().isFavorite(program.getId(), fav -> {
            if (isAlive()) {
                isFavorite = fav;
                updateFavoriteButton();
            }
        });
    }

    private void bindProgram(int userScore) {
        String form = getString(program.isFullTime()
                ? R.string.form_full_time_long : R.string.form_part_time_long);

        ((TextView) findViewById(R.id.tvName)).setText(program.getName());
        ((TextView) findViewById(R.id.tvSubtitle)).setText(getString(R.string.detail_subtitle,
                program.getUniversityName(), program.getCity(), form));
        // Бейдж шанса под названием
        TextView tvChance = findViewById(R.id.tvChance);
        if (userScore >= 0) {
            Chance chance = ChanceCalculator.evaluate(userScore, program.getPassingScore());
            tvChance.setText(chance.label);
            tvChance.setTextColor(ContextCompat.getColor(this, chance.color));
            tvChance.setBackgroundResource(chance.badgeBackground);
        } else {
            tvChance.setVisibility(View.GONE);
        }

        ((TextView) findViewById(R.id.tvPassing)).setText(String.valueOf(program.getPassingScore()));
        ((TextView) findViewById(R.id.tvUserScore)).setText(userScore >= 0
                ? String.valueOf(userScore) : getString(R.string.no_value));
        ((TextView) findViewById(R.id.tvBudgetPlaces)).setText(String.valueOf(program.getBudgetPlaces()));
        ((TextView) findViewById(R.id.tvCost)).setText(Formatters.cost(this, program.getCostPerYear()));
        ((TextView) findViewById(R.id.tvDeadline)).setText(getString(R.string.deadline_until,
                Formatters.dayMonth(this, program.getDeadline())));
        ((TextView) findViewById(R.id.tvExams)).setText(program.getExams());
        ((TextView) findViewById(R.id.tvDorm)).setText(program.hasDorm()
                ? R.string.dorm_yes : R.string.dorm_no);
    }

    private void updateFavoriteButton() {
        btnFavorite.setText(isFavorite ? R.string.in_favorites : R.string.to_favorites);
    }

    private void toggleFavorite() {
        btnFavorite.setEnabled(false);
        // После записи перечитываем фактическое состояние из базы
        ProgramRepository.Callback<Boolean> done = ignored ->
                repository().isFavorite(program.getId(), fav -> {
                    if (!isAlive()) {
                        return;
                    }
                    btnFavorite.setEnabled(true);
                    isFavorite = fav;
                    updateFavoriteButton();
                    Snackbar.make(root, isFavorite ? R.string.added_to_favorites
                            : R.string.removed_from_favorites, Snackbar.LENGTH_SHORT).show();
                });
        if (isFavorite) {
            repository().removeFavorite(program.getId(), done);
        } else {
            repository().addFavorite(program.getId(), Program.STATUS_NOT_STARTED, done);
        }
    }

    /** Добавляет направление в сравнение (максимум 3) и открывает экран сравнения. */
    private void addToCompare() {
        repository().addToCompare(program.getId(), result -> {
            if (!isAlive()) {
                return;
            }
            if (result == ProgramRepository.COMPARE_FULL) {
                Snackbar.make(root, R.string.compare_full, Snackbar.LENGTH_LONG)
                        .setAction(R.string.open, v -> openCompare())
                        .show();
            } else {
                openCompare();
            }
        });
    }

    private void openCompare() {
        startActivity(new Intent(this, CompareActivity.class));
    }
}
