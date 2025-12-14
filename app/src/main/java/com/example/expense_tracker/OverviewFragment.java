package com.example.expense_tracker;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OverviewFragment extends Fragment {

    private static final String TAG = "OverviewFragment";

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private PieChart pieChart;
    private RecyclerView groupedExpensesRecyclerView;
    private GroupedExpenseAdapter adapter;
    private final List<CategorySummary> categorySummaries = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_overview, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        pieChart = view.findViewById(R.id.pie_chart);
        groupedExpensesRecyclerView = view.findViewById(R.id.grouped_expenses_recycler_view);
        groupedExpensesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new GroupedExpenseAdapter(getContext(), categorySummaries);
        groupedExpensesRecyclerView.setAdapter(adapter);

        pieChart.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(Entry e, Highlight h) {
                if (e instanceof PieEntry) {
                    PieEntry pieEntry = (PieEntry) e;
                    String categoryName = pieEntry.getLabel();

                    Intent intent = new Intent(getActivity(), CategoryDetailActivity.class);
                    intent.putExtra(CategoryDetailActivity.EXTRA_CATEGORY_NAME, categoryName);
                    startActivity(intent);
                }
            }

            @Override
            public void onNothingSelected() {
                // Do nothing
            }
        });

        fetchExpenses();

        return view;
    }

    private void fetchExpenses() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        db.collection("users").document(currentUser.getUid()).collection("expenses")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        processExpenses(task.getResult());
                    } else {
                        Log.w(TAG, "Error getting documents.", task.getException());
                    }
                });
    }

    private void processExpenses(Iterable<QueryDocumentSnapshot> documents) {
        Map<String, CategorySummary> summaryMap = new HashMap<>();
        double grandTotal = 0;

        for (QueryDocumentSnapshot document : documents) {
            Expense expense = document.toObject(Expense.class);
            grandTotal += expense.getAmount();

            String category = expense.getCategory();
            if (summaryMap.containsKey(category)) {
                summaryMap.get(category).addAmount(expense.getAmount());
                summaryMap.get(category).incrementCount();
            } else {
                summaryMap.put(category, new CategorySummary(category, expense.getAmount(), 1));
            }
        }

        categorySummaries.clear();
        categorySummaries.addAll(summaryMap.values());
        adapter.notifyDataSetChanged();

        setupPieChart(summaryMap, grandTotal);
    }

    private void setupPieChart(Map<String, CategorySummary> summaryMap, double grandTotal) {
        List<PieEntry> entries = new ArrayList<>();
        for (CategorySummary summary : summaryMap.values()) {
            entries.add(new PieEntry((float) summary.getTotalAmount(), summary.getCategoryName()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");

        // Colors
        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(ContextCompat.getColor(getContext(), R.color.chart_blue));
        colors.add(ContextCompat.getColor(getContext(), R.color.chart_green));
        colors.add(ContextCompat.getColor(getContext(), R.color.chart_purple));
        colors.add(ContextCompat.getColor(getContext(), R.color.chart_yellow));
        colors.add(ContextCompat.getColor(getContext(), R.color.chart_red));
        dataSet.setColors(colors);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextSize(12f);
        data.setValueTextColor(Color.BLACK);

        pieChart.setData(data);
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleRadius(61f);
        pieChart.setDrawCenterText(true);
        NumberFormat format = NumberFormat.getCurrencyInstance();
        pieChart.setCenterText(String.format("Amount\n%s", format.format(grandTotal)));
        pieChart.setCenterTextSize(24f);
        pieChart.getLegend().setEnabled(false);
        pieChart.invalidate(); // refresh
    }
}
