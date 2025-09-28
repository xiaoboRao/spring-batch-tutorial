package com.example.ex.config;

import com.example.ex.domain.Employee;
import com.example.ex.job.listener.csvToDBJobListener;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.batch.MyBatisBatchItemWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.support.SynchronizedItemStreamReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.PathResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

import java.io.File;

@Configuration
public class CsvTODBJobConfig {

	@Autowired
	private JobBuilderFactory jobBuilderFactory;

	@Value("${job.data.path}")
	private String path;

	@Autowired
	private StepBuilderFactory stepBuilderFactory;

	@Autowired
	private SqlSessionFactory sqlSessionFactory;

	// 定义 Itemreader
	@Bean
	public FlatFileItemReader<Employee> csvToDBItemReader() {
		return new FlatFileItemReaderBuilder<Employee>().name("csvToDBItemReader")
				.resource(new PathResource(new File(path,"employee.csv").getAbsolutePath()) )
				.saveState(false)
				.targetType(Employee.class)
				.delimited()
				.names("id","name","age", "sex")
				.build();
	}

	@Bean
	public SynchronizedItemStreamReader<Employee> synchronizedReader() {
		SynchronizedItemStreamReader<Employee> reader = new SynchronizedItemStreamReader<>();
		reader.setDelegate(csvToDBItemReader());
		return reader;
	}

	@Bean
	public MyBatisBatchItemWriter<Employee> csvToDBItemWriter() {
		MyBatisBatchItemWriter<Employee> itemWriter = new MyBatisBatchItemWriter<>();
		itemWriter.setSqlSessionFactory(sqlSessionFactory);
		itemWriter.setStatementId("com.example.ex.mapper.EmployeeMapper.saveTemp");
		itemWriter.setAssertUpdates(false);
		return  itemWriter;
	}

	//job监听器
	@Bean
	public csvToDBJobListener csvToDBJobListener(){
		return new csvToDBJobListener();
	}

	@Bean
	public Step csvToDBStep() {
		return stepBuilderFactory.get("csvToDBStep")
				.<Employee, Employee>chunk(10000)
				.reader(csvToDBItemReader())
				.writer(csvToDBItemWriter())
                .taskExecutor(new SimpleAsyncTaskExecutor())
				.build();
	}

	@Bean
	public SimpleAsyncTaskExecutor simpleAsyncTaskExecutor() {
		SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor("csv-");
		executor.setConcurrencyLimit(4);
		return executor;
	}

	@Bean
	public Job csvToDBJob() {
		return jobBuilderFactory.get("csvToDB-step-job")
				.start(csvToDBStep())
				.incrementer(new RunIdIncrementer()) //保证可以多次执行
				.listener(csvToDBJobListener())
				.build();
	}
}
