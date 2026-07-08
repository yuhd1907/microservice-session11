package ra.edu.inventoryservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ra.edu.inventoryservice.dto.AlertMessage;
import ra.edu.inventoryservice.service.AlertPublisher;

/**
 * BÀI 3 - Khi nhập kho thành công, gửi thông báo tới mọi Dashboard đang lắng nghe (Redis Pub/Sub).
 * POST /api/v1/alerts
 * Body: { "topicListen": "pharmacy-alerts", "type": "IMPORT", "message": "Đã nhập 100 hộp Panadol" }
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AlertController {

    private final AlertPublisher alertPublisher;

    @PostMapping("/alerts")
    public String sendAlert(@RequestBody AlertMessage alertMessage) {
        return alertPublisher.publishAlert(alertMessage);
    }
}
