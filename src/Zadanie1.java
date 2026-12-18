import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Zadanie1 {
    public static void main(String[] args) {
        run();
    }

    public static void run() {
        List<Integer> numbers = Arrays.asList(15, 8, 23, 4, 42, 16, 11, 30, 7, 19, 2, 35, 28, 13, 6);
        System.out.println("Zadanie 1: " + filterEvenNumbers(numbers));
    }

    public static List<Integer> filterEvenNumbers(List<Integer> numbers) {
        return numbers.stream()
                .filter(number -> number % 2 == 0)
                .sorted()
                .collect(Collectors.toList());
    }
}
