package com.dudu.powerbank.protocol.threadlocal;

public class TransactionContext {
    private static ThreadLocal<Transaction> transactionThreadLocal = new ThreadLocal<>();

    public static void setTransaction(Transaction transaction) {
        transactionThreadLocal.set(transaction);
    }

    public static Transaction getTransaction() {
        return transactionThreadLocal.get();
    }

    public static void clear() {
        transactionThreadLocal.remove();
    }
}
