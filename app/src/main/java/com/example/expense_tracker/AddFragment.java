package com.example.expense_tracker;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddFragment extends Fragment {

    private static final String TAG = "AddFragment";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText amountInput;
    private RadioGroup currencyGroup;
    private Spinner categorySpinner;
    private EditText remarkInput;
    private final List<String> categories = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add, container, false);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        amountInput = view.findViewById(R.id.amount_input);
        currencyGroup = view.findViewById(R.id.currency_group);
        categorySpinner = view.findViewById(R.id.category_spinner);
        remarkInput = view.findViewById(R.id.remark_input);
        Button addExpenseButton = view.findViewById(R.id.add_expense_button);
        ImageButton addCategoryButton = view.findViewById(R.id.add_category_button);

        categoryAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        loadCategories();

        addExpenseButton.setOnClickListener(v -> addExpense());
        addCategoryButton.setOnClickListener(v -> showAddCategoryDialog());

        return view;
    }

    private void loadCategories() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        categories.clear();

        // Get default categories from resources
        String[] defaultCategoriesArray = getResources().getStringArray(R.array.expense_categories);
        String otherCategory = defaultCategoriesArray[defaultCategoriesArray.length - 1]; // Assuming "Other" is last

        // Add all defaults except "Other"
        for (String category : defaultCategoriesArray) {
            if (!category.equals(otherCategory)) {
                categories.add(category);
            }
        }

        // Fetch custom categories from Firestore
        db.collection("users").document(currentUser.getUid()).collection("categories")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String categoryName = document.getString("name");
                            if (categoryName != null && !categories.contains(categoryName)) {
                                categories.add(categoryName);
                            }
                        }
                    } else {
                        Log.w(TAG, "Error getting custom categories.", task.getException());
                    }
                    // Add "Other" at the end of the combined list
                    categories.add(otherCategory);
                    categoryAdapter.notifyDataSetChanged();
                });
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_category, null);
        final EditText categoryNameInput = dialogView.findViewById(R.id.category_name_input);

        builder.setView(dialogView)
                .setPositiveButton(R.string.add_button, (dialog, id) -> {
                    String categoryName = categoryNameInput.getText().toString().trim();
                    if (!categoryName.isEmpty()) {
                        addNewCategory(categoryName);
                    }
                })
                .setNegativeButton(R.string.cancel_button, (dialog, id) -> dialog.cancel());

        builder.create().show();
    }

    private void addNewCategory(String categoryName) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        Map<String, Object> category = new HashMap<>();
        category.put("name", categoryName);

        db.collection("users").document(currentUser.getUid()).collection("categories")
                .document(categoryName) // Use category name as document ID to prevent duplicates
                .set(category)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Category added successfully");
                    Toast.makeText(getContext(), "Category added!", Toast.LENGTH_SHORT).show();
                    // Reload categories to update the spinner
                    loadCategories();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error adding category", e);
                    Toast.makeText(getContext(), "Error adding category.", Toast.LENGTH_SHORT).show();
                });
    }

    private void addExpense() {
        String amountString = amountInput.getText().toString();
        int selectedCurrencyId = currencyGroup.getCheckedRadioButtonId();
        RadioButton selectedCurrency = getView().findViewById(selectedCurrencyId);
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
            Toast.makeText(getContext(), "You must be signed in to add an expense.", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();

        Expense expense = new Expense(amount, currency, category, remark);

        db.collection("users").document(userId).collection("expenses")
                .add(expense)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "DocumentSnapshot added with ID: " + documentReference.getId());
                    Toast.makeText(getContext(), "Expense added successfully!", Toast.LENGTH_SHORT).show();
                    // Navigate back to the overview screen
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new OverviewFragment())
                            .commit();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error adding document", e);
                    Toast.makeText(getContext(), "Error adding expense.", Toast.LENGTH_SHORT).show();
                });
    }
}
