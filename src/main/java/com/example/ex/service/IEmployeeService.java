package com.example.ex.service;

import com.example.ex.domain.Employee;

import java.io.IOException;

public interface IEmployeeService {
    /**
     * 保存
     */
    void save(Employee employee);

    String dataInit() throws IOException;

    void truncateAll();

    void truncateTemp();
}
