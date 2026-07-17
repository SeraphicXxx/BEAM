package com.example.beam.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import com.example.beam.data.CategorySpending;
import com.example.beam.data.Transaction;
import com.example.beam.data.TransactionRepository;
import java.util.List;

public class TransactionViewModel extends AndroidViewModel {
    private TransactionRepository repository;
    private LiveData<List<Transaction>> allTransactions;
    private LiveData<Double> totalIncome;
    private LiveData<Double> totalExpense;
    private LiveData<Double> totalSavingsRaw;
    private LiveData<Double> totalSpendSavings;
    private LiveData<List<CategorySpending>> expenseByCategory;
    private MediatorLiveData<Double> totalBalance = new MediatorLiveData<>();
    private MediatorLiveData<Double> netSavings = new MediatorLiveData<>();

    public TransactionViewModel(@NonNull Application application) {
        super(application);
        repository = new TransactionRepository(application);
        allTransactions = repository.getAllTransactions();
        totalIncome = repository.getTotalIncome();
        totalExpense = repository.getTotalExpense();
        totalSavingsRaw = repository.getTotalSavings();
        totalSpendSavings = repository.getTotalSpendSavings();
        expenseByCategory = repository.getExpenseByCategory();

        // Available Wallet Balance = Total Income - Total Expenses - Total Savings (Money moved to savings)
        totalBalance.addSource(totalIncome, income -> computeBalance());
        totalBalance.addSource(totalExpense, expense -> computeBalance());
        totalBalance.addSource(totalSavingsRaw, savings -> computeBalance());

        // Net Savings = Total Savings - Total Spend Savings
        netSavings.addSource(totalSavingsRaw, s -> computeNetSavings());
        netSavings.addSource(totalSpendSavings, ss -> computeNetSavings());
    }

    private void computeBalance() {
        double income = totalIncome.getValue() != null ? totalIncome.getValue() : 0.0;
        double expense = totalExpense.getValue() != null ? totalExpense.getValue() : 0.0;
        double savings = totalSavingsRaw.getValue() != null ? totalSavingsRaw.getValue() : 0.0;
        totalBalance.setValue(income - expense - savings);
    }

    private void computeNetSavings() {
        double savings = totalSavingsRaw.getValue() != null ? totalSavingsRaw.getValue() : 0.0;
        double spendSavings = totalSpendSavings.getValue() != null ? totalSpendSavings.getValue() : 0.0;
        netSavings.setValue(savings - spendSavings);
    }

    public void insert(Transaction transaction) {
        repository.insert(transaction);
    }

    public void update(Transaction transaction) {
        repository.update(transaction);
    }

    public void delete(Transaction transaction) {
        repository.delete(transaction);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return allTransactions;
    }

    public LiveData<Double> getTotalIncome() {
        return totalIncome;
    }

    public LiveData<Double> getTotalExpense() {
        return totalExpense;
    }

    public LiveData<Double> getTotalSavings() {
        return netSavings;
    }

    public LiveData<Double> getTotalBalance() {
        return totalBalance;
    }

    public LiveData<List<CategorySpending>> getExpenseByCategory() {
        return expenseByCategory;
    }
}