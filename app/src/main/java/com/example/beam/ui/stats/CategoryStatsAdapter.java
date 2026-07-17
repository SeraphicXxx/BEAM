package com.example.beam.ui.stats;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.beam.R;
import com.example.beam.data.CategorySpending;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CategoryStatsAdapter extends RecyclerView.Adapter<CategoryStatsAdapter.ViewHolder> {

    private List<CategorySpending> spendings = new ArrayList<>();
    private double totalExpense = 0;

    public void setSpendings(List<CategorySpending> spendings) {
        this.spendings = spendings;
        this.totalExpense = 0;
        for (CategorySpending s : spendings) {
            totalExpense += s.total;
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_stats, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategorySpending spending = spendings.get(position);
        holder.tvName.setText(spending.category);
        holder.tvAmount.setText(String.format(Locale.getDefault(), "₱%.2f", spending.total));
        
        int progress = totalExpense > 0 ? (int) Math.round((spending.total / totalExpense) * 100) : 0;
        holder.progressBar.setProgress(progress);
        holder.tvPercentage.setText(String.format(Locale.getDefault(), "%d%%", progress));
        
        // Use brand colors for the accent line and progress bar
        int color;
        if (position % 3 == 0) {
            color = holder.itemView.getContext().getColor(R.color.pink_primary);
        } else if (position % 3 == 1) {
            color = holder.itemView.getContext().getColor(R.color.navy_professional);
        } else {
            color = holder.itemView.getContext().getColor(R.color.emerald_teal);
        }
        
        holder.viewAccent.setBackgroundColor(color);
        holder.progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(color));
    }

    @Override
    public int getItemCount() {
        return spendings.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount, tvPercentage;
        ProgressBar progressBar;
        View viewAccent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            tvAmount = itemView.findViewById(R.id.tvCategoryAmount);
            tvPercentage = itemView.findViewById(R.id.tvCategoryPercentage);
            progressBar = itemView.findViewById(R.id.pbCategory);
            viewAccent = itemView.findViewById(R.id.viewCategoryColor);
        }
    }
}