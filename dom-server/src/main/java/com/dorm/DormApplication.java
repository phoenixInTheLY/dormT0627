package com.dorm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 蟇ｮ邂｡逅・す繧ｹ繝・Β 襍ｷ蜍輔け繝ｩ繧ｹ
 */
@SpringBootApplication
@MapperScan("com.dorm.mapper")
public class DormApplication {
    public static void main(String[] args) {
        SpringApplication.run(DormApplication.class, args);
    }
}
