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
    private LiveData<List<CategorySpending>> expenseByCategory;
    private LiveData<Double> onlySavings;
    private MediatorLiveData<Double> totalBalance = new MediatorLiveData<>();

    public TransactionViewModel(@NonNull Application application) {
        super(application);
        repository = new TransactionRepository(application);
        allTransactions = repository.getAllTransactions();
        totalIncome = repository.getTotalIncome();
        totalExpense = repository.getTotalExpense();
        expenseByCategory = repository.getExpenseByCategory();
        onlySavings = repository.getOnlySavings();

        // Total Balance (Cash on Hand) = Total Savings added - Total Expenses
        totalBalance.addSource(onlySavings, savings -> combine(savings, totalExpense.getValue()));
        totalBalance.addSource(totalExpense, expense -> combine(onlySavings.getValue(), expense));
    }

    private void combine(Double savings, Double expense) {
        double s = savings != null ? savings : 0.0;
        double e = expense != null ? expense : 0.0;
        totalBalance.setValue(s - e);
    }

    public void insert(Transaction transaction) {
        repository.insert(transaction);
    }

    public void delete(Transaction transaction) {
        repository.delete(transaction);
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

    public LiveData<Double> getTotalBalance() {
        return totalBalance;
    }

    public LiveData<Double> getOnlySavings() {
        return onlySavings;
    }

    public LiveData<List<CategorySpending>> getExpenseByCategory() {
        return expenseByCategory;
    }
}