package com.example.expense_tracker;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class ExpenseDetailActivity extends BaseActivity {

    public static final String EXTRA_EXPENSE_ID = "EXTRA_EXPENSE_ID";

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private TextView detailAmount;
    private TextView detailCategory;
    private TextView detailDate;
    private TextView detailRemark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_detail);

        String expenseId = getIntent().getStringExtra(EXTRA_EXPENSE_ID);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(getString(R.string.expense_detail_title));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        detailAmount = findViewById(R.id.detail_amount);
        detailCategory = findViewById(R.id.detail_category);
        detailDate = findViewById(R.id.detail_date);
        detailRemark = findViewById(R.id.detail_remark);

        loadExpenseDetails(expenseId);
    }

    private void loadExpenseDetails(String expenseId) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            // Handle case where user is not logged in
            return;
        }

        db.collection("users").document(currentUser.getUid()).collection("expenses").document(expenseId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Expense expense = documentSnapshot.toObject(Expense.class);
                        if (expense != null) {
                            NumberFormat format = NumberFormat.getCurrencyInstance();
                            detailAmount.setText(format.format(expense.getAmount()));

                            detailCategory.setText(expense.getCategory());

                            if (expense.getCreatedDate() != null) {
                                SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
                                detailDate.setText(sdf.format(expense.getCreatedDate()));
                            }

                            detailRemark.setText(expense.getRemark());
                        }
                    } else {
                        Toast.makeText(this, "Expense not found.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading expense details.", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
