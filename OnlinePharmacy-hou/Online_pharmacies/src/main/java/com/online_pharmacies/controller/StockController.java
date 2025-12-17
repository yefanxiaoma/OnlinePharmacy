package com.online_pharmacies.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * @author Wang
 */
@RestController
@RequestMapping("/stock")
@RequiredArgsConstructor
public class StockController {

    private static final String API_URL = "https://api.mairuiapi.com/hsstock/real/time/000547/CDFA1C23-83D7-4A70-8A19-603076C83A69";
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @GetMapping("/realTime")
    public String getStockData() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(10))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (Exception e) {
            // 实际项目中应该使用自定义异常和全局异常处理
            throw new RuntimeException("Failed to fetch ticket data", e);
        }
    }
}
