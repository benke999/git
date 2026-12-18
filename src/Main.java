import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Main {
    private static final String COMPLETED_STATUS = "ZREALIZOWANE";

    public static void main(String[] args) {
        List<Integer> numbers = Arrays.asList(15, 8, 23, 4, 42, 16, 11, 30, 7, 19, 2, 35, 28, 13, 6);
        List<Product> products = Arrays.asList(
                new Product("Laptop Dell", "Elektronika", 3500.00),
                new Product("Mysz Logitech", "Elektronika", 150.00),
                new Product("Monitor Samsung", "Elektronika", 1200.00),
                new Product("Klawiatura Razer", "Elektronika", 450.00),
                new Product("Smartfon iPhone", "Elektronika", 4500.00),
                new Product("Krzesło biurowe", "Meble", 800.00),
                new Product("Słuchawki Sony", "Elektronika", 350.00),
                new Product("Tablet Samsung", "Elektronika", 2200.00),
                new Product("Biurko", "Meble", 1500.00),
                new Product("Drukarka HP", "Elektronika", 900.00)
        );
        List<Employee> employees = Arrays.asList(
                new Employee("Anna Kowalska", "IT", 8000.00),
                new Employee("Jan Nowak", "IT", 7500.00),
                new Employee("Maria Wiśniewska", "HR", 4500.00),
                new Employee("Piotr Zieliński", "IT", 9000.00),
                new Employee("Katarzyna Lewandowska", "HR", 4800.00),
                new Employee("Tomasz Kamiński", "Sprzedaż", 5500.00),
                new Employee("Agnieszka Wójcik", "Sprzedaż", 6000.00),
                new Employee("Michał Kowalczyk", "IT", 8500.00),
                new Employee("Ewa Szymańska", "HR", 5000.00),
                new Employee("Paweł Dąbrowski", "Sprzedaż", 5800.00),
                new Employee("Magdalena Król", "Marketing", 6500.00),
                new Employee("Krzysztof Piotrowski", "Marketing", 7000.00),
                new Employee("Joanna Grabowska", "HR", 4200.00),
                new Employee("Adam Pawlak", "Sprzedaż", 6200.00)
        );
        List<Order> orders = createOrders();

        System.out.println("Zadanie 1: " + filterEvenNumbers(numbers));
        System.out.println("Zadanie 2: " + getExpensiveElectronics(products));
        System.out.println("Zadanie 3: " + getHighPayingDepartments(employees));
        System.out.println("Zadanie 4: " + getTopProductsByCategory(orders));
    }

    public static List<Integer> filterEvenNumbers(List<Integer> numbers) {
        return numbers.stream()
                .filter(number -> number % 2 == 0)
                .sorted()
                .collect(Collectors.toList());
    }

    public static List<String> getExpensiveElectronics(List<Product> products) {
        return products.stream()
                .filter(product -> "Elektronika".equals(product.getCategory()))
                .filter(product -> product.getPrice() > 1000.0)
                .sorted((first, second) -> Double.compare(second.getPrice(), first.getPrice()))
                .map(Product::getName)
                .collect(Collectors.toList());
    }

    public static Map<String, Double> getHighPayingDepartments(List<Employee> employees) {
        Map<String, Double> averagesByDepartment = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        LinkedHashMap::new,
                        Collectors.averagingDouble(Employee::getSalary)
                ));

        return averagesByDepartment.entrySet().stream()
                .filter(entry -> entry.getValue() > 5000.0)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> Math.round(entry.getValue() * 100.0) / 100.0,
                        (first, second) -> first,
                        LinkedHashMap::new
                ));
    }

    public static Map<String, List<ProductStats>> getTopProductsByCategory(List<Order> orders) {
        Map<String, Map<String, Set<String>>> orderIdsByCategoryAndProduct = orders.stream()
                .filter(order -> COMPLETED_STATUS.equals(order.getStatus()))
                .flatMap(order -> order.getItems().stream()
                        .map(item -> new ProductOccurrence(item.getCategory(), item.getProductName(), order.getOrderId())))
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

    public static class Product {
        private String name;
        private String category;
        private double price;

        public Product(String name, String category, double price) {
            this.name = name;
            this.category = category;
            this.price = price;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }

    public static class Employee {
        private String name;
        private String department;
        private double salary;

        public Employee(String name, String department, double salary) {
            this.name = name;
            this.department = department;
            this.salary = salary;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public double getSalary() { return salary; }
        public void setSalary(double salary) { this.salary = salary; }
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
