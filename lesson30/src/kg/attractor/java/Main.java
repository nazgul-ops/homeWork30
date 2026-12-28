package kg.attractor.java;

import kg.attractor.java.homework.RestaurantOrders;
import kg.attractor.java.lesson.MovieCollection;

public class Main {

    public static void main(String[] args) {
        var movieCollection = MovieCollection.readFromJson();

        var restaurantOrders = RestaurantOrders.read("orders_100.json");
        var orders = restaurantOrders.getOrders();

        System.out.println("Orders count: " + orders.size());
        System.out.println("Total sum: " + restaurantOrders.totalSumOfAllOrders());
        System.out.println("Top customer: " + restaurantOrders.topCustomerByTotal());
        System.out.println("Unique emails: " + restaurantOrders.uniqueSortedEmails().size());
    }
}