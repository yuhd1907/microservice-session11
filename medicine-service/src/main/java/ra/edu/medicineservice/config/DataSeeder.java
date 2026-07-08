package ra.edu.medicineservice.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ra.edu.medicineservice.model.Medicine;
import ra.edu.medicineservice.repository.MedicineRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Khởi tạo dữ liệu mẫu khi DB trống, để test 4 bài tập ngay lập tức.
 * Panadol (id=1) chỉ còn 1 sản phẩm -> phục vụ bài Distributed Lock.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final MedicineRepository medicineRepository;

    @Override
    public void run(String... args) {
        if (medicineRepository.count() > 0) {
            return;
        }
        medicineRepository.saveAll(List.of(
                new Medicine(null, "Panadol", 25000.0, 1, true, "Thuốc giảm đau, hạ sốt", LocalDate.now().plusYears(2)),
                new Medicine(null, "Vitamin C", 15000.0, 100, true, "Bổ sung Vitamin C", LocalDate.now().plusYears(1)),
                new Medicine(null, "Amoxicillin", 40000.0, 50, true, "Kháng sinh", LocalDate.now().plusMonths(18))
        ));
        System.out.println(">> Đã khởi tạo dữ liệu mẫu thuốc.");
    }
}
