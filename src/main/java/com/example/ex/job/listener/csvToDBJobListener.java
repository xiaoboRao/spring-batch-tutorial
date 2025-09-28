package com.example.ex.job.listener;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;

public class csvToDBJobListener implements JobExecutionListener {
    @Override
    public void beforeJob(JobExecution jobExecution) {
        Long begin = System.currentTimeMillis();
        jobExecution.getExecutionContext().putLong("begin",begin);
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        Long end = System.currentTimeMillis();
        Long begin= jobExecution.getExecutionContext().getLong("begin");
        System.out.println("写入DB时间为：" + (end - begin) + "ms");
    }
}
