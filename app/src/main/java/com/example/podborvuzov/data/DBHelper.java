package com.example.podborvuzov.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Помощник SQLite: создаёт схему базы и при первом запуске заполняет её тестовыми данными.
 *
 * Таблицы:
 *  universities — вузы (название, город, общежитие, расстояние до дома);
 *  programs     — направления (проходной балл, бюджетные места, стоимость, формат, срок подачи...);
 *  favorites    — избранные направления и статус документов;
 *  compare_list — направления, добавленные к сравнению (не больше трёх).
 */
public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "podbor_vuzov.db";
    public static final int DB_VERSION = 2; // v2: без демо-избранного и демо-сравнения

    public static final String T_UNIVERSITIES = "universities";
    public static final String T_PROGRAMS = "programs";
    public static final String T_FAVORITES = "favorites";
    public static final String T_COMPARE = "compare_list";

    public static final String COL_ID = "_id";

    public static final String U_NAME = "name";
    public static final String U_CITY = "city";
    public static final String U_HAS_DORM = "has_dorm";
    public static final String U_DISTANCE = "distance_km";

    public static final String P_UNIVERSITY_ID = "university_id";
    public static final String P_NAME = "name";
    public static final String P_PASSING = "passing_score";
    public static final String P_BUDGET = "budget_places";
    public static final String P_COST = "cost_per_year";
    public static final String P_FORM = "study_form";
    public static final String P_DEADLINE = "deadline";
    public static final String P_EXAMS = "exams";
    public static final String P_DURATION = "duration_years";

    public static final String F_PROGRAM_ID = "program_id";
    public static final String F_STATUS = "status";
    public static final String F_ADDED_AT = "added_at";

    public static final String C_PROGRAM_ID = "program_id";
    public static final String C_ADDED_AT = "added_at";

    public DBHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    /** Вызывается один раз при создании файла базы (уже внутри транзакции). */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_UNIVERSITIES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + U_NAME + " TEXT NOT NULL, "
                + U_CITY + " TEXT NOT NULL, "
                + U_HAS_DORM + " INTEGER NOT NULL DEFAULT 0, "
                + U_DISTANCE + " INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE " + T_PROGRAMS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + P_UNIVERSITY_ID + " INTEGER NOT NULL REFERENCES "
                + T_UNIVERSITIES + "(" + COL_ID + ") ON DELETE CASCADE, "
                + P_NAME + " TEXT NOT NULL, "
                + P_PASSING + " INTEGER NOT NULL, "
                + P_BUDGET + " INTEGER NOT NULL DEFAULT 0, "
                + P_COST + " INTEGER NOT NULL DEFAULT 0, "
                + P_FORM + " TEXT NOT NULL, "
                + P_DEADLINE + " TEXT NOT NULL, "
                + P_EXAMS + " TEXT NOT NULL, "
                + P_DURATION + " INTEGER NOT NULL DEFAULT 4)");

        db.execSQL("CREATE TABLE " + T_FAVORITES + " ("
                + F_PROGRAM_ID + " INTEGER PRIMARY KEY REFERENCES "
                + T_PROGRAMS + "(" + COL_ID + ") ON DELETE CASCADE, "
                + F_STATUS + " TEXT NOT NULL DEFAULT '" + Program.STATUS_NOT_STARTED + "', "
                + F_ADDED_AT + " INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE " + T_COMPARE + " ("
                + C_PROGRAM_ID + " INTEGER PRIMARY KEY REFERENCES "
                + T_PROGRAMS + "(" + COL_ID + ") ON DELETE CASCADE, "
                + C_ADDED_AT + " INTEGER NOT NULL)");

        db.execSQL("CREATE INDEX idx_programs_university ON "
                + T_PROGRAMS + "(" + P_UNIVERSITY_ID + ")");

        TestDataSeeder.seed(db);
    }

    /** Учебный проект: при смене версии схемы просто пересоздаём базу. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_COMPARE);
        db.execSQL("DROP TABLE IF EXISTS " + T_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + T_PROGRAMS);
        db.execSQL("DROP TABLE IF EXISTS " + T_UNIVERSITIES);
        onCreate(db);
    }
}
