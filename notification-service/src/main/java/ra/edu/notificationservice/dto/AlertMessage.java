package ra.edu.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Nội dung thông báo nhận được từ Redis Channel (Pub/Sub - Lesson 03).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertMessage implements Serializable {
    private String topicListen;
    private String type;
    private String message;
}
