package com.example.ex.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.context.annotation.Bean;

@Mapper
public interface EmployeeMapper {
    /**
     * 添加
     */
    void save();

    void truncateAll();

    @Bean
    void truncateTemp();
}
