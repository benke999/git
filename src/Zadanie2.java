import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Zadanie2 {
    public static void main(String[] args) {
        run();
    }

    public static void run() {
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
        System.out.println("Zadanie 2: " + getExpensiveElectronics(products));
    }

    public static List<String> getExpensiveElectronics(List<Product> products) {
        return products.stream()
                .filter(product -> "Elektronika".equals(product.getCategory()))
                .filter(product -> product.getPrice() > 1000.0)
                .sorted((first, second) -> Double.compare(second.getPrice(), first.getPrice()))
                .map(Product::getName)
                .collect(Collectors.toList());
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
}
