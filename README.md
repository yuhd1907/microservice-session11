# Session 11 — Redis trong kiến trúc Microservice

4 bài tập Redis được chia đúng theo mô hình microservice, các service giao tiếp với nhau
qua **một Redis chung** (Cache + Pub/Sub + Distributed Lock).

| Service                | Cổng | Vai trò trong bài tập |
|------------------------|------|-----------------------|
| `medicine-service`     | 8080 | **Bài 1 + 2** Cache/TTL/CacheEvict, **Bài 4** Distributed Lock (Redisson). DB: PostgreSQL. |
| `inventory-service`    | 8081 | **Bài 3 – Publisher**: nhập kho xong bắn thông báo vào channel `pharmacy-alerts`. |
| `notification-service` | 8082 | **Bài 3 – Subscriber**: lắng nghe `pharmacy-alerts` và in ra Dashboard (Console). |

## Yêu cầu môi trường
- **Redis** chạy tại `localhost:6379` (dùng chung cho cả 3 service).
- **PostgreSQL** chạy tại `localhost:5432`, tạo sẵn database **`session11_redis`**
  (user/pass mặc định trong `medicine-service/application.yaml`: `postgres` / `123456` — sửa nếu cần).

## Chạy (mỗi service một cửa sổ terminal)
```powershell
$env:JAVA_HOME = "C:\Users\T490s\.jdks\corretto-17.0.19"

# Terminal 1
cd C:\Huy\microservice-session11\medicine-service ; .\gradlew.bat bootRun
# Terminal 2
cd C:\Huy\microservice-session11\inventory-service ; .\gradlew.bat bootRun
# Terminal 3
cd C:\Huy\microservice-session11\notification-service ; .\gradlew.bat bootRun
```
`medicine-service` khi khởi động sẽ seed 3 thuốc mẫu:
`Panadol (id=1, quantity=1)`, `Vitamin C (id=2)`, `Amoxicillin (id=3)`.

---

## Bài 1 — Caching (Cache-aside) & Bài 2 — TTL + CacheEvict  · `medicine-service`
- `@Cacheable(value="medicines", key="#id")` tại `MedicineService.getMedicineById`.
- `@CacheEvict(value="medicines", key="#medicine.id")` tại `updateMedicine`.
- TTL cache `medicines` = **60 phút** cấu hình ngay trong `application.yaml`
  (`spring.cache.redis.time-to-live: 60m`), key trong Redis dạng `medicines::{id}`
  (giá trị lưu dạng byte-array theo serializer mặc định của Spring).

**Kiểm tra:**
1. `GET http://localhost:8080/api/v1/medicines/1` → log **có SQL**, phản hồi chậm.
2. Gọi lại lần 2 → **không có SQL**, phản hồi cực nhanh (từ cache). Redis có key `medicines::1`.
3. `PUT http://localhost:8080/api/v1/medicines/1` đổi giá → cache `medicines::1` **bị xóa**:
   ```json
   { "medicineName": "Panadol", "price": 30000, "quantity": 1, "statusStock": true }
   ```
4. `GET .../medicines/1` lại → **SQL xuất hiện trở lại**, trả về giá mới nhất.

---

## Bài 3 — Redis Pub/Sub (Fire-and-forget)  · `inventory-service` → `notification-service`
Publisher (inventory) và Subscriber (notification) là **2 service tách biệt**, chỉ nối nhau qua Redis channel.

**Kiểm tra:** `POST http://localhost:8081/api/v1/alerts`
```json
{ "topicListen": "pharmacy-alerts", "type": "IMPORT", "message": "Đã nhập 100 hộp Panadol" }
```
Phản hồi từ inventory: `Đã gửi thông báo đến kênh : pharmacy-alerts`.
Console của **notification-service** in ra:
```
=== THÔNG BÁO DASHBOARD QUẢN LÝ ===
Type : IMPORT
Nội dung: Đã nhập 100 hộp Panadol
====================================
```

---

## Bài 4 — Distributed Lock (Redisson)  · `medicine-service`
- `MedicineService.sellMedicine` dùng `RLock` key `lock:medicine:{id}`, `tryLock(wait=3s, lease=5s)`.
- Controller mở **2 luồng song song** mô phỏng 2 nhân viên cùng thanh toán sản phẩm cuối.

**Kiểm tra:** `PUT http://localhost:8080/api/v1/medicines/sell/1` (Panadol còn đúng 1 hộp).
Console in ra: 1 người **Thanh toán thành công thuốc: Panadol**, người kia **Sản phẩm đã hết hàng!**
→ nhờ Lock nên không bị bán âm kho.

> Ghi chú: cấu hình cache (TTL, cache-null-values) đặt trong `application.yaml` theo đúng bài mẫu,
> nên không cần class cấu hình cache riêng. Publisher dùng `StringRedisTemplate` + `ObjectMapper`
> (Jackson 3 - `tools.jackson`) được Spring Boot tự cấu hình.
