package com.example.podborvuzov.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.IntentCompat;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.podborvuzov.R;
import com.example.podborvuzov.adapter.LoadMoreAdapter;
import com.example.podborvuzov.adapter.ProgramAdapter;
import com.example.podborvuzov.data.Program;
import com.example.podborvuzov.data.SearchQuery;

import java.util.ArrayList;
import java.util.List;

/**
 * Экран «Результаты поиска»: «Найдено: N», список карточек, отсортированный по шансам,
 * и кнопка «Показать ещё» (порциями по PAGE_SIZE).
 * При повороте сохраняется, сколько карточек уже показано.
 */
public class ResultsActivity extends BaseActivity {

    public static final String EXTRA_QUERY = "extra_query";

    private static final int PAGE_SIZE = 5;
    private static final String STATE_SHOWN = "state_shown";

    private SearchQuery query;
    private final List<Program> allResults = new ArrayList<>();
    private int shownCount = PAGE_SIZE;

    private TextView tvFound;
    private TextView tvEmpty;
    private RecyclerView rvResults;
    private View progress;
    private ProgramAdapter programAdapter;
    private LoadMoreAdapter loadMoreAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        query = IntentCompat.getParcelableExtra(getIntent(), EXTRA_QUERY, SearchQuery.class);
        if (query == null) {
            finish();
            return;
        }
        if (savedInstanceState != null) {
            shownCount = savedInstanceState.getInt(STATE_SHOWN, PAGE_SIZE);
        }

        tvFound = findViewById(R.id.tvFound);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvResults = findViewById(R.id.rvResults);
        progress = findViewById(R.id.progress);

        programAdapter = new ProgramAdapter(query.getTotalScore(), this::openDetail);
        loadMoreAdapter = new LoadMoreAdapter(v -> showMore());
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(new ConcatAdapter(programAdapter, loadMoreAdapter));

        tvFound.setText(getString(R.string.found_count, 0));
        loadResults();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SHOWN, shownCount);
    }

    private void loadResults() {
        progress.setVisibility(View.VISIBLE);
        repository().search(query, results -> {
            if (!isAlive()) {
                return;
            }
            progress.setVisibility(View.GONE);
            allResults.clear();
            allResults.addAll(results);
            render();
        });
    }

    private void render() {
        tvFound.setText(getString(R.string.found_count, allResults.size()));
        if (allResults.isEmpty()) {
            rvResults.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }
        tvEmpty.setVisibility(View.GONE);
        rvResults.setVisibility(View.VISIBLE);

        int visible = Math.min(shownCount, allResults.size());
        programAdapter.setItems(allResults.subList(0, visible));
        loadMoreAdapter.setVisible(visible < allResults.size());
    }

    private void showMore() {
        shownCount += PAGE_SIZE;
        render();
    }

    private void openDetail(Program program) {
        Intent intent = new Intent(this, ProgramDetailActivity.class);
        intent.putExtra(ProgramDetailActivity.EXTRA_PROGRAM, program);
        intent.putExtra(ProgramDetailActivity.EXTRA_USER_SCORE, query.getTotalScore());
        startActivity(intent);
    }
}
