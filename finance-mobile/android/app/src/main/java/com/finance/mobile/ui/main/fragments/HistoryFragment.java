package com.finance.mobile.ui.main.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finance.mobile.R;
import com.finance.mobile.data.repo.TransactionRepository;
import com.finance.mobile.model.Transaction;
import com.finance.mobile.ui.main.TransactionAdapter;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {
    private static final String ARG_USER_ID = "user_id";
    private TransactionAdapter adapter;
    private List<Transaction> all = new ArrayList<>();

    public static HistoryFragment newInstance(String userId) {
        HistoryFragment fragment = new HistoryFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USER_ID, userId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);
        Spinner filterSpinner = view.findViewById(R.id.filterSpinner);
        RecyclerView list = view.findViewById(R.id.historyList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TransactionAdapter(id -> {
            new TransactionRepository(requireContext()).deleteTransaction(id);
            loadData(filterSpinner.getSelectedItem().toString());
        });
        list.setAdapter(adapter);

        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item,
                new String[]{"all", "income", "expense"});
        filterSpinner.setAdapter(filterAdapter);
        filterSpinner.setOnItemSelectedListener(new SimpleItemSelectedListener(value -> loadData(value)));
        loadData("all");
        return view;
    }

    private void loadData(String filter) {
        String userId = requireArguments().getString(ARG_USER_ID);
        all = new TransactionRepository(requireContext()).getTransactions(userId);
        if ("all".equals(filter)) {
            adapter.setItems(all);
            return;
        }
        List<Transaction> filtered = new ArrayList<>();
        for (Transaction tx : all) {
            if (filter.equals(tx.getType())) {
                filtered.add(tx);
            }
        }
        adapter.setItems(filtered);
    }
}
