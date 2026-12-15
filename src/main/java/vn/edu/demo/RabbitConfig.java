package vn.edu.demo;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

final class RabbitConfig {
    static final String EXCHANGE = "course.registration";
    static final String EMAIL_QUEUE = "course.registration.email";
    static final String FEE_QUEUE = "course.registration.fee";
    static final String TIMETABLE_QUEUE = "course.registration.timetable";
    static final String STATISTICS_QUEUE = "course.registration.statistics";

    private RabbitConfig() {}

    static Connection openConnection() throws IOException, TimeoutException {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(System.getenv().getOrDefault("RABBITMQ_HOST", "localhost"));
        factory.setPort(Integer.parseInt(System.getenv().getOrDefault("RABBITMQ_PORT", "5672")));
        factory.setUsername(System.getenv().getOrDefault("RABBITMQ_USER", "guest"));
        factory.setPassword(System.getenv().getOrDefault("RABBITMQ_PASSWORD", "guest"));
        return factory.newConnection("course-registration-demo");
    }

    /** Queue được tạo ngay từ chương trình Đăng ký, kể cả khi consumer đang tắt. */
    static void declareTopology(Channel channel) throws IOException {
        declareTopology(channel, System.getenv("QUEUE_NAME"));
    }

    static void declareTopology(Channel channel, String additionalQueue) throws IOException {
        channel.exchangeDeclare(EXCHANGE, BuiltinExchangeType.FANOUT, true);
        declareQueue(channel, EMAIL_QUEUE);
        declareQueue(channel, FEE_QUEUE);
        declareQueue(channel, TIMETABLE_QUEUE);
        if (additionalQueue != null && !additionalQueue.isBlank()
                && !additionalQueue.equals(EMAIL_QUEUE) && !additionalQueue.equals(FEE_QUEUE)
                && !additionalQueue.equals(TIMETABLE_QUEUE)) {
            declareQueue(channel, additionalQueue);
        }
    }

    static String consumerQueue(String defaultQueue) {
        String override = System.getenv("QUEUE_NAME");
        return override == null || override.isBlank() ? defaultQueue : override;
    }

    private static void declareQueue(Channel channel, String queue) throws IOException {
        channel.queueDeclare(queue, true, false, false, null);
        channel.queueBind(queue, EXCHANGE, "");
    }
}
