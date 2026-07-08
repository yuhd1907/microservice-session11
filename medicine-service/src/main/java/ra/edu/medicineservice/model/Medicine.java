package ra.edu.medicineservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Thực thể Thuốc - bảng dữ liệu gốc trong MySQL.
 * Implements Serializable để có thể lưu xuống Redis (dạng byte array / JSON).
 */
@Entity
@Table(name = "medicine")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Medicine implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "medicine_name")
    private String medicineName;

    private Double price;

    private Integer quantity;

    @Column(name = "status_stock")
    private Boolean statusStock;

    private String description;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;
}
