package ra.edu.inventoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Nội dung thông báo đẩy vào Redis Channel (Pub/Sub - Lesson 03).
 * Ví dụ: { "type": "IMPORT", "message": "Đã nhập 100 hộp Panadol" }
 * topicListen: tên kênh muốn gửi tới (mặc định: pharmacy-alerts).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertMessage implements Serializable {
    private String topicListen;
    private String type;
    private String message;
}
