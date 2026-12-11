package com.example.podborvuzov.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.podborvuzov.R;
import com.example.podborvuzov.data.ProgramRepository;

/**
 * Базовый класс экранов:
 *  - включает отрисовку «от края до края» с тёмными системными панелями и сам добавляет
 *    отступы под статус-бар, панель навигации и клавиатуру (иначе на Android 15+
 *    шапка экрана уезжает под статус-бар);
 *  - подключает стрелку «назад» (R.id.btnBack), если она есть в разметке;
 *  - даёт доступ к репозиторию и проверку «экран ещё жив».
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        ViewGroup content = findViewById(android.R.id.content);
        if (content != null && content.getChildCount() > 0) {
            applySystemInsets(content.getChildAt(0));
        }
        View back = findViewById(R.id.btnBack);
        if (back != null) {
            back.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }
    }

    /** Добавляет к собственным отступам корня размеры системных панелей и клавиатуры. */
    private static void applySystemInsets(View root) {
        final int left = root.getPaddingLeft();
        final int top = root.getPaddingTop();
        final int right = root.getPaddingRight();
        final int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(left + bars.left, top + bars.top, right + bars.right,
                    bottom + Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }

    protected ProgramRepository repository() {
        return ProgramRepository.getInstance(this);
    }

    protected boolean isAlive() {
        return !isFinishing() && !isDestroyed();
    }
}
