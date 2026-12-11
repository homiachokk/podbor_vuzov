package com.example.podborvuzov.utils;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Потоки приложения: один фоновый поток для базы данных (запросы выполняются
 * последовательно, без гонок) и Handler главного потока для обновления UI.
 * Заменяет устаревший AsyncTask.
 */
public final class AppExecutors {

    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private AppExecutors() {
    }

    public static ExecutorService db() {
        return DB_EXECUTOR;
    }

    public static void main(Runnable runnable) {
        MAIN_HANDLER.post(runnable);
    }
}
