package ra.edu.medicineservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ra.edu.medicineservice.model.Medicine;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
}
