package vn.edu.demo;

import java.util.ArrayList;
import java.util.List;

public final class TimetableProgram {
    private TimetableProgram() {}
    public static void main(String[] args) throws Exception {
        List<String> courses = new ArrayList<>();
        new NotificationConsumer() {
            @Override protected String queue() { return RabbitConfig.consumerQueue(RabbitConfig.TIMETABLE_QUEUE); }
            @Override protected void handle(Notification n) {
                courses.add(n.courseId());
                System.out.printf("Đã thêm môn %s cho SV %s. Danh sách môn trong phiên: %s%n",
                        n.courseId(), n.studentId(), courses);
            }
        }.run();
    }
}
