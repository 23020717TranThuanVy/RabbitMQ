package vn.edu.demo;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class RegistrationProgram {
    private static final Path HISTORY_FILE = Path.of("data", "notifications.jsonl");
    private static final ObjectMapper JSON = new ObjectMapper();
    private RegistrationProgram() {}

    public static void main(String[] args) throws Exception {
        Files.createDirectories(HISTORY_FILE.getParent());
        List<Notification> history = new ArrayList<>();
        if (Files.exists(HISTORY_FILE)) {
            for (String line : Files.readAllLines(HISTORY_FILE, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) history.add(JSON.readValue(line, Notification.class));
            }
        }
        try (var connection = RabbitConfig.openConnection(); var channel = connection.createChannel(); var scanner = new Scanner(System.in)) {
            RabbitConfig.declareTopology(channel);
            channel.confirmSelect();
            while (true) {
                System.out.println("\n1. Đăng ký môn mới  2. Gửi lại thông báo cũ  0. Thoát");
                System.out.print("Chọn: ");
                String choice = scanner.nextLine().trim();
                if (choice.equals("0")) return;
                if (choice.equals("1")) {
                    System.out.print("Mã sinh viên: ");
                    String student = scanner.nextLine().trim();
                    System.out.print("Mã môn: ");
                    String course = scanner.nextLine().trim();
                    System.out.print("Số tín chỉ: ");
                    int credits = Integer.parseInt(scanner.nextLine().trim());
                    Notification notification = Notification.create(student, course, credits);
                    NotificationPublisher.publish(channel, notification);
                    history.add(notification);
                    Files.writeString(HISTORY_FILE, JSON.writeValueAsString(notification) + System.lineSeparator(),
                            StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                } else if (choice.equals("2")) {
                    if (history.isEmpty()) {
                        System.out.println("Chưa có thông báo nào trong phiên này.");
                    } else {
                        for (int i = 0; i < history.size(); i++) {
                            Notification n = history.get(i);
                            System.out.printf("%d. SV %s - môn %s - %d tín chỉ - ID %s%n", i + 1,
                                    n.studentId(), n.courseId(), n.credits(), n.notificationId());
                        }
                        System.out.print("Chọn số thông báo: ");
                        int selected = Integer.parseInt(scanner.nextLine().trim());
                        if (selected < 1 || selected > history.size()) {
                            System.out.println("Số lựa chọn không hợp lệ. Hãy chọn một số trong danh sách.");
                            continue;
                        }
                        NotificationPublisher.publish(channel, history.get(selected - 1));
                    }
                } else {
                    System.out.println("Lựa chọn không hợp lệ.");
                }
            }
        }
    }
}
