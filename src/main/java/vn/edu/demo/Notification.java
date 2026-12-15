package vn.edu.demo;

import java.util.UUID;

/** Một sự kiện đăng ký môn được gửi qua RabbitMQ. */
public record Notification(String studentId, String courseId, int credits, String notificationId) {
    public Notification {
        if (studentId == null || studentId.isBlank()) throw new IllegalArgumentException("Mã sinh viên không được để trống.");
        if (courseId == null || courseId.isBlank()) throw new IllegalArgumentException("Mã môn không được để trống.");
        if (credits <= 0) throw new IllegalArgumentException("Số tín chỉ phải lớn hơn 0.");
        if (notificationId == null || notificationId.isBlank()) throw new IllegalArgumentException("Mã thông báo không được để trống.");
    }

    public static Notification create(String studentId, String courseId, int credits) {
        return new Notification(studentId, courseId, credits, UUID.randomUUID().toString());
    }
}
