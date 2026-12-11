package com.example.podborvuzov.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.podborvuzov.R;
import com.example.podborvuzov.data.Program;
import com.example.podborvuzov.utils.Chance;
import com.example.podborvuzov.utils.ChanceCalculator;
import com.example.podborvuzov.utils.Formatters;

import java.util.ArrayList;
import java.util.List;

/**
 * Адаптер списка результатов поиска: карточка с названием, вузом, бейджем шанса
 * и строкой с проходным баллом и стоимостью/форматом.
 */
public class ProgramAdapter extends RecyclerView.Adapter<ProgramAdapter.ViewHolder> {

    public interface OnProgramClickListener {
        void onProgramClick(Program program);
    }

    private final List<Program> items = new ArrayList<>();
    private final int userScore;
    private final OnProgramClickListener listener;

    public ProgramAdapter(int userScore, OnProgramClickListener listener) {
        this.userScore = userScore;
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<Program> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_program, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Строка под названием. Показываем то, что важнее всего при данном шансе:
     *  высокий — бюджет и срок обучения (скорее всего пройдёт на бюджет);
     *  средний — стоимость платного обучения (запасной вариант);
     *  низкий  — только формат обучения.
     * Если платных мест нет (стоимость 0), вместо цены пишем «Бюджет».
     */
    static String buildMetaLine(Context ctx, Program p, Chance chance) {
        String sep = ctx.getString(R.string.meta_separator);
        StringBuilder sb = new StringBuilder(ctx.getString(R.string.meta_passing, p.getPassingScore()));
        String form = ctx.getString(p.isFullTime() ? R.string.form_full_time : R.string.form_part_time);
        String duration = ctx.getResources().getQuantityString(R.plurals.years,
                p.getDurationYears(), p.getDurationYears());

        switch (chance) {
            case HIGH:
                if (p.getBudgetPlaces() > 0) {
                    sb.append(sep).append(ctx.getString(R.string.meta_budget));
                } else {
                    sb.append(sep).append(ctx.getString(R.string.meta_paid, Formatters.money(p.getCostPerYear())));
                }
                sb.append(sep).append(duration);
                break;
            case MEDIUM:
                if (p.getCostPerYear() > 0) {
                    sb.append(sep).append(ctx.getString(R.string.meta_paid, Formatters.money(p.getCostPerYear())));
                } else {
                    sb.append(sep).append(ctx.getString(R.string.meta_budget)).append(sep).append(form);
                }
                break;
            case LOW:
            default:
                sb.append(sep).append(form);
                break;
        }
        return sb.toString();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvUniversity;
        private final TextView tvChance;
        private final TextView tvMeta;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvUniversity = itemView.findViewById(R.id.tvUniversity);
            tvChance = itemView.findViewById(R.id.tvChance);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            itemView.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && listener != null) {
                    listener.onProgramClick(items.get(pos));
                }
            });
        }

        void bind(Program p) {
            Context ctx = itemView.getContext();
            Chance chance = ChanceCalculator.evaluate(userScore, p.getPassingScore());

            tvName.setText(p.getName());
            tvUniversity.setText(ctx.getString(R.string.university_city, p.getUniversityName(), p.getCity()));
            tvChance.setText(chance.label);
            tvChance.setTextColor(ContextCompat.getColor(ctx, chance.color));
            tvChance.setBackgroundResource(chance.badgeBackground);
            tvMeta.setText(buildMetaLine(ctx, p, chance));
        }
    }
}
