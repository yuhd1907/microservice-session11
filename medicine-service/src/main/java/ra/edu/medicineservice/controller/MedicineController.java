package ra.edu.medicineservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ra.edu.medicineservice.model.Medicine;
import ra.edu.medicineservice.service.MedicineService;

@RestController
@RequestMapping("/api/v1/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    /**
     * BÀI 1 & 2 - Lấy chi tiết thuốc.
     * Lần 1: log có SQL. Lần 2: không có SQL, phản hồi < 10ms (lấy từ cache).
     */
    @GetMapping("/{id}")
    public Medicine getMedicine(@PathVariable Long id) {
        long start = System.currentTimeMillis();
        Medicine medicine = medicineService.getMedicineById(id);
        long time = System.currentTimeMillis() - start;
        System.out.println(">> Thời gian phản hồi: " + time + "ms");
        return medicine;
    }

    /** BÀI 2 - Cập nhật thuốc (ví dụ đổi giá) -> tự động xóa cache cũ (@CacheEvict). */
    @PutMapping("/{id}")
    public Medicine updateMedicine(@PathVariable Long id, @RequestBody Medicine medicine) {
        medicine.setId(id);
        return medicineService.updateMedicine(medicine);
    }

    /**
     * BÀI 4 - Bán thuốc với 2 luồng chạy song song (mô phỏng 2 nhân viên cùng thanh toán
     * sản phẩm cuối cùng). Nhờ Distributed Lock, chỉ 1 người mua được, người kia báo hết hàng.
     */
    @PutMapping("/sell/{id}")
    public void sellMedicine(@PathVariable Long id) {
        Thread thread1 = new Thread(() -> {
            String rsBuy = medicineService.sellMedicine(id);
            System.out.println("Người dùng 1 : " + rsBuy);
        });
        Thread thread2 = new Thread(() -> {
            String rsBuy = medicineService.sellMedicine(id);
            System.out.println("Người dùng 2 : " + rsBuy);
        });
        thread2.start();
        thread1.start();
    }
}
