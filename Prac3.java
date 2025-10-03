import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;

class BankTransferPayment implements IPayment {
    @Override
    public void processPayment(double amount) {
        System.out.println("Оплата банковским переводом на сумму: " + amount);
    }

    @Override
    public boolean validatePayment(double amount) {
        return amount > 0;
    }
}

class CourierDelivery implements IDelivery {
    @Override
    public void deliverOrder(Order order) {
        System.out.println("Заказ доставляется курьером.");
    }

    @Override
    public String getDeliveryMethod() {
        return "Courier";
    }
}

class CreditCardPayment implements IPayment {
    private final String cardNumber;

    public CreditCardPayment(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    @Override
    public void processPayment(double amount) {
        System.out.println("Оплата по кредитной карте " + maskCardNumber(cardNumber) + " на сумму: " + amount);
    }

    @Override
    public boolean validatePayment(double amount) {
        return amount > 0 && cardNumber.matches("\\d{16}");
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() < 8) return cardNumber;
        return cardNumber.substring(0, 4) + "****" + cardNumber.substring(cardNumber.length() - 4);
    }
}

class CashOnDeliveryPayment implements IPayment {
    @Override
    public void processPayment(double amount) {
        System.out.println("Оплата при получении на сумму: " + amount);
    }

    @Override
    public boolean validatePayment(double amount) {
        return amount > 0;
    }
}

interface DiscountStrategy {
    double applyDiscount(double price);
    String getDiscountType();
}

class EmailNotification implements INotification {
    private final String senderEmail;

    public EmailNotification(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("Отправлено уведомление по Email от " + senderEmail + ": " + message);
    }

    @Override
    public void sendNotificationWithPriority(String message, int priority) {
        String priorityLevel = priority > 5 ? "HIGH" : priority > 2 ? "MEDIUM" : "LOW";
        System.out.println("[" + priorityLevel + "] Email-уведомление: " + message);
    }
}

class FixedAmountDiscount implements DiscountStrategy {
    private final double amount;

    public FixedAmountDiscount(double amount) {
        this.amount = amount;
    }

    @Override
    public double applyDiscount(double price) {
        return Math.max(0, price - amount);
    }

    @Override
    public String getDiscountType() {
        return "Fixed Amount";
    }
}

class TieredDiscount implements DiscountStrategy {
    private final Map<Integer, Double> tierDiscounts;

    public TieredDiscount() {
        tierDiscounts = new HashMap<>();
        tierDiscounts.put(1000, 5.0);
        tierDiscounts.put(5000, 10.0);
        tierDiscounts.put(10000, 15.0);
    }

    @Override
    public double applyDiscount(double price) {
        double maxDiscount = 0;
        for (Map.Entry<Integer, Double> entry : tierDiscounts.entrySet()) {
            if (price >= entry.getKey()) {
                maxDiscount = Math.max(maxDiscount, entry.getValue());
            }
        }
        return price * (1 - maxDiscount / 100);
    }

    @Override
    public String getDiscountType() {
        return "Tiered";
    }
}

interface IDelivery {
    void deliverOrder(Order order);
    String getDeliveryMethod();
}

interface INotification {
    void sendNotification(String message);
    void sendNotificationWithPriority(String message, int priority);
}

interface IPayment {
    void processPayment(double amount);
    boolean validatePayment(double amount);
}

class NoDiscount implements DiscountStrategy {
    @Override
    public double applyDiscount(double price) {
        return price;
    }

    @Override
    public String getDiscountType() {
        return "No Discount";
    }
}

class Order {
    private final List<String> items;
    private double totalPrice;
    private final IPayment payment;
    private final IDelivery delivery;
    private final INotification notification;
    private final LocalDateTime orderDate;
    private final String orderId;
    private final Map<String, Double> itemPrices;
    private DiscountStrategy discountStrategy;

    public Order(IPayment payment, IDelivery delivery, INotification notification) {
        this.items = new ArrayList<>();
        this.itemPrices = new HashMap<>();
        this.totalPrice = 0;
        this.payment = payment;
        this.delivery = delivery;
        this.notification = notification;
        this.orderDate = LocalDateTime.now();
        this.orderId = generateOrderId();
        this.discountStrategy = new NoDiscount();
    }

    private String generateOrderId() {
        return "ORD-" + System.currentTimeMillis() + "-" + new Random().nextInt(1000);
    }

    public void addItem(String item, double price) {
        items.add(item);
        itemPrices.put(item, price);
        totalPrice += price;
    }

    public void applyDiscount(DiscountStrategy discount) {
        this.discountStrategy = discount;
        totalPrice = discount.applyDiscount(totalPrice);
    }

    public void processPayment() {
        if (payment.validatePayment(totalPrice)) {
            payment.processPayment(totalPrice);
        } else {
            System.out.println("Платеж не прошел валидацию");
        }
    }

    public void deliver() {
        delivery.deliverOrder(this);
    }

    public void sendNotification(String message) {
        notification.sendNotification(message);
    }

    public void sendPriorityNotification(String message, int priority) {
        notification.sendNotificationWithPriority(message, priority);
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public List<String> getItems() {
        return new ArrayList<>(items);
    }

    public String getOrderId() {
        return orderId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public double getItemPrice(String item) {
        return itemPrices.getOrDefault(item, 0.0);
    }

    public void updateItemPrice(String item, double newPrice) {
        if (itemPrices.containsKey(item)) {
            double oldPrice = itemPrices.get(item);
            itemPrices.put(item, newPrice);
            totalPrice = totalPrice - oldPrice + newPrice;
        }
    }
}

class PayPalPayment implements IPayment {
    private final String email;

    public PayPalPayment(String email) {
        this.email = email;
    }

    @Override
    public void processPayment(double amount) {
        System.out.println("Оплата через PayPal на email " + email + " на сумму: " + amount);
    }

    @Override
    public boolean validatePayment(double amount) {
        return amount > 0 && email.contains("@");
    }
}

class PercentageDiscount implements DiscountStrategy {
    private final double percentage;

    public PercentageDiscount(double percentage) {
        this.percentage = percentage;
    }

    @Override
    public double applyDiscount(double price) {
        return price * (1 - percentage / 100);
    }

    @Override
    public String getDiscountType() {
        return "Percentage";
    }
}

class PickUpPointDelivery implements IDelivery {
    private final String address;

    public PickUpPointDelivery(String address) {
        this.address = address;
    }

    @Override
    public void deliverOrder(Order order) {
        System.out.println("Заказ доступен для самовывоза по адресу: " + address);
    }

    @Override
    public String getDeliveryMethod() {
        return "Pick-up Point";
    }
}

class PostDelivery implements IDelivery {
    private final String postalCode;

    public PostDelivery(String postalCode) {
        this.postalCode = postalCode;
    }

    @Override
    public void deliverOrder(Order order) {
        System.out.println("Заказ отправлен почтой в индекс: " + postalCode);
    }

    @Override
    public String getDeliveryMethod() {
        return "Post Delivery";
    }
}

class SmsNotification implements INotification {
    private final String phoneNumber;

    public SmsNotification(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("Отправлено SMS-уведомление на " + phoneNumber + ": " + message);
    }

    @Override
    public void sendNotificationWithPriority(String message, int priority) {
        String priorityLevel = priority > 5 ? "HIGH" : priority > 2 ? "MEDIUM" : "LOW";
        System.out.println("[" + priorityLevel + "] SMS-уведомление на " + phoneNumber + ": " + message);
    }
}

class PushNotification implements INotification {
    private final String deviceId;

    public PushNotification(String deviceId) {
        this.deviceId = deviceId;
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("Отправлено push-уведомление на устройство " + deviceId + ": " + message);
    }

    @Override
    public void sendNotificationWithPriority(String message, int priority) {
        String priorityLevel = priority > 5 ? "HIGH" : priority > 2 ? "MEDIUM" : "LOW";
        System.out.println("[" + priorityLevel + "] Push-уведомление на " + deviceId + ": " + message);
    }
}

class OrderProcessor {
    private final ExecutorService executor = Executors.newFixedThreadPool(3);
    private final List<Order> processedOrders = new ArrayList<>();

    public void processOrderAsync(Order order) {
        executor.submit(() -> {
            order.processPayment();
            order.deliver();
            order.sendNotification("Заказ " + order.getOrderId() + " обработан " + 
                                 order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            processedOrders.add(order);
        });
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }

    public List<Order> getProcessedOrders() {
        return new ArrayList<>(processedOrders);
    }
}

class OrderSystem {
    public static void main(String[] args) {
        IPayment payment = new CreditCardPayment("1234567890123456");
        IDelivery delivery = new CourierDelivery();
        INotification notification = new EmailNotification("noreply@shop.com");

        Order order = new Order(payment, delivery, notification);

        order.addItem("Книга", 500);
        order.addItem("Ноутбук", 50000);

        DiscountStrategy discount = new PercentageDiscount(10);
        order.applyDiscount(discount);

        order.processPayment();
        order.deliver();
        order.sendNotification("Ваш заказ обработан.");

        OrderProcessor processor = new OrderProcessor();
        processor.processOrderAsync(order);
        processor.shutdown();
    }
}