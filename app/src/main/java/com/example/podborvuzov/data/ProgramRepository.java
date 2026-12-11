package com.example.podborvuzov.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.podborvuzov.utils.AppExecutors;
import com.example.podborvuzov.utils.Chance;
import com.example.podborvuzov.utils.ChanceCalculator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Единая точка доступа к данным. Все запросы к SQLite выполняются в фоновом потоке
 * (AppExecutors.db()), а результат возвращается в главный поток через колбэк.
 * Экраны никогда не обращаются к базе напрямую.
 */
public final class ProgramRepository {

    private static final String TAG = "ProgramRepository";

    /** Максимум направлений в сравнении. */
    public static final int MAX_COMPARE = 3;

    /** Коды результата добавления в сравнение. */
    public static final int COMPARE_ADDED = 0;
    public static final int COMPARE_ALREADY = 1;
    public static final int COMPARE_FULL = 2;

    private static final Locale RU = new Locale("ru");

    /** Общая часть SELECT: направление + данные вуза. */
    private static final String BASE_SELECT = "SELECT "
            + "p." + DBHelper.COL_ID + " AS p_id, "
            + "p." + DBHelper.P_UNIVERSITY_ID + " AS p_university_id, "
            + "p." + DBHelper.P_NAME + " AS p_name, "
            + "p." + DBHelper.P_PASSING + ", "
            + "p." + DBHelper.P_BUDGET + ", "
            + "p." + DBHelper.P_COST + ", "
            + "p." + DBHelper.P_FORM + ", "
            + "p." + DBHelper.P_DEADLINE + ", "
            + "p." + DBHelper.P_EXAMS + ", "
            + "p." + DBHelper.P_DURATION + ", "
            + "u." + DBHelper.U_NAME + " AS u_name, "
            + "u." + DBHelper.U_CITY + ", "
            + "u." + DBHelper.U_HAS_DORM + ", "
            + "u." + DBHelper.U_DISTANCE
            + " FROM " + DBHelper.T_PROGRAMS + " p"
            + " JOIN " + DBHelper.T_UNIVERSITIES + " u ON u." + DBHelper.COL_ID
            + " = p." + DBHelper.P_UNIVERSITY_ID;

    /** Колбэк, вызываемый в главном потоке. */
    public interface Callback<T> {
        void onResult(T result);
    }

    /** Действие с базой, выполняемое в фоновом потоке. */
    private interface DbTask<T> {
        T run(SQLiteDatabase db);
    }

    private static volatile ProgramRepository instance;
    private final DBHelper helper;

    private ProgramRepository(Context context) {
        helper = new DBHelper(context);
    }

    public static ProgramRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (ProgramRepository.class) {
                if (instance == null) {
                    instance = new ProgramRepository(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    // ---------------------------------------------------------------- Поиск

    /**
     * Поиск направлений. Фильтры города, формата и бюджета применяются в SQL,
     * текстовый поиск — в Java (LIKE в SQLite не умеет без учёта регистра для кириллицы).
     * Результат отсортирован по шансам: сначала высокий, затем средний, затем низкий;
     * внутри группы — по запасу баллов (больше запас — выше).
     */
    public void search(@NonNull SearchQuery query, @NonNull Callback<List<Program>> callback) {
        execute(db -> {
            StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1 = 1");
            List<String> args = new ArrayList<>();
            if (query.getCity() != null) {
                sql.append(" AND u.").append(DBHelper.U_CITY).append(" = ?");
                args.add(query.getCity());
            }
            if (query.getStudyForm() != null) {
                sql.append(" AND p.").append(DBHelper.P_FORM).append(" = ?");
                args.add(query.getStudyForm());
            }
            if (query.isBudgetOnly()) {
                sql.append(" AND p.").append(DBHelper.P_BUDGET).append(" > 0");
            }

            List<Program> all = queryPrograms(db, sql.toString(), args.toArray(new String[0]));

            String needle = normalize(query.getText());
            List<Program> result = new ArrayList<>();
            for (Program p : all) {
                if (needle.isEmpty()
                        || normalize(p.getName()).contains(needle)
                        || normalize(p.getUniversityName()).contains(needle)
                        || normalize(p.getCity()).contains(needle)) {
                    result.add(p);
                }
            }
            sortByChance(result, query.getTotalScore());
            return result;
        }, new ArrayList<>(), callback);
    }

    /** Список городов для диалога фильтра «Город». */
    public void getCities(@NonNull Callback<List<String>> callback) {
        execute(db -> {
            List<String> cities = new ArrayList<>();
            try (Cursor c = db.rawQuery("SELECT DISTINCT " + DBHelper.U_CITY + " FROM "
                    + DBHelper.T_UNIVERSITIES + " ORDER BY " + DBHelper.U_CITY, null)) {
                while (c.moveToNext()) {
                    cities.add(c.getString(0));
                }
            }
            return cities;
        }, new ArrayList<>(), callback);
    }

    // ---------------------------------------------------------------- Избранное

    public void getFavorites(@NonNull Callback<List<Program>> callback) {
        execute(db -> queryPrograms(db, BASE_SELECT.replace(" FROM ",
                        ", f." + DBHelper.F_STATUS + " AS fav_status FROM ")
                        + " JOIN " + DBHelper.T_FAVORITES + " f ON f." + DBHelper.F_PROGRAM_ID
                        + " = p." + DBHelper.COL_ID
                        + " ORDER BY f." + DBHelper.F_ADDED_AT,
                null), new ArrayList<>(), callback);
    }

    public void isFavorite(long programId, @NonNull Callback<Boolean> callback) {
        execute(db -> DatabaseUtils.queryNumEntries(db, DBHelper.T_FAVORITES,
                DBHelper.F_PROGRAM_ID + " = ?", new String[]{String.valueOf(programId)}) > 0,
                false, callback);
    }

    public void addFavorite(long programId, @NonNull String status,
                            @Nullable Callback<Boolean> callback) {
        execute(db -> {
            ContentValues v = new ContentValues();
            v.put(DBHelper.F_PROGRAM_ID, programId);
            v.put(DBHelper.F_STATUS, status);
            v.put(DBHelper.F_ADDED_AT, System.currentTimeMillis());
            return db.insertWithOnConflict(DBHelper.T_FAVORITES, null, v,
                    SQLiteDatabase.CONFLICT_IGNORE) != -1;
        }, false, callback);
    }

    public void removeFavorite(long programId, @Nullable Callback<Boolean> callback) {
        execute(db -> db.delete(DBHelper.T_FAVORITES, DBHelper.F_PROGRAM_ID + " = ?",
                new String[]{String.valueOf(programId)}) > 0, false, callback);
    }

    public void updateFavoriteStatus(long programId, @NonNull String status,
                                     @Nullable Callback<Boolean> callback) {
        execute(db -> {
            ContentValues v = new ContentValues();
            v.put(DBHelper.F_STATUS, status);
            return db.update(DBHelper.T_FAVORITES, v, DBHelper.F_PROGRAM_ID + " = ?",
                    new String[]{String.valueOf(programId)}) > 0;
        }, false, callback);
    }

    // ---------------------------------------------------------------- Сравнение

    public void getCompareList(@NonNull Callback<List<Program>> callback) {
        execute(db -> queryPrograms(db, BASE_SELECT
                        + " JOIN " + DBHelper.T_COMPARE + " c ON c." + DBHelper.C_PROGRAM_ID
                        + " = p." + DBHelper.COL_ID
                        + " ORDER BY c." + DBHelper.C_ADDED_AT,
                null), new ArrayList<>(), callback);
    }

    /**
     * Добавляет направление в сравнение. Проверка «уже есть» и «больше трёх нельзя»
     * выполняется в одной транзакции, чтобы два быстрых нажатия не добавили лишнее.
     */
    public void addToCompare(long programId, @NonNull Callback<Integer> callback) {
        execute(db -> {
            db.beginTransaction();
            try {
                String[] idArg = {String.valueOf(programId)};
                if (DatabaseUtils.queryNumEntries(db, DBHelper.T_COMPARE,
                        DBHelper.C_PROGRAM_ID + " = ?", idArg) > 0) {
                    return COMPARE_ALREADY;
                }
                if (DatabaseUtils.queryNumEntries(db, DBHelper.T_COMPARE) >= MAX_COMPARE) {
                    return COMPARE_FULL;
                }
                ContentValues v = new ContentValues();
                v.put(DBHelper.C_PROGRAM_ID, programId);
                v.put(DBHelper.C_ADDED_AT, System.currentTimeMillis());
                db.insert(DBHelper.T_COMPARE, null, v);
                db.setTransactionSuccessful();
                return COMPARE_ADDED;
            } finally {
                db.endTransaction();
            }
        }, COMPARE_FULL, callback);
    }

    public void removeFromCompare(long programId, @Nullable Callback<Boolean> callback) {
        execute(db -> db.delete(DBHelper.T_COMPARE, DBHelper.C_PROGRAM_ID + " = ?",
                new String[]{String.valueOf(programId)}) > 0, false, callback);
    }

    // ---------------------------------------------------------------- Вспомогательное

    /**
     * Запускает задачу в фоне и возвращает результат в главный поток.
     * При ошибке базы приложение не падает: в колбэк уходит значение по умолчанию.
     */
    private <T> void execute(DbTask<T> task, T fallback, @Nullable Callback<T> callback) {
        AppExecutors.db().execute(() -> {
            T result;
            try {
                result = task.run(helper.getWritableDatabase());
            } catch (Exception e) {
                Log.e(TAG, "Ошибка работы с базой", e);
                result = fallback;
            }
            final T finalResult = result;
            if (callback != null) {
                AppExecutors.main(() -> callback.onResult(finalResult));
            }
        });
    }

    private static List<Program> queryPrograms(SQLiteDatabase db, String sql,
                                               @Nullable String[] args) {
        List<Program> list = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, args)) {
            int favIdx = c.getColumnIndex("fav_status");
            while (c.moveToNext()) {
                Program p = new Program(
                        c.getLong(c.getColumnIndexOrThrow("p_id")),
                        c.getLong(c.getColumnIndexOrThrow("p_university_id")),
                        c.getString(c.getColumnIndexOrThrow("p_name")),
                        c.getString(c.getColumnIndexOrThrow("u_name")),
                        c.getString(c.getColumnIndexOrThrow(DBHelper.U_CITY)),
                        c.getInt(c.getColumnIndexOrThrow(DBHelper.P_PASSING)),
                        c.getInt(c.getColumnIndexOrThrow(DBHelper.P_BUDGET)),
                        c.getInt(c.getColumnIndexOrThrow(DBHelper.P_COST)),
                        c.getString(c.getColumnIndexOrThrow(DBHelper.P_FORM)),
                        c.getString(c.getColumnIndexOrThrow(DBHelper.P_DEADLINE)),
                        c.getString(c.getColumnIndexOrThrow(DBHelper.P_EXAMS)),
                        c.getInt(c.getColumnIndexOrThrow(DBHelper.P_DURATION)),
                        c.getInt(c.getColumnIndexOrThrow(DBHelper.U_HAS_DORM)) != 0,
                        c.getInt(c.getColumnIndexOrThrow(DBHelper.U_DISTANCE)));
                if (favIdx >= 0 && !c.isNull(favIdx)) {
                    p.setFavoriteStatus(c.getString(favIdx));
                }
                list.add(p);
            }
        }
        return list;
    }

    /** Сортировка: высокий → средний → низкий шанс; внутри — по запасу баллов. */
    private static void sortByChance(List<Program> list, int userScore) {
        Collections.sort(list, (a, b) -> {
            Chance ca = ChanceCalculator.evaluate(userScore, a.getPassingScore());
            Chance cb = ChanceCalculator.evaluate(userScore, b.getPassingScore());
            if (ca != cb) {
                return Integer.compare(ca.ordinal(), cb.ordinal());
            }
            // Чем ниже проходной, тем больше запас баллов у абитуриента
            return Integer.compare(a.getPassingScore(), b.getPassingScore());
        });
    }

    /** Нижний регистр и «ё» → «е», чтобы поиск «москва» находил «Москва». */
    private static String normalize(@Nullable String s) {
        return s == null ? "" : s.toLowerCase(RU).replace('ё', 'е').trim();
    }
}
