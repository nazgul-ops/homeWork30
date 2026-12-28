package kg.attractor.java.homework;

import com.google.gson.Gson;
import kg.attractor.java.homework.domain.Item;
import kg.attractor.java.homework.domain.Order;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class RestaurantOrders {
    private List<Order> orders;

    private RestaurantOrders(String fileName) {
        var filePath = Path.of("data", fileName);
        Gson gson = new Gson();
        try {
            orders = List.of(gson.fromJson(Files.readString(filePath), Order[].class));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static RestaurantOrders read(String fileName) {
        var ro = new RestaurantOrders(fileName);
        ro.getOrders().forEach(Order::calculateTotal);
        return ro;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void printOrders() {
        orders.forEach(System.out::println);
    }

    public List<Order> topExpensive(int n) {
        return orders.stream()
                .sorted(Comparator.comparingDouble(Order::getTotal).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    public List<Order> topCheapest(int n) {
        return orders.stream()
                .sorted(Comparator.comparingDouble(Order::getTotal))
                .limit(n)
                .collect(Collectors.toList());
    }

    public List<Order> homeDeliveryOrders() {
        return orders.stream()
                .filter(Order::isHomeDelivery)
                .collect(Collectors.toList());
    }

    public Order maxHomeDelivery() {
        return orders.stream()
                .filter(Order::isHomeDelivery)
                .reduce((a, b) -> a.getTotal() >= b.getTotal() ? a : b)
                .orElse(null);
    }

    public Order minHomeDelivery() {
        return orders.stream()
                .filter(Order::isHomeDelivery)
                .reduce((a, b) -> a.getTotal() <= b.getTotal() ? a : b)
                .orElse(null);
    }

    public List<Order> ordersBetween(double minOrderTotal, double maxOrderTotal) {
        return orders.stream()
                .filter(o -> o.getTotal() > minOrderTotal && o.getTotal() < maxOrderTotal)
                .collect(Collectors.toList());
    }

    public double totalSumOfAllOrders() {
        return orders.stream()
                .mapToDouble(Order::getTotal)
                .sum();
    }

    public List<String> uniqueSortedEmails() {
        TreeSet<String> emails = orders.stream()
                .map(o -> o.getCustomer().getEmail())
                .collect(Collectors.toCollection(TreeSet::new));
        return List.copyOf(emails);
    }

    public Map<String, List<Order>> ordersByCustomerName() {
        return orders.stream()
                .collect(Collectors.groupingBy(o -> o.getCustomer().getFullName()));
    }

    public Map<String, Double> totalByCustomerName() {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getCustomer().getFullName(),
                        Collectors.summingDouble(Order::getTotal)
                ));
    }

    public String topCustomerByTotal() {
        return totalByCustomerName().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public String lowestCustomerByTotal() {
        return totalByCustomerName().entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public Map<String, Integer> soldItemsCount() {
        return orders.stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        Item::getName,
                        Collectors.summingInt(Item::getAmount)
                ));
    }

    public List<String> emailsByItemName(String itemName) {
        return orders.stream()
                .filter(o -> o.getItems().stream().anyMatch(i -> i.getName().equals(itemName)))
                .map(o -> o.getCustomer().getEmail())
                .distinct()
                .collect(Collectors.toList());
    }
}