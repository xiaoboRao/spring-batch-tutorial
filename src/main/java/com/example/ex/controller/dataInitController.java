package com.example.ex.controller;

import com.example.ex.service.IEmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
public class dataInitController  {

    @Autowired
    private IEmployeeService EmployeeServiceImpl;
    @RequestMapping("/dataInit")
    public String dataInit() throws IOException {
        System.out.println("dataInit");
        try {
            EmployeeServiceImpl.dataInit();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return "aa";
    }
}
