package vn.edu.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;

import java.io.IOException;

final class NotificationPublisher {
    private static final ObjectMapper JSON = new ObjectMapper();

    private NotificationPublisher() {}

    static void publish(Channel channel, Notification notification) throws Exception {
        byte[] body = JSON.writeValueAsBytes(notification);
        AMQP.BasicProperties properties = new AMQP.BasicProperties.Builder()
                .contentType("application/json")
                .deliveryMode(2)
                .messageId(notification.notificationId())
                .build();
        channel.basicPublish(RabbitConfig.EXCHANGE, "", properties, body);
        channel.waitForConfirmsOrDie();
        System.out.printf("Đã gửi thông báo %s cho %s đăng ký môn %s (%d tín chỉ).%n",
                notification.notificationId(), notification.studentId(), notification.courseId(), notification.credits());
    }
}
