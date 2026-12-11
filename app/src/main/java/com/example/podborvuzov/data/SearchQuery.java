package com.example.podborvuzov.data;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Параметры поиска с главного экрана: текст, фильтры-чипы и баллы ЕГЭ.
 * Передаётся в ResultsActivity через Intent как Parcelable.
 */
public class SearchQuery implements Parcelable {

    private final String text;
    @Nullable private final String city;
    @Nullable private final String studyForm;
    private final boolean budgetOnly;
    private final int mathScore;
    private final int russianScore;
    private final int informaticsScore;

    public SearchQuery(String text, @Nullable String city, @Nullable String studyForm,
                       boolean budgetOnly, int mathScore, int russianScore, int informaticsScore) {
        this.text = text == null ? "" : text.trim();
        this.city = city;
        this.studyForm = studyForm;
        this.budgetOnly = budgetOnly;
        this.mathScore = mathScore;
        this.russianScore = russianScore;
        this.informaticsScore = informaticsScore;
    }

    protected SearchQuery(Parcel in) {
        text = in.readString();
        city = in.readString();
        studyForm = in.readString();
        budgetOnly = in.readByte() != 0;
        mathScore = in.readInt();
        russianScore = in.readInt();
        informaticsScore = in.readInt();
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(text);
        dest.writeString(city);
        dest.writeString(studyForm);
        dest.writeByte((byte) (budgetOnly ? 1 : 0));
        dest.writeInt(mathScore);
        dest.writeInt(russianScore);
        dest.writeInt(informaticsScore);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<SearchQuery> CREATOR = new Creator<SearchQuery>() {
        @Override
        public SearchQuery createFromParcel(Parcel in) {
            return new SearchQuery(in);
        }

        @Override
        public SearchQuery[] newArray(int size) {
            return new SearchQuery[size];
        }
    };

    public String getText() { return text; }
    @Nullable public String getCity() { return city; }
    @Nullable public String getStudyForm() { return studyForm; }
    public boolean isBudgetOnly() { return budgetOnly; }

    /** Сумма баллов по трём предметам — с ней сравнивается проходной балл. */
    public int getTotalScore() {
        return mathScore + russianScore + informaticsScore;
    }
}
