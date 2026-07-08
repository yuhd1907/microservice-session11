package ra.edu.inventoryservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import ra.edu.inventoryservice.dto.AlertMessage;
import tools.jackson.databind.ObjectMapper;

/**
 * Publisher: khi nhập hàng thành công sẽ đẩy 1 message JSON vào Redis Channel (Lesson 03).
 * Dùng ObjectMapper để gửi cả đối tượng (không phải chuỗi thuần).
 */
@Service
public class AlertPublisher {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public String publishAlert(AlertMessage alert) {
        try {
            // Biến Object thành chuỗi JSON
            String json = objectMapper.writeValueAsString(alert);
            // Bắn vào kênh Redis (ví dụ: pharmacy-alerts) - Fire-and-forget
            stringRedisTemplate.convertAndSend(alert.getTopicListen(), json);
            System.out.println("[INVENTORY-SERVICE] Đã bắn thông báo vào kênh: " + alert.getTopicListen());
            return "Đã gửi thông báo đến kênh : " + alert.getTopicListen();
        } catch (Exception e) {
            throw new RuntimeException("Không thể gửi message: " + e.getMessage(), e);
        }
    }
}
