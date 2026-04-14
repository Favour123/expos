package com.finance.mobile.ui.main.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.finance.mobile.R;
import com.finance.mobile.data.repo.TransactionRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddTransactionFragment extends Fragment {
    private static final String ARG_USER_ID = "user_id";

    public static AddTransactionFragment newInstance(String userId) {
        AddTransactionFragment fragment = new AddTransactionFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USER_ID, userId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_transaction, container, false);
        Spinner typeSpinner = view.findViewById(R.id.typeSpinner);
        Spinner categorySpinner = view.findViewById(R.id.categorySpinner);
        EditText amountInput = view.findViewById(R.id.amountInput);
        EditText descriptionInput = view.findViewById(R.id.descriptionInput);
        EditText dateInput = view.findViewById(R.id.dateInput);
        Button saveButton = view.findViewById(R.id.saveButton);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item,
                new String[]{"expense", "income"});
        typeSpinner.setAdapter(typeAdapter);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Food", "Transport", "Bills", "Entertainment", "Shopping", "Health", "Education", "Salary", "Freelance", "Investment", "Other"});
        categorySpinner.setAdapter(categoryAdapter);

        String defaultDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        dateInput.setText(defaultDate);

        saveButton.setOnClickListener(v -> {
            String userId = requireArguments().getString(ARG_USER_ID);
            String type = typeSpinner.getSelectedItem().toString();
            String category = categorySpinner.getSelectedItem().toString();
            String amountText = amountInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();
            String date = dateInput.getText().toString().trim();

            if (TextUtils.isEmpty(amountText) || TextUtils.isEmpty(date)) {
                Toast.makeText(requireContext(), R.string.amount_date_required, Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountText);
            String isoDate = date + "T00:00:00.000Z";
            new TransactionRepository(requireContext()).addTransaction(userId, type, amount, category, description, isoDate);
            Toast.makeText(requireContext(), R.string.transaction_saved, Toast.LENGTH_SHORT).show();
            amountInput.setText("");
            descriptionInput.setText("");
        });
        return view;
    }
}
