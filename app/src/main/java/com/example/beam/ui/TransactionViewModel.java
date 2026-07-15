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
    private LiveData<Double> totalSavings;
    private LiveData<List<CategorySpending>> expenseByCategory;
    private MediatorLiveData<Double> totalBalance = new MediatorLiveData<>();

    public TransactionViewModel(@NonNull Application application) {
        super(application);
        repository = new TransactionRepository(application);
        allTransactions = repository.getAllTransactions();
        totalIncome = repository.getTotalIncome();
        totalExpense = repository.getTotalExpense();
        totalSavings = repository.getTotalSavings();
        expenseByCategory = repository.getExpenseByCategory();

        // Available Balance = Total Income - Total Expenses - Total Savings
        totalBalance.addSource(totalIncome, income -> computeBalance());
        totalBalance.addSource(totalExpense, expense -> computeBalance());
        totalBalance.addSource(totalSavings, savings -> computeBalance());
    }

    private void computeBalance() {
        double income = totalIncome.getValue() != null ? totalIncome.getValue() : 0.0;
        double expense = totalExpense.getValue() != null ? totalExpense.getValue() : 0.0;
        double savings = totalSavings.getValue() != null ? totalSavings.getValue() : 0.0;
        totalBalance.setValue(income - expense - savings);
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
        return totalSavings;
    }

    public LiveData<Double> getTotalBalance() {
        return totalBalance;
    }

    public LiveData<List<CategorySpending>> getExpenseByCategory() {
        return expenseByCategory;
    }
}