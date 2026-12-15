package vn.edu.demo;

public final class EmailProgram {
    private EmailProgram() {}
    public static void main(String[] args) throws Exception {
        new NotificationConsumer() {
            @Override protected String queue() { return RabbitConfig.consumerQueue(RabbitConfig.EMAIL_QUEUE); }
            @Override protected void handle(Notification n) {
                System.out.printf("Đã gửi email cho SV %s: đăng ký môn %s (%d tín chỉ). ID=%s%n",
                        n.studentId(), n.courseId(), n.credits(), n.notificationId());
            }
        }.run();
    }
}
