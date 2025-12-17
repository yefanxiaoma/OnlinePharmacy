package com.online_pharmacies.seckill;

import com.online_pharmacies.entity.SeckillResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Wang
 */ // controller/SeckillController.java
@RestController
@RequestMapping("/seckill")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    @PostMapping("/{medicineId}")
    public ResponseEntity<Map<String, Object>> seckill(@PathVariable Integer medicineId,
                                                       @RequestParam Integer userId,
                                                       @RequestParam Integer addressId) {
        try {
            // 使用SeckillResult返回类型，确保统一响应格式
            SeckillResult result = seckillService.seckill(medicineId, userId,addressId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", result.isSuccess());
            response.put("message", result.getMessage());
            response.put("token", result.getToken());
            response.put("status", result.getStatus());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            // 确保所有异常都被捕获并返回统一格式
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "系统繁忙，请稍后重试");
            errorResponse.put("status", "ERROR");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }
    /**
     * 初始化秒杀商品
     */
    @PostMapping("/init")
    public ResponseEntity<?> initSeckill(@RequestParam Long medicineId,
                                         @RequestParam Integer stock) {
        seckillService.initSeckillStock(medicineId, stock);
        return ResponseEntity.ok("初始化成功");
    }
}