import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Zadanie4 {
    private static final String COMPLETED_STATUS = "ZREALIZOWANE";

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("Zadanie 4: " + getTopProductsByCategory(createOrders()));
    }

    public static Map<String, List<ProductStats>> getTopProductsByCategory(List<Order> orders) {
        Map<String, Map<String, Set<String>>> orderIdsByCategoryAndProduct = orders.stream()
                .filter(order -> COMPLETED_STATUS.equals(order.getStatus()))
                .flatMap(order -> order.getItems().stream()
                        .map(item -> new ProductOccurrence(
                                item.getCategory(), item.getProductName(), order.getOrderId())))
                .collect(Collectors.groupingBy(
                        ProductOccurrence::getCategory,
                        LinkedHashMap::new,
                        Collectors.groupingBy(
                                ProductOccurrence::getProductName,
                                LinkedHashMap::new,
                                Collectors.mapping(ProductOccurrence::getOrderId, Collectors.toSet())
                        )
                ));

        return orderIdsByCategoryAndProduct.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        categoryEntry -> categoryEntry.getValue().entrySet().stream()
                                .map(productEntry -> new ProductStats(
                                        productEntry.getKey(), productEntry.getValue().size()))
                                .sorted((first, second) -> Long.compare(
                                        second.getOrderCount(), first.getOrderCount()))
                                .limit(3)
                                .collect(Collectors.toList()),
                        (first, second) -> first,
                        LinkedHashMap::new
                ));
    }

    private static List<Order> createOrders() {
        return Arrays.asList(
                new Order("ORD001", COMPLETED_STATUS, Arrays.asList(
                        new OrderItem("Laptop Dell", "Elektronika", 1, 3500),
                        new OrderItem("Mysz Logitech", "Elektronika", 2, 150),
                        new OrderItem("Biurko Ikea", "Meble", 1, 800))),
                new Order("ORD002", COMPLETED_STATUS, Arrays.asList(
                        new OrderItem("Laptop Dell", "Elektronika", 1, 3500),
                        new OrderItem("Monitor Samsung", "Elektronika", 1, 1200),
                        new OrderItem("Krzesło Herman Miller", "Meble", 1, 2500))),
                new Order("ORD003", "W TRAKCIE", Arrays.asList(
                        new OrderItem("Smartfon iPhone", "Elektronika", 1, 4500))),
                new Order("ORD004", COMPLETED_STATUS, Arrays.asList(
                        new OrderItem("Monitor Samsung", "Elektronika", 2, 1200),
                        new OrderItem("Klawiatura Razer", "Elektronika", 1, 450),
                        new OrderItem("Lampa LED", "Oświetlenie", 3, 120))),
                new Order("ORD005", COMPLETED_STATUS, Arrays.asList(
                        new OrderItem("Laptop Dell", "Elektronika", 1, 3500),
                        new OrderItem("Biurko Ikea", "Meble", 1, 800),
                        new OrderItem("Lampa LED", "Oświetlenie", 2, 120))),
                new Order("ORD006", COMPLETED_STATUS, Arrays.asList(
                        new OrderItem("Mysz Logitech", "Elektronika", 1, 150),
                        new OrderItem("Klawiatura Razer", "Elektronika", 1, 450),
                        new OrderItem("Krzesło Herman Miller", "Meble", 1, 2500))),
                new Order("ORD007", "ANULOWANE", Arrays.asList(
                        new OrderItem("Tablet Samsung", "Elektronika", 1, 2200))),
                new Order("ORD008", COMPLETED_STATUS, Arrays.asList(
                        new OrderItem("Monitor Samsung", "Elektronika", 1, 1200),
                        new OrderItem("Lampa LED", "Oświetlenie", 1, 120),
                        new OrderItem("Dywan", "Dekoracje", 1, 350))),
                new Order("ORD009", COMPLETED_STATUS, Arrays.asList(
                        new OrderItem("Mysz Logitech", "Elektronika", 3, 150),
                        new OrderItem("Biurko Ikea", "Meble", 1, 800))),
                new Order("ORD010", COMPLETED_STATUS, Arrays.asList(
                        new OrderItem("Klawiatura Razer", "Elektronika", 1, 450),
                        new OrderItem("Krzesło Herman Miller", "Meble", 1, 2500),
                        new OrderItem("Dywan", "Dekoracje", 1, 350)))
        );
    }

    public static class OrderItem {
        private String productName;
        private String category;
        private int quantity;
        private double price;

        public OrderItem(String productName, String category, int quantity, double price) {
            this.productName = productName;
            this.category = category;
            this.quantity = quantity;
            this.price = price;
        }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }

    public static class Order {
        private String orderId;
        private String status;
        private List<OrderItem> items;

        public Order(String orderId, String status, List<OrderItem> items) {
            this.orderId = orderId;
            this.status = status;
            this.items = items;
        }

        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public List<OrderItem> getItems() { return items; }
        public void setItems(List<OrderItem> items) { this.items = items; }
    }

    private static class ProductOccurrence {
        private final String category;
        private final String productName;
        private final String orderId;

        private ProductOccurrence(String category, String productName, String orderId) {
            this.category = category;
            this.productName = productName;
            this.orderId = orderId;
        }

        private String getCategory() { return category; }
        private String getProductName() { return productName; }
        private String getOrderId() { return orderId; }
    }

    public static class ProductStats {
        private String productName;
        private long orderCount;

        public ProductStats(String productName, long orderCount) {
            this.productName = productName;
            this.orderCount = orderCount;
        }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public long getOrderCount() { return orderCount; }
        public void setOrderCount(long orderCount) { this.orderCount = orderCount; }

        @Override
        public String toString() {
            return "ProductStats(" + productName + ", " + orderCount + ")";
        }
    }
}
