package com.online_pharmacies;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.freemarker.FreeMarkerAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author Wang
 */
@SpringBootApplication(exclude = {FreeMarkerAutoConfiguration.class})
// 订单超时自动检查
@EnableScheduling
public class OnlinePharmaciesApplication {
    public static void main(String[] args) {
        SpringApplication.run(OnlinePharmaciesApplication.class, args);
    }

}
