package ra.edu.notificationservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;
import ra.edu.notificationservice.dto.AlertMessage;
import tools.jackson.databind.ObjectMapper;

/**
 * Subscriber lắng nghe channel "pharmacy-alerts" và in nội dung ra Console (Lesson 03).
 * Dùng ObjectMapper (bean của Spring) để chuyển chuỗi JSON nhận được thành đối tượng.
 */
@Service
public class AlertSubscriber implements MessageListener {

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // Đọc cục byte từ Redis, ép về String JSON
            String jsonMessage = new String(message.getBody());

            // Dịch JSON sang Object
            AlertMessage alert = objectMapper.readValue(jsonMessage, AlertMessage.class);

            System.out.println("=== THÔNG BÁO DASHBOARD QUẢN LÝ ===");
            System.out.println("Type : " + alert.getType());
            System.out.println("Nội dung: " + alert.getMessage());
            System.out.println("===================================");
        } catch (Exception e) {
            System.err.println("Lỗi: " + e.getMessage());
        }
    }
}
