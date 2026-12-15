package vn.edu.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.DeliverCallback;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;

abstract class NotificationConsumer {
    private static final ObjectMapper JSON = new ObjectMapper();

    protected abstract String queue();
    protected abstract void handle(Notification notification) throws Exception;

    final void run() throws Exception {
        var connection = RabbitConfig.openConnection();
        var channel = connection.createChannel();
        RabbitConfig.declareTopology(channel, queue());
        channel.basicQos(1);
        System.out.printf("Đang chờ thông báo trên hàng đợi %s. Nhấn Ctrl+C để dừng.%n", queue());
        DeliverCallback callback = (consumerTag, delivery) -> {
            long tag = delivery.getEnvelope().getDeliveryTag();
            try {
                Notification notification = JSON.readValue(delivery.getBody(), Notification.class);
                handle(notification);
                channel.basicAck(tag, false);
            } catch (Exception e) {
                System.err.println("Không xử lý được thông báo: " + e.getMessage());
                channel.basicNack(tag, false, false);
            }
        };
        channel.basicConsume(queue(), false, callback, consumerTag -> {});
        new CountDownLatch(1).await();
    }
}
