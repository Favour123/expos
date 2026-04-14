package com.finance.mobile.ui.main.fragments;

import android.content.Context;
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

import com.finance.mobile.R;
import com.finance.mobile.data.repo.TransactionRepository;
import com.finance.mobile.model.Summary;
import com.finance.mobile.model.Transaction;
import com.finance.mobile.ui.main.TransactionAdapter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {
    public interface DashboardActions {
        void onLogout();
    }

    private static final String ARG_USER_ID = "user_id";
    private static final String ARG_USER_NAME = "user_name";
    private DashboardActions actions;

    public static DashboardFragment newInstance(String userId, String userName) {
        DashboardFragment fragment = new DashboardFragment();
        Bundle args = new Bundle();
        args.putString(ARG_USER_ID, userId);
        args.putString(ARG_USER_NAME, userName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof DashboardActions) {
            actions = (DashboardActions) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);
        String userId = requireArguments().getString(ARG_USER_ID);
        String userName = requireArguments().getString(ARG_USER_NAME, "");
        TransactionRepository repo = new TransactionRepository(requireContext());
        List<Transaction> txs = repo.getTransactions(userId);

        String monthPrefix = new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
        Summary summary = repo.getMonthlySummary(userId, monthPrefix);

        ((TextView) view.findViewById(R.id.welcomeText)).setText(getString(R.string.welcome_name, userName));
        ((TextView) view.findViewById(R.id.balanceText)).setText(format(summary.getBalance()));
        ((TextView) view.findViewById(R.id.incomeText)).setText(format(summary.getIncome()));
        ((TextView) view.findViewById(R.id.expenseText)).setText(format(summary.getExpense()));

        RecyclerView list = view.findViewById(R.id.recentList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        TransactionAdapter adapter = new TransactionAdapter(id -> {});
        list.setAdapter(adapter);
        adapter.setItems(txs.subList(0, Math.min(5, txs.size())));

        view.findViewById(R.id.logoutButton).setOnClickListener(v -> {
            if (actions != null) {
                actions.onLogout();
            }
        });

        return view;
    }

    private String format(double amount) {
        return String.format(Locale.US, "$%,.2f", amount);
    }
}
