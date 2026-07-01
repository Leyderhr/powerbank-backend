package com.dudu.powerbank.protocol.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration("NotityTaskConfig")
@Slf4j
public class NotityTaskConfig {
    public static final String NOTITY_TASK_EXECUTOR = "NotityTaskExecutor";

    @Bean(NotityTaskConfig.NOTITY_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor notityTaskExecutor() {
        log.info("start" + NOTITY_TASK_EXECUTOR);
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        //配置核心线程数
        executor.setCorePoolSize(10);
        //配置最大线程数
        executor.setMaxPoolSize(1000);
        //配置队列大小
        executor.setQueueCapacity(99999);
        //配置线程池中的线程的名称前缀
        executor.setThreadNamePrefix(NOTITY_TASK_EXECUTOR + "-");

        // rejection-policy：当pool已经达到max size的时候，如何处理新任务
        // CALLER_RUNS：不在新线程中执行任务，而是有调用者所在的线程来执行
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        //执行初始化
        executor.initialize();
        return executor;
    }
}
