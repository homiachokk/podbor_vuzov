package com.example.podborvuzov.data;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Модель направления подготовки вместе с данными вуза (результат JOIN двух таблиц).
 * Реализует Parcelable, чтобы передавать объект между экранами через Intent.putExtra.
 */
public class Program implements Parcelable {

    /** Форматы обучения в том виде, в каком они хранятся в базе. */
    public static final String FORM_FULL_TIME = "full_time";
    public static final String FORM_PART_TIME = "part_time";

    /** Статусы подачи документов для избранного. */
    public static final String STATUS_NOT_STARTED = "not_started";
    public static final String STATUS_READY = "ready";

    private final long id;
    private final long universityId;
    private final String name;
    private final String universityName;
    private final String city;
    private final int passingScore;
    private final int budgetPlaces;
    /** Стоимость обучения в год, руб. 0 — платного обучения нет (только бюджет). */
    private final int costPerYear;
    private final String studyForm;
    /** Срок подачи документов в формате yyyy-MM-dd. */
    private final String deadline;
    private final String exams;
    private final int durationYears;
    private final boolean hasDorm;
    private final int distanceKm;
    /** Статус документов; заполнен только для направлений из избранного. */
    @Nullable
    private String favoriteStatus;

    public Program(long id, long universityId, String name, String universityName, String city,
                   int passingScore, int budgetPlaces, int costPerYear, String studyForm,
                   String deadline, String exams, int durationYears, boolean hasDorm,
                   int distanceKm) {
        this.id = id;
        this.universityId = universityId;
        this.name = name;
        this.universityName = universityName;
        this.city = city;
        this.passingScore = passingScore;
        this.budgetPlaces = budgetPlaces;
        this.costPerYear = costPerYear;
        this.studyForm = studyForm;
        this.deadline = deadline;
        this.exams = exams;
        this.durationYears = durationYears;
        this.hasDorm = hasDorm;
        this.distanceKm = distanceKm;
    }

    protected Program(Parcel in) {
        id = in.readLong();
        universityId = in.readLong();
        name = in.readString();
        universityName = in.readString();
        city = in.readString();
        passingScore = in.readInt();
        budgetPlaces = in.readInt();
        costPerYear = in.readInt();
        studyForm = in.readString();
        deadline = in.readString();
        exams = in.readString();
        durationYears = in.readInt();
        hasDorm = in.readByte() != 0;
        distanceKm = in.readInt();
        favoriteStatus = in.readString();
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeLong(universityId);
        dest.writeString(name);
        dest.writeString(universityName);
        dest.writeString(city);
        dest.writeInt(passingScore);
        dest.writeInt(budgetPlaces);
        dest.writeInt(costPerYear);
        dest.writeString(studyForm);
        dest.writeString(deadline);
        dest.writeString(exams);
        dest.writeInt(durationYears);
        dest.writeByte((byte) (hasDorm ? 1 : 0));
        dest.writeInt(distanceKm);
        dest.writeString(favoriteStatus);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Program> CREATOR = new Creator<Program>() {
        @Override
        public Program createFromParcel(Parcel in) {
            return new Program(in);
        }

        @Override
        public Program[] newArray(int size) {
            return new Program[size];
        }
    };

    public long getId() { return id; }
    public long getUniversityId() { return universityId; }
    public String getName() { return name; }
    public String getUniversityName() { return universityName; }
    public String getCity() { return city; }
    public int getPassingScore() { return passingScore; }
    public int getBudgetPlaces() { return budgetPlaces; }
    public int getCostPerYear() { return costPerYear; }
    public String getStudyForm() { return studyForm; }
    public String getDeadline() { return deadline; }
    public String getExams() { return exams; }
    public int getDurationYears() { return durationYears; }
    public boolean hasDorm() { return hasDorm; }
    public int getDistanceKm() { return distanceKm; }

    public boolean isFullTime() {
        return FORM_FULL_TIME.equals(studyForm);
    }

    @Nullable
    public String getFavoriteStatus() { return favoriteStatus; }

    public void setFavoriteStatus(@Nullable String favoriteStatus) {
        this.favoriteStatus = favoriteStatus;
    }
}
