package com.beauty.detector;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 颜值检测器主启动类
 */
@SpringBootApplication
@MapperScan("com.beauty.detector.mapper")
public class BeautyDetectorApplication {

    public static void main(String[] args) {
        SpringApplication.run(BeautyDetectorApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("   Beauty Detector 启动成功！");
        System.out.println("   接口文档: http://localhost:8080/swagger-ui.html");
        System.out.println("========================================\n");
    }
}
