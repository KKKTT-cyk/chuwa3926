package HW5;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class Q25 {

    public static void main(String[] args) {
        System.out.println("===== HW1 =====");
        hw1();

        System.out.println("\n===== HW2 =====");
        hw2();

        System.out.println("\n===== HW3 =====");
        hw3();
    }

    // ================= HW1 =================
    // sync sum and product
    public static void hw1() {
        int a = 2, b = 3;

        CompletableFuture<Integer> sumFuture =
                CompletableFuture.supplyAsync(() -> a + b);

        CompletableFuture<Integer> productFuture =
                CompletableFuture.supplyAsync(() -> a * b);

        System.out.println("sum = " + sumFuture.join());
        System.out.println("product = " + productFuture.join());
    }

    // ================= HW2 =================
    // concurrent call 3 apis
    public static void hw2() {

        CompletableFuture<String> products =
                CompletableFuture.supplyAsync(() ->
                        callAPI("https://jsonplaceholder.typicode.com/posts"));

        CompletableFuture<String> reviews =
                CompletableFuture.supplyAsync(() ->
                        callAPI("https://jsonplaceholder.typicode.com/comments"));

        CompletableFuture<String> inventory =
                CompletableFuture.supplyAsync(() ->
                        callAPI("https://jsonplaceholder.typicode.com/users"));

        // 等全部完成
        CompletableFuture.allOf(products, reviews, inventory).join();

        System.out.println("Products length: " + products.join().length());
        System.out.println("Reviews length: " + reviews.join().length());
        System.out.println("Inventory length: " + inventory.join().length());
    }

    // ================= HW3 =================
    // Exception + fallback
    public static void hw3() {

        CompletableFuture<String> products =
                CompletableFuture.supplyAsync(() ->
                        callAPI("https://jsonplaceholder.typicode.com/posts"));

        // Wrong api
        CompletableFuture<String> reviews =
                CompletableFuture.supplyAsync(() ->
                        callAPI("https://jsonplaceholder.typicode.com/invalid"))
                        .exceptionally(ex -> {
                            System.out.println("reviews API failed: " + ex.getMessage());
                            return "default reviews";
                        });

        CompletableFuture<String> inventory =
                CompletableFuture.supplyAsync(() ->
                        callAPI("https://jsonplaceholder.typicode.com/users"));

        CompletableFuture.allOf(products, reviews, inventory).join();

        System.out.println("Products length: " + products.join().length());
        System.out.println("Reviews: " + reviews.join());
        System.out.println("Inventory length: " + inventory.join().length());
    }

    // ================= Tool Methods =================
    // Call HTTP API
    public static String callAPI(String url) {
        try {
            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.body();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
