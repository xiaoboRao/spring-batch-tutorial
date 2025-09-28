package com.example.ex.config;

import com.example.ex.domain.Employee;
import com.example.ex.job.listener.csvToDBJobListener;
import com.example.ex.job.partitioner.DBToDBPartitioner;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.batch.MyBatisBatchItemWriter;
import org.mybatis.spring.batch.MyBatisPagingItemReader;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.partition.PartitionHandler;
import org.springframework.batch.core.partition.support.TaskExecutorPartitionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Configuration
public class DBToDBJobConfig {
    @Autowired
    private JobBuilderFactory jobBuilderFactory;

    @Autowired
    private StepBuilderFactory stepBuilderFactory;

    @Autowired
    private SqlSessionFactory sqlSessionFactory;

    // 从步骤 reader
    @Bean
    @StepScope
    public MyBatisPagingItemReader<Employee> dbToDBJobReader(
            @Value("#{stepExecutionContext[from]}") Integer from,
            @Value("#{stepExecutionContext[to]}") Integer to,
            @Value("#{stepExecutionContext[range]}") Integer range
            ) {
        System.out.println("----------MyBatisPagingItemReader开始-----from: " + from + "  -----to:" + to + "  -----每片数量:" + range);
        MyBatisPagingItemReader<Employee> itemReader = new MyBatisPagingItemReader<>();
        itemReader.setSqlSessionFactory(sqlSessionFactory);
        itemReader.setPageSize(10000);
        itemReader.setQueryId("com.example.ex.mapper.EmployeeMapper.selectTempForList");

        Map<String, Object> param = new HashMap<>();
        param.put("from", from);
        param.put("to", to);
        itemReader.setParameterValues(param);
        return itemReader;
    }
    // 从步骤 writer
    @Bean
    public MyBatisBatchItemWriter<Employee> dbToDBItemWriter() {
        MyBatisBatchItemWriter<Employee> itemWriter = new MyBatisBatchItemWriter<>();
        itemWriter.setSqlSessionFactory(sqlSessionFactory);
        itemWriter.setStatementId("com.example.ex.mapper.EmployeeMapper.save");
        return  itemWriter;
    }

    // 从步骤
    @Bean
    public Step workStep() {
        return stepBuilderFactory.get("workStep")
                .<Employee, Employee>chunk(1000)
                .reader(dbToDBJobReader(null,null,null))
                .writer(dbToDBItemWriter())
                .build();
    }

    // 分区器
    @Bean
    public DBToDBPartitioner dbToDBPartitioner() {
        return new DBToDBPartitioner();
    }

    // 分区处理器
    @Bean
    public PartitionHandler dbToDBPartionHandler() {
        TaskExecutorPartitionHandler handler = new TaskExecutorPartitionHandler();
        handler.setGridSize(50);
        handler.setTaskExecutor(new SimpleAsyncTaskExecutor());
        handler.setStep(workStep());

        try {
            handler.afterPropertiesSet();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return handler;
    }

    //job监听器
    @Bean
    public csvToDBJobListener dbToDBJobListener(){
        return new csvToDBJobListener();
    }

    // 主步骤 step

    @Bean
    public Step masterStep() {
        return stepBuilderFactory.get("masterStep")
                .partitioner(workStep().getName(),dbToDBPartitioner())
                .partitionHandler(dbToDBPartionHandler())
                .build();
    }

    // 作业
    @Bean
    public Job dbToDBJob() {
        return jobBuilderFactory.get("dbToDBJob")
                .start(masterStep())
                .incrementer(new RunIdIncrementer())
                .listener(dbToDBJobListener())
                .build();
    }
}
