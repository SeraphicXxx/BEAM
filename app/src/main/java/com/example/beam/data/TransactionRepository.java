package com.example.beam.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TransactionRepository {
    private TransactionDao transactionDao;
    private LiveData<List<Transaction>> allTransactions;
    private LiveData<Double> totalIncome;
    private LiveData<Double> totalExpense;
    private LiveData<Double> totalSavings;
    private LiveData<Double> totalSpendSavings;
    private LiveData<List<CategorySpending>> expenseByCategory;
    private ExecutorService executorService;

    public TransactionRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        transactionDao = database.transactionDao();
        allTransactions = transactionDao.getAllTransactions();
        totalIncome = transactionDao.getTotalIncome();
        totalExpense = transactionDao.getTotalExpense();
        totalSavings = transactionDao.getTotalSavings();
        totalSpendSavings = transactionDao.getTotalSpendSavings();
        expenseByCategory = transactionDao.getExpenseByCategory();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void insert(Transaction transaction) {
        executorService.execute(() -> transactionDao.insert(transaction));
    }

    public void update(Transaction transaction) {
        executorService.execute(() -> transactionDao.update(transaction));
    }

    public void delete(Transaction transaction) {
        executorService.execute(() -> transactionDao.delete(transaction));
    }

    public void deleteAll() {
        executorService.execute(() -> transactionDao.deleteAll());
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

    public LiveData<Double> getTotalSpendSavings() {
        return totalSpendSavings;
    }

    public LiveData<List<CategorySpending>> getExpenseByCategory() {
        return expenseByCategory;
    }
}