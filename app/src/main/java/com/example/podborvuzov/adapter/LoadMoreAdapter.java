package com.example.podborvuzov.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.podborvuzov.R;

/**
 * Подвал списка с кнопкой «Показать ещё». Подключается к ProgramAdapter через ConcatAdapter,
 * поэтому кнопка прокручивается вместе с карточками, как на макете.
 */
public class LoadMoreAdapter extends RecyclerView.Adapter<LoadMoreAdapter.ViewHolder> {

    private final View.OnClickListener onClick;
    private boolean visible;

    public LoadMoreAdapter(View.OnClickListener onClick) {
        this.onClick = onClick;
    }

    /** Показывает или скрывает подвал (0 или 1 элемент в списке). */
    public void setVisible(boolean visible) {
        if (this.visible == visible) {
            return;
        }
        this.visible = visible;
        if (visible) {
            notifyItemInserted(0);
        } else {
            notifyItemRemoved(0);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_load_more, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.button.setOnClickListener(onClick);
    }

    @Override
    public int getItemCount() {
        return visible ? 1 : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final View button;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            button = itemView.findViewById(R.id.btnShowMore);
        }
    }
}
