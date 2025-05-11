package com.online_pharmacies;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author Wang
 */
@SpringBootApplication
// 订单超时自动检查
@EnableScheduling
public class OnlinePharmaciesApplication {
    public static void main(String[] args) {
        SpringApplication.run(OnlinePharmaciesApplication.class, args);
    }

}
