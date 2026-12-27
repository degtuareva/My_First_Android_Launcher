package com.example.myapplication.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.database.CalculationEntity;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<CalculationEntity> historyList;
    private final OnDeleteClickListener deleteListener;
    private final NumberFormat format;

    // Интерфейс для обработки нажатия на кнопку "Удалить"
    public interface OnDeleteClickListener {
        void onDeleteClick(CalculationEntity item);
    }

    public HistoryAdapter(List<CalculationEntity> historyList, OnDeleteClickListener deleteListener) {
        this.historyList = historyList;
        this.deleteListener = deleteListener;
        this.format = NumberFormat.getInstance(new Locale("ru", "RU"));
        this.format.setMaximumFractionDigits(0);
    }

    public void updateData(List<CalculationEntity> newData) {
        this.historyList = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Связываем адаптер с макетом одной карточки
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CalculationEntity item = historyList.get(position);

        // Форматируем сумму
        String formattedAmount = "Сумма: " + format.format(Double.parseDouble(item.getAmount())) + " ₽";
        holder.tvAmount.setText(formattedAmount);

        // Форматируем срок и ставку
        String details = item.getTermMonths() + " мес. • " + item.getAnnualRate() + "%";
        holder.tvDetails.setText(details);

        // Обработчик удаления
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDeleteClick(item));
    }

    @Override
    public int getItemCount() {
        return historyList != null ? historyList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAmount, tvDetails;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAmount = itemView.findViewById(R.id.tvHistoryAmount);
            tvDetails = itemView.findViewById(R.id.tvHistoryDetails);
            btnDelete = itemView.findViewById(R.id.btnDeleteHistory);
        }
    }
}