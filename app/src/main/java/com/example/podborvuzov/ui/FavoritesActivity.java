package com.example.podborvuzov.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.podborvuzov.R;
import com.example.podborvuzov.adapter.FavoriteAdapter;
import com.example.podborvuzov.data.Program;
import com.example.podborvuzov.utils.UserPrefs;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Экран «Избранное»: список сохранённых направлений со сроком подачи и статусом документов.
 * Сердце убирает направление (с возможностью отмены), нажатие на бейдж меняет статус.
 * Данные хранятся в SQLite и перечитываются в onResume.
 */
public class FavoritesActivity extends BaseActivity implements FavoriteAdapter.Listener {

    private FavoriteAdapter adapter;
    private TextView tvCount;
    private TextView tvEmpty;
    private RecyclerView rvFavorites;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvFavorites = findViewById(R.id.rvFavorites);

        adapter = new FavoriteAdapter(this);
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        rvFavorites.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        repository().getFavorites(list -> {
            if (isAlive()) {
                render(list);
            }
        });
    }

    private void render(List<Program> list) {
        tvCount.setText(getResources().getQuantityString(R.plurals.programs_count,
                list.size(), list.size()));
        adapter.setItems(list);
        boolean empty = list.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvFavorites.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onOpen(Program program) {
        Intent intent = new Intent(this, ProgramDetailActivity.class);
        intent.putExtra(ProgramDetailActivity.EXTRA_PROGRAM, program);
        intent.putExtra(ProgramDetailActivity.EXTRA_USER_SCORE, UserPrefs.getTotalScore(this));
        startActivity(intent);
    }

    /** Удаление по нажатию на сердце; в Snackbar можно отменить. */
    @Override
    public void onRemove(Program program) {
        String status = program.getFavoriteStatus() != null
                ? program.getFavoriteStatus() : Program.STATUS_NOT_STARTED;
        repository().removeFavorite(program.getId(), ok -> {
            if (!isAlive()) {
                return;
            }
            load();
            Snackbar.make(rvFavorites, R.string.removed_from_favorites, Snackbar.LENGTH_LONG)
                    .setAction(R.string.undo, v -> repository().addFavorite(program.getId(),
                            status, added -> {
                                if (isAlive()) {
                                    load();
                                }
                            }))
                    .show();
        });
    }

    /** Выбор статуса: «Не начато» или «Документы готовы». */
    @Override
    public void onStatusClick(Program program) {
        String[] labels = {getString(R.string.status_not_started), getString(R.string.status_ready)};
        String[] values = {Program.STATUS_NOT_STARTED, Program.STATUS_READY};
        int checked = Program.STATUS_READY.equals(program.getFavoriteStatus()) ? 1 : 0;

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_status_title)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    repository().updateFavoriteStatus(program.getId(), values[which], ok -> {
                        if (isAlive()) {
                            load();
                        }
                    });
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
