package com.example.expense_tracker;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class GroupedExpenseAdapter extends RecyclerView.Adapter<GroupedExpenseAdapter.ViewHolder> {

    private final List<CategorySummary> categorySummaries;
    private final Context context;

    public GroupedExpenseAdapter(Context context, List<CategorySummary> categorySummaries) {
        this.context = context;
        this.categorySummaries = categorySummaries;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.grouped_expense_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategorySummary summary = categorySummaries.get(position);

        holder.categoryName.setText(summary.getCategoryName());
        holder.transactionCount.setText(context.getString(R.string.transaction_count_label, summary.getTransactionCount()));

        NumberFormat format = NumberFormat.getCurrencyInstance();
        holder.totalAmount.setText(format.format(summary.getTotalAmount()));

        int iconResId = getIconForCategory(summary.getCategoryName());
        holder.categoryIcon.setImageResource(iconResId);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CategoryDetailActivity.class);
            intent.putExtra(CategoryDetailActivity.EXTRA_CATEGORY_NAME, summary.getCategoryName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return categorySummaries.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView categoryIcon;
        TextView categoryName;
        TextView transactionCount;
        TextView totalAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryIcon = itemView.findViewById(R.id.category_icon);
            categoryName = itemView.findViewById(R.id.category_name);
            transactionCount = itemView.findViewById(R.id.transaction_count);
            totalAmount = itemView.findViewById(R.id.total_amount);
        }
    }

    private int getIconForCategory(String categoryName) {
        switch (categoryName.toLowerCase()) {
            case "food":
            case "food & drink":
                return R.drawable.ic_food;
            case "shopping":
                return R.drawable.ic_shopping_bag;
            case "home":
                return R.drawable.ic_home;
            case "transport":
            case "transportation":
                return R.drawable.ic_transport;
            default:
                return R.drawable.ic_category;
        }
    }
}
