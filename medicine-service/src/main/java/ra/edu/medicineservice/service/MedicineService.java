package ra.edu.medicineservice.service;

import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import ra.edu.medicineservice.model.Medicine;
import ra.edu.medicineservice.repository.MedicineRepository;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final RedissonClient redissonClient;

    /**
     * BÀI 1 - Cache-aside: lần gọi đầu sẽ chạy phương thức (có SQL), kết quả lưu vào cache "medicines::{id}".
     * Các lần gọi sau có cùng #id sẽ lấy thẳng từ Redis, KHÔNG chạy xuống DB (không thấy SQL).
     */
    @Cacheable(value = "medicines", key = "#id")
    public Medicine getMedicineById(Long id) {
        System.out.println(">> [DB] Đang truy vấn thuốc id=" + id + " từ Database...");
        return medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc id=" + id));
    }

    /**
     * BÀI 2 - Đồng bộ dữ liệu: khi cập nhật (ví dụ đổi giá) thì xóa cache cũ ngay lập tức.
     * Lần truy vấn kế tiếp sẽ nạp lại dữ liệu mới nhất từ DB.
     */
    @CacheEvict(value = "medicines", key = "#medicine.id")
    public Medicine updateMedicine(Medicine medicine) {
        System.out.println(">> [DB] Cập nhật thuốc id=" + medicine.getId() + " -> xóa cache medicines::" + medicine.getId());
        return medicineRepository.save(medicine);
    }

    /**
     * BÀI 4 - Distributed Lock: chống bán quá số lượng khi 2 luồng cùng thanh toán.
     * Lấy lock theo key "lock:medicine:{id}", tryLock waitTime=3s, leaseTime=5s.
     */
    public String sellMedicine(Long id) {
        RLock lock = redissonClient.getLock("lock:medicine:" + id);
        boolean acquired = false;
        try {
            // Chờ tối đa 3 giây để lấy lock; giữ lock tối đa 5 giây
            acquired = lock.tryLock(3, 5, TimeUnit.SECONDS);
            if (!acquired) {
                return "Hệ thống đang bận, vui lòng thử lại!";
            }

            Medicine medicine = medicineRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc id=" + id));

            if (medicine.getQuantity() != null && medicine.getQuantity() > 0) {
                medicine.setQuantity(medicine.getQuantity() - 1);
                if (medicine.getQuantity() == 0) {
                    medicine.setStatusStock(false);
                }
                medicineRepository.save(medicine);
                return "Thanh toán thành công thuốc: " + medicine.getMedicineName();
            } else {
                return "Sản phẩm đã hết hàng!";
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Giao dịch bị gián đoạn!";
        } finally {
            // Chỉ luồng đang giữ lock mới được mở khóa
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
