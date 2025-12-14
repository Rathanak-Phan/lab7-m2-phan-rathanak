package com.example.expense_tracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.NumberFormat;

public class ViewsFragment extends Fragment {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private FirestoreRecyclerAdapter<Expense, ExpenseViewHolder> adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_views, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        RecyclerView recyclerView = view.findViewById(R.id.all_expenses_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            Query query = db.collection("users").document(currentUser.getUid()).collection("expenses")
                    .orderBy("createdDate", Query.Direction.DESCENDING);

            FirestoreRecyclerOptions<Expense> options = new FirestoreRecyclerOptions.Builder<Expense>()
                    .setQuery(query, Expense.class)
                    .build();

            adapter = new FirestoreRecyclerAdapter<Expense, ExpenseViewHolder>(options) {
                @Override
                public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position, @NonNull Expense model) {
                    holder.categoryTextView.setText(model.getCategory());

                    NumberFormat format = NumberFormat.getCurrencyInstance();
                    holder.amountTextView.setText(format.format(model.getAmount()));

                    holder.currencyTextView.setText(model.getCurrency());

                    holder.itemView.setOnClickListener(v -> {
                        DocumentSnapshot snapshot = getSnapshots().getSnapshot(holder.getAdapterPosition());
                        String expenseId = snapshot.getId();

                        Intent intent = new Intent(getContext(), ExpenseDetailActivity.class);
                        intent.putExtra(ExpenseDetailActivity.EXTRA_EXPENSE_ID, expenseId);
                        startActivity(intent);
                    });
                }

                @NonNull
                @Override
                public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup group, int i) {
                    View innerView = LayoutInflater.from(group.getContext()).inflate(R.layout.expense_item, group, false);
                    return new ExpenseViewHolder(innerView);
                }
            };

            recyclerView.setAdapter(adapter);
        }

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (adapter != null) {
            adapter.startListening();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (adapter != null) {
            adapter.stopListening();
        }
    }

    private static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final TextView categoryTextView;
        private final TextView amountTextView;
        private final TextView currencyTextView;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryTextView = itemView.findViewById(R.id.category_text_view);
            amountTextView = itemView.findViewById(R.id.amount_text_view);
            currencyTextView = itemView.findViewById(R.id.currency_text_view);
        }
    }
}
