package com.example.podborvuzov.data;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.example.podborvuzov.utils.Formatters;

import java.util.Calendar;

/**
 * Заполняет базу тестовыми данными при первом запуске: 5 вузов и 15 направлений.
 *
 * Данные подобраны под баллы из макета (78 + 85 + 82 = 245), чтобы сразу были видны
 * все три уровня шанса. Сроки подачи вычисляются от текущей даты, поэтому
 * они всегда в будущем, а у одного направления до конца подачи 9 дней
 * (если добавить его в избранное, будет виден жёлтый бейдж «Осталось 9 дней»).
 * Избранное и сравнение изначально пустые — их заполняет сам пользователь.
 */
final class TestDataSeeder {

    private static final String EXAMS_IT = "Математика, русский, информатика";

    private TestDataSeeder() {
    }

    static void seed(SQLiteDatabase db) {
        String jul20 = nextOccurrence(Calendar.JULY, 20);
        String jul25 = nextOccurrence(Calendar.JULY, 25);
        String jul30 = nextOccurrence(Calendar.JULY, 30);
        String aug1 = nextOccurrence(Calendar.AUGUST, 1);
        String in9days = daysFromToday(9);

        // Последний параметр — расстояние от дома абитуриента до вуза, км.
        // В тестовых данных считаем, что абитуриент живёт в Москве.
        long uniA = insertUniversity(db, "Университет А", "Москва", true, 12);
        long uniB = insertUniversity(db, "Университет Б", "Москва", false, 35);
        long colV = insertUniversity(db, "Колледж В", "Казань", true, 820);
        long uniG = insertUniversity(db, "Университет Г", "Санкт-Петербург", true, 710);
        long instD = insertUniversity(db, "Институт Д", "Екатеринбург", true, 1790);

        // Университет А, Москва
        insertProgram(db, uniA, "Прикладная информатика", 240, 25, 0,
                Program.FORM_FULL_TIME, jul25, 4);
        insertProgram(db, uniA, "Информатика и вычислительная техника", 236, 30, 290000,
                Program.FORM_FULL_TIME, jul25, 4);
        insertProgram(db, uniA, "Бизнес-информатика", 228, 15, 260000,
                Program.FORM_PART_TIME, jul25, 5);

        // Университет Б, Москва
        insertProgram(db, uniB, "Программная инженерия", 252, 40, 310000,
                Program.FORM_FULL_TIME, in9days, 4);
        insertProgram(db, uniB, "Информационная безопасность", 264, 20, 330000,
                Program.FORM_FULL_TIME, jul20, 5);
        insertProgram(db, uniB, "Анализ данных", 249, 18, 295000,
                Program.FORM_FULL_TIME, jul20, 4);

        // Колледж В, Казань
        insertProgram(db, colV, "Информационные системы", 281, 30, 180000,
                Program.FORM_FULL_TIME, aug1, 4);
        insertProgram(db, colV, "Сетевое администрирование", 230, 25, 120000,
                Program.FORM_FULL_TIME, aug1, 3);
        // Только платные места — чтобы было видно работу фильтра «Бюджет»
        insertProgram(db, colV, "Веб-разработка", 238, 0, 150000,
                Program.FORM_PART_TIME, aug1, 3);

        // Университет Г, Санкт-Петербург
        insertProgram(db, uniG, "Прикладная математика и информатика", 270, 35, 390000,
                Program.FORM_FULL_TIME, jul20, 4);
        insertProgram(db, uniG, "Математическое обеспечение информационных систем", 246, 28,
                350000, Program.FORM_FULL_TIME, jul20, 4);
        insertProgram(db, uniG, "Компьютерная безопасность", 285, 15, 420000,
                Program.FORM_FULL_TIME, jul20, 5);

        // Институт Д, Екатеринбург
        insertProgram(db, instD, "Программная инженерия", 232, 45, 240000,
                Program.FORM_FULL_TIME, jul30, 4);
        insertProgram(db, instD, "Интеллектуальные системы", 242, 30, 230000,
                Program.FORM_FULL_TIME, jul30, 4);
        insertProgram(db, instD, "Фундаментальная информатика", 255, 20, 250000,
                Program.FORM_PART_TIME, jul30, 4);
    }

    private static long insertUniversity(SQLiteDatabase db, String name, String city,
                                         boolean hasDorm, int distanceKm) {
        ContentValues v = new ContentValues();
        v.put(DBHelper.U_NAME, name);
        v.put(DBHelper.U_CITY, city);
        v.put(DBHelper.U_HAS_DORM, hasDorm ? 1 : 0);
        v.put(DBHelper.U_DISTANCE, distanceKm);
        return db.insert(DBHelper.T_UNIVERSITIES, null, v);
    }

    private static long insertProgram(SQLiteDatabase db, long universityId, String name,
                                      int passing, int budgetPlaces, int cost, String form,
                                      String deadline, int durationYears) {
        ContentValues v = new ContentValues();
        v.put(DBHelper.P_UNIVERSITY_ID, universityId);
        v.put(DBHelper.P_NAME, name);
        v.put(DBHelper.P_PASSING, passing);
        v.put(DBHelper.P_BUDGET, budgetPlaces);
        v.put(DBHelper.P_COST, cost);
        v.put(DBHelper.P_FORM, form);
        v.put(DBHelper.P_DEADLINE, deadline);
        v.put(DBHelper.P_EXAMS, EXAMS_IT);
        v.put(DBHelper.P_DURATION, durationYears);
        return db.insert(DBHelper.T_PROGRAMS, null, v);
    }

    /** Ближайшая будущая дата с указанными месяцем и днём (в этом или следующем году). */
    private static String nextOccurrence(int month, int day) {
        Calendar today = Formatters.today();
        Calendar c = (Calendar) today.clone();
        c.set(Calendar.MONTH, month);
        c.set(Calendar.DAY_OF_MONTH, day);
        if (c.before(today)) {
            c.add(Calendar.YEAR, 1);
        }
        return Formatters.toIso(c);
    }

    private static String daysFromToday(int days) {
        Calendar c = Formatters.today();
        c.add(Calendar.DAY_OF_MONTH, days);
        return Formatters.toIso(c);
    }
}
