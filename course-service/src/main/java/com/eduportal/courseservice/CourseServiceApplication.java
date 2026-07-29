package com.eduportal.courseservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;

// @EnableCaching: activates Spring's caching infrastructure (@Cacheable, @CacheEvict)
// @EnableFeignClients: scans for @FeignClient interfaces and generates implementations
@SpringBootApplication
@EnableCaching
@EnableFeignClients
public class CourseServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class, args);
    }
}
