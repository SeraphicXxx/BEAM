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
    private MediatorLiveData<Double> totalBalance = new MediatorLiveData<>();

    public TransactionViewModel(@NonNull Application application) {
        super(application);
        repository = new TransactionRepository(application);
        allTransactions = repository.getAllTransactions();
        totalIncome = repository.getTotalIncome();
        totalExpense = repository.getTotalExpense();
        expenseByCategory = repository.getExpenseByCategory();

        totalBalance.addSource(totalIncome, income -> combine(income, totalExpense.getValue()));
        totalBalance.addSource(totalExpense, expense -> combine(totalIncome.getValue(), expense));
    }

    private void combine(Double income, Double expense) {
        double inc = income != null ? income : 0.0;
        double exp = expense != null ? expense : 0.0;
        totalBalance.setValue(inc - exp);
    }

    public void insert(Transaction transaction) {
        repository.insert(transaction);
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

    public LiveData<List<CategorySpending>> getExpenseByCategory() {
        return expenseByCategory;
    }
}