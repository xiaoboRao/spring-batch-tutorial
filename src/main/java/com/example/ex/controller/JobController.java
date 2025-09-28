package com.example.ex.controller;

import com.example.ex.service.IEmployeeService;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
public class JobController {

    @Autowired
    private IEmployeeService employeeService;

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("csvToDBJob")
    private Job csvToDBJob; // 指定 name 注入 job；

    @Autowired
    @Qualifier("dbToDBJob")
    private Job dbToDBJob;

    @Autowired
    private JobExplorer jobExplorer;

    @GetMapping("/csvToDB")
    public String csvToDB() throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
        // 清空临时表
        employeeService.truncateTemp();
        // 启动 作业 可重复执行
        JobParameters jobParameters = new JobParametersBuilder(new JobParameters(), jobExplorer)
                .addLong("time", new Date().getTime())
                .getNextJobParameters(csvToDBJob)
                .toJobParameters();
        JobExecution run = jobLauncher.run(csvToDBJob, jobParameters);
        return run.getId().toString();

    }

    @GetMapping("/dbToDB")
    public String dbToDB() throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException, InterruptedException {
        // 清空 employee 表，数据要从 employee_temp 复制过去
        employeeService.truncateAll();
        // 启动 作业 可重复执行
        JobParameters jobParameters = new JobParametersBuilder(new JobParameters(), jobExplorer)
                .addLong("time", new Date().getTime())
                .getNextJobParameters(dbToDBJob)
                .toJobParameters();
        JobExecution run = jobLauncher.run(dbToDBJob, jobParameters);
        return run.getId().toString();

    }
}
