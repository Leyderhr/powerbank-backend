package com.dudu.powerbank.protocol.threadlocal;

import cn.hutool.core.util.RandomUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.net.http.HttpRequest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class ThreadLocalTest implements Runnable {

    private int index;

    public ThreadLocalTest(int index) {
        this.index = index;
    }

    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(3);

        for (int i = 0; i < 10; i++) {
            executorService.execute(new ThreadLocalTest(i + 1));
        }
        executorService.shutdown();
    }

    @SneakyThrows
    @Override
    public void run() {
        fun1();
    }

    public void fun1() throws InterruptedException {
        Thread.sleep(RandomUtil.randomInt(10, 1500));

        Transaction transaction = TransactionContext.getTransaction();
        log.info("1、fun1 -> getTransaction -> {}", transaction);
        if(transaction == null){
            transaction = new Transaction();
            transaction.setIndex(index);
            transaction.setName(Thread.currentThread().getName());
            TransactionContext.setTransaction(transaction);
            log.info("2、fun1 -> transaction -> is null");
            log.info("3、fun1 -> transaction -> setTransaction -> {}", transaction);
        }
        else{
            log.info("**fun1 -> transaction -> not null *****");
        }
        fun2();
    }

    public void fun2() throws InterruptedException {
        Thread.sleep(RandomUtil.randomInt(10, 1500));

        Transaction transaction = TransactionContext.getTransaction();
        log.info("4、fun2 -> getTransaction -> {}", transaction);
        if(transaction == null){
            log.info("**fun2 -> transaction -> is null");
        }
        else{
            log.info("5、fun2 -> transaction -> not null ***** -> {}", transaction);
            //TransactionContext.clear();     // 一定要clear
            log.info("6、fun2 -> transaction -> clear");
            log.info("7、fun2 -> transaction -> clear -> {}", TransactionContext.getTransaction());
        }
    }
}
