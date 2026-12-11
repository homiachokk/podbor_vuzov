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
import com.example.podborvuzov.utils.Formatters;

import java.util.ArrayList;
import java.util.List;

/**
 * Адаптер экрана «Избранное». Карточка: название, сердце (убрать), вуз,
 * «Подача до …» и бейдж статуса документов.
 */
public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.ViewHolder> {

    /** Порог «скоро дедлайн» в днях. */
    public static final int DEADLINE_WARNING_DAYS = 10;

    public interface Listener {
        void onOpen(Program program);

        void onRemove(Program program);

        void onStatusClick(Program program);
    }

    private final List<Program> items = new ArrayList<>();
    private final Listener listener;

    public FavoriteAdapter(Listener listener) {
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
                .inflate(R.layout.item_favorite, parent, false);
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

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvUniversity;
        private final TextView tvDeadline;
        private final TextView tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvUniversity = itemView.findViewById(R.id.tvUniversity);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            tvStatus = itemView.findViewById(R.id.tvStatus);

            itemView.setOnClickListener(v -> {
                Program p = current();
                if (p != null) listener.onOpen(p);
            });
            itemView.findViewById(R.id.btnHeart).setOnClickListener(v -> {
                Program p = current();
                if (p != null) listener.onRemove(p);
            });
            tvStatus.setOnClickListener(v -> {
                Program p = current();
                if (p != null) listener.onStatusClick(p);
            });
        }

        private Program current() {
            int pos = getBindingAdapterPosition();
            return pos == RecyclerView.NO_POSITION ? null : items.get(pos);
        }

        void bind(Program p) {
            Context ctx = itemView.getContext();
            tvName.setText(p.getName());
            tvUniversity.setText(p.getUniversityName());
            tvDeadline.setText(ctx.getString(R.string.submit_until,
                    Formatters.dayMonth(ctx, p.getDeadline())));
            bindStatus(ctx, p);
        }

        /**
         * Бейдж статуса:
         *  «Документы готовы» — зелёный (статус задал пользователь);
         *  «Срок истёк» — красный;
         *  «Осталось N дней» — жёлтый, если до дедлайна меньше 10 дней;
         *  «Не начато» — серая обводка.
         */
        private void bindStatus(Context ctx, Program p) {
            int days = Formatters.daysUntil(p.getDeadline());
            if (Program.STATUS_READY.equals(p.getFavoriteStatus())) {
                setBadge(ctx, ctx.getString(R.string.status_ready),
                        R.color.chance_high, R.drawable.bg_badge_high);
            } else if (days < 0) {
                setBadge(ctx, ctx.getString(R.string.status_expired),
                        R.color.chance_low, R.drawable.bg_badge_low);
            } else if (days == 0) {
                setBadge(ctx, ctx.getString(R.string.status_last_day),
                        R.color.chance_medium, R.drawable.bg_badge_medium);
            } else if (days < DEADLINE_WARNING_DAYS) {
                setBadge(ctx, ctx.getResources().getQuantityString(R.plurals.days_left, days, days),
                        R.color.chance_medium, R.drawable.bg_badge_medium);
            } else {
                setBadge(ctx, ctx.getString(R.string.status_not_started),
                        R.color.badge_outline_text, R.drawable.bg_badge_outline);
            }
        }

        private void setBadge(Context ctx, String text, int colorRes, int bgRes) {
            tvStatus.setText(text);
            tvStatus.setTextColor(ContextCompat.getColor(ctx, colorRes));
            tvStatus.setBackgroundResource(bgRes);
        }
    }
}
