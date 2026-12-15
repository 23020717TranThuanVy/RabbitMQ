package vn.edu.demo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;

public final class FeeProgram {
    private static final Path PROCESSED_FILE = Path.of("data", "processed-notifications.txt");
    private FeeProgram() {}

    public static void main(String[] args) throws Exception {
        long unitPrice = Long.parseLong(System.getenv().getOrDefault("PRICE_PER_CREDIT", "500000"));
        Files.createDirectories(PROCESSED_FILE.getParent());
        Set<String> processed = new HashSet<>();
        if (Files.exists(PROCESSED_FILE)) {
            processed.addAll(Files.readAllLines(PROCESSED_FILE, StandardCharsets.UTF_8));
        }
        System.out.printf("Đơn giá hiện tại: %,d đồng/tín chỉ.%n", unitPrice);
        new NotificationConsumer() {
            @Override protected String queue() { return RabbitConfig.consumerQueue(RabbitConfig.FEE_QUEUE); }
            @Override protected void handle(Notification n) throws Exception {
                if (!processed.add(n.notificationId())) {
                    System.out.printf("Bỏ qua thông báo trùng %s, không cộng học phí lần nữa.%n", n.notificationId());
                    return;
                }
                long total = Math.multiplyExact(n.credits(), unitPrice);
                Files.writeString(PROCESSED_FILE, n.notificationId() + System.lineSeparator(), StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                System.out.printf("Học phí SV %s cho môn %s: %d x %,d = %,d đồng. ID=%s%n",
                        n.studentId(), n.courseId(), n.credits(), unitPrice, total, n.notificationId());
            }
        }.run();
    }
}
