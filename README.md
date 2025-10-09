# Library Management - Microservices Demo

Dự án demo xây dựng hệ thống quản lý thư viện theo kiến trúc Microservices, minh họa các khái niệm và pattern hiện đại trong việc phát triển các hệ thống phân tán.

## Các Tính năng Kiến trúc Nổi bật

*   **Microservices:** Ứng dụng được chia thành các service độc lập (`Auth`, `User`, `Book`, `Borrow`), mỗi service có trách nhiệm và cơ sở dữ liệu riêng.
*   **API Gateway:** `Spring Cloud Gateway` đóng vai trò là điểm vào duy nhất, xử lý định tuyến động, cân bằng tải, và là lớp bảo vệ đầu tiên của hệ thống.
*   **Service Discovery:** `Consul` cho phép các service tự động đăng ký và tìm thấy nhau trong một môi trường linh hoạt.
*   **Event-Driven & Saga Pattern:** Giao tiếp giữa các service được thực hiện bất đồng bộ qua `RabbitMQ`. Các giao dịch phức tạp (mượn/trả sách) được quản lý bằng Saga Pattern để đảm bảo tính nhất quán dữ liệu.
*   **Bảo mật:** Toàn bộ hệ thống được bảo vệ bằng `Spring Security` và xác thực qua `JSON Web Token (JWT)`.
*   **Khả năng mở rộng & Chống chịu lỗi:**
    *   Mỗi service nghiệp vụ được triển khai với nhiều instance (thường là 2 hoặc 3) để đảm bảo tính sẵn sàng cao.
    *   `Spring Retry` được tích hợp vào cơ chế Load Balancer để tự động thử lại các yêu cầu thất bại do lỗi mạng tạm thời, tăng cường khả năng chống chịu lỗi của hệ thống.

## Công nghệ sử dụng

| Lĩnh vực | Công nghệ |
| :--- | :--- |
| **Ngôn ngữ & Nền tảng** | Java 21, Spring Boot 3.x |
| **Hệ sinh thái Spring Cloud** | Gateway, Consul Discovery, Spring Retry |
| **Containerization** | Docker, Docker Compose |
| **Giao tiếp & Tích hợp** | RabbitMQ (Message Bus), REST |
| **Lưu trữ** | MySQL |
| **Bảo mật** | Spring Security, JWT |

## Container hóa & Điều phối với Docker

Toàn bộ hệ thống, từ các service hạ tầng (database, message broker) cho đến các microservice ứng dụng, đều được **quản lý và vận hành hoàn toàn bởi Docker**.

*   **`Dockerfile` - Công thức đóng gói:**
    Mỗi microservice trong dự án đều có một file `Dockerfile` riêng. File này đóng vai trò như một bản thiết kế, chứa các chỉ dẫn để đóng gói mã nguồn Java (sau khi được build bằng Maven) vào một image container độc lập và nhẹ. Kỹ thuật multi-stage build được sử dụng để tối ưu hóa kích thước image cuối cùng. Điều này đảm bảo mỗi service có thể chạy một cách nhất quán trên mọi môi trường.

*   **`docker-compose.yml` - Kế hoạch tổng thể:**
    Đây là file "nhạc trưởng" của toàn bộ hệ thống. Nó định nghĩa:
    1.  **Tất cả các service cần thiết:** MySQL, RabbitMQ, Consul, và tất cả các microservice ứng dụng.
    2.  **Mạng nội bộ (Internal Network):** Tự động tạo ra một mạng ảo riêng biệt, cho phép các container giao tiếp với nhau một cách an toàn bằng tên service (ví dụ: `http://user-service/...` thay vì `localhost`).
    3.  **Khả năng mở rộng (Scaling):** Dễ dàng scale-out các service bằng cách sử dụng `deploy: replicas: 3`, ra lệnh cho Docker chạy 3 instances của một service để cân bằng tải và tăng tính sẵn sàng.
    4.  **Quản lý Cấu hình:** Truyền các biến môi trường (đọc từ file `.env`) vào từng container, giúp tách biệt cấu hình (như Secret Key) ra khỏi mã nguồn.

Nhờ có Docker, toàn bộ môi trường phát triển phức tạp này có thể được khởi động và dừng lại chỉ bằng một lệnh duy nhất.

## Yêu cầu Hệ thống

*   [Docker](https://www.docker.com/products/docker-desktop/) và Docker Compose
*   [Git](https://git-scm.com/)
*   [Postman](https://www.postman.com/downloads/) (để kiểm thử API)
*   Một trình duyệt web

## Hướng dẫn Vận hành

### 1. Chuẩn bị Môi trường

Clone repository từ Git và di chuyển vào thư mục gốc của dự án.

```bash
git clone <your-repository-url>
cd library-management
```

### 2. Cấu hình Secret Key

Hệ thống yêu cầu một khóa bí mật (Secret Key) để ký và xác thực JWT.

1.  **Tạo file `.env`:**
    Tạo một bản sao của file `env.example` và đặt tên là `.env`.
    ```bash
    # Trên Linux/macOS
    cp .env.example .env

    # Trên Windows (CMD/PowerShell)
    copy .env.example .env
    ```

2.  **Cập nhật Secret Key:**
    Mở file `.env` và thay thế giá trị của `JWT_SECRET_KEY` bằng một chuỗi ký tự ngẫu nhiên, dài và phức tạp của riêng bạn để đảm bảo an toàn.
    
    **Ví dụ:**
    ```env
    JWT_SECRET_KEY=DayLaMotChuoiBiMatRatDaiVaAnToanBanNenTuTaoRa_123!@#
    ```

### 3. Khởi chạy Toàn bộ Hệ thống

Sử dụng Docker Compose để tự động build image và chạy tất cả các container cần thiết.

```bash
docker-compose up --build
```
*   `--build`: Yêu cầu Docker build lại image cho các service. **Luôn sử dụng cờ này** nếu bạn có bất kỳ thay đổi nào trong mã nguồn.
*   Quá trình khởi động lần đầu có thể mất vài phút.

### 4. Kiểm tra Trạng thái Hệ thống

Sau khi các service đã khởi động, hãy kiểm tra để đảm bảo mọi thứ hoạt động chính xác.

1.  **Consul (Service Discovery):** `http://localhost:8500`
    *   Bạn sẽ thấy tất cả các service (`api-gateway`, `auth-service`, `user-service`...) đã được đăng ký. Mỗi service nghiệp vụ sẽ có **2 hoặc 3 instances** đang hoạt động (hiển thị màu xanh).

2.  **RabbitMQ (Message Bus):** `http://localhost:15672`
    *   Đăng nhập với tài khoản: `guest` / `guest`.
    *   Kiểm tra các Exchanges và Queues đã được tự động tạo ra.

### 5. Kiểm thử API

Tất cả các yêu cầu từ client đều phải đi qua API Gateway tại `http://localhost:8080`.

**Luồng kiểm thử đề xuất:**

1.  **Đăng ký tài khoản:** `POST /auth/register`
2.  **Đăng nhập:** `POST /auth/login` -> Nhận và lưu lại chuỗi `token`.
3.  **Tạo Sách:** `POST /api/books` (sử dụng `Bearer Token` trong header Authorization).
4.  **Mượn Sách:** `POST /api/borrows` (sử dụng `Bearer Token`).
    *   Theo dõi log của `BorrowService` và `BookService` để thấy luồng sự kiện Saga hoạt động.
    *   Kiểm tra lại cơ sở dữ liệu hoặc gọi API lấy danh sách để xác nhận trạng thái phiếu mượn và số lượng sách đã được cập nhật.

### 6. Dừng Hệ thống

Để tắt toàn bộ hệ thống, mở terminal tại thư mục gốc và chạy lệnh:

```bash
docker-compose down
```
Để xóa cả dữ liệu đã lưu trong database (ví dụ: người dùng, sách đã tạo), sử dụng thêm cờ `-v`:
```bash
docker-compose down -v
```
