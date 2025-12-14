package com.example.expense_tracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText amountInput;
    private RadioGroup currencyGroup;
    private Spinner categorySpinner;
    private EditText remarkInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        amountInput = findViewById(R.id.amount_input);
        currencyGroup = findViewById(R.id.currency_group);
        categorySpinner = findViewById(R.id.category_spinner);
        remarkInput = findViewById(R.id.remark_input);
        Button addExpenseButton = findViewById(R.id.add_expense_button);
        Button logoutButton = findViewById(R.id.logout_button);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.expense_categories,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        addExpenseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addExpense();
            }
        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }
    }

    private void addExpense() {
        String amountString = amountInput.getText().toString();
        int selectedCurrencyId = currencyGroup.getCheckedRadioButtonId();
        RadioButton selectedCurrency = findViewById(selectedCurrencyId);
        String currency = selectedCurrency.getText().toString();
        String category = categorySpinner.getSelectedItem().toString();
        String remark = remarkInput.getText().toString();

        if (amountString.isEmpty()) {
            amountInput.setError("Amount is required");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountString);
        } catch (NumberFormatException e) {
            amountInput.setError("Invalid amount");
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be signed in to add an expense.", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();

        Expense expense = new Expense(amount, currency, category, remark);

        db.collection("users").document(userId).collection("expenses")
                .add(expense)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "DocumentSnapshot added with ID: " + documentReference.getId());
                    Toast.makeText(MainActivity.this, "Expense added successfully!", Toast.LENGTH_SHORT).show();
                    // Clear input fields and navigate back to HomeActivity
                    amountInput.setText("");
                    remarkInput.setText("");
                    finish(); // Go back to HomeActivity
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error adding document", e);
                    Toast.makeText(MainActivity.this, "Error adding expense.", Toast.LENGTH_SHORT).show();
                });
    }
}
