package vn.edu.demo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Consumer mới minh họa mở rộng hệ thống mà không sửa chương trình Đăng ký. */
public final class StatisticsProgram {
    private StatisticsProgram() {}

    public static void main(String[] args) throws Exception {
        Map<String, Integer> enrollmentByCourse = new HashMap<>();
        Set<String> processedNotifications = new HashSet<>();
        new NotificationConsumer() {
            @Override protected String queue() { return RabbitConfig.STATISTICS_QUEUE; }

            @Override protected void handle(Notification notification) {
                if (!processedNotifications.add(notification.notificationId())) {
                    System.out.printf("Bỏ qua thông báo thống kê trùng %s.%n", notification.notificationId());
                    return;
                }
                int enrollment = enrollmentByCourse.merge(notification.courseId(), 1, Integer::sum);
                System.out.printf("Sĩ số môn %s: %d sinh viên (vừa nhận SV %s, ID=%s).%n",
                        notification.courseId(), enrollment, notification.studentId(), notification.notificationId());
            }
        }.run();
    }
}
