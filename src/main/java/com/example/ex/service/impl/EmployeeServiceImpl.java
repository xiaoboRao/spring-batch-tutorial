package com.example.ex.service.impl;

import com.example.ex.domain.Employee;
import com.example.ex.mapper.EmployeeMapper;
import com.example.ex.service.IEmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Random;

@Service
public class EmployeeServiceImpl implements IEmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    @Override
    public void save(Employee employee) {
        employeeMapper.save();
    }
    @Value("${job.data.path}")
    private String path;

    @Override
    public String dataInit() throws IOException {

        // 创建文件
        File file = new File(path, "employee.csv");

        if(file.exists()) {
            file.delete();
        }
        file.createNewFile();

        FileOutputStream out = new FileOutputStream(file);

        // 创建50万条数据（id 从 1 开始到 500000，避免 0 触发自增占用 id=1）

        Random ageR = new Random();
        Random sexR = new Random();
        String text;
        long begin = System.currentTimeMillis();
        for (int i = 1; i <= 500000; i++) {
            if(i == 500000) {
                text = i + "," + "bob" + i + ","  + ageR.nextInt(100) + ',' + (sexR.nextBoolean()?1:0) ;
            } else {
                text = i + "," + "bob" + i + ","  + ageR.nextInt(100) + ',' + (sexR.nextBoolean()?1:0) + '\n' ;
            }
            out.write(text.getBytes());
            out.flush();
        }
        long end = System.currentTimeMillis();

        System.out.println("插入数据时间 :"+ (end - begin) + "ms" );
        out.close();
        return "ok";
    }

    @Override
    public void truncateAll() {
        employeeMapper.truncateAll();
    }

    @Override
    public void truncateTemp() {
        employeeMapper.truncateTemp();
    }
}
