package com.chuwa.exercise.t08_multithreading;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class CompletableFutureHomework {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public static void main(String[] args) {
        homework1();
        homework2And3();
    }

    private static void homework1() {
        int a = 7;
        int b = 5;

        CompletableFuture<Integer> sumFuture = CompletableFuture.supplyAsync(() -> a + b);
        CompletableFuture<Integer> productFuture = CompletableFuture.supplyAsync(() -> a * b);

        sumFuture.thenAcceptBoth(productFuture, (sum, product) ->
                System.out.printf("Homework 1 -> sum: %d, product: %d%n", sum, product))
                .join();
    }

    private static void homework2And3() {
        CompletableFuture<ApiResponse> products = fetchWithFallback(
                "https://jsonplaceholder.typicode.com/posts/1", "products");
        CompletableFuture<ApiResponse> reviews = fetchWithFallback(
                "https://jsonplaceholder.typicode.com/comments?postId=1", "reviews");
        CompletableFuture<ApiResponse> inventory = fetchWithFallback(
                "https://jsonplaceholder.typicode.com/users/1", "inventory");

        CompletableFuture<Void> allFetched = CompletableFuture.allOf(products, reviews, inventory);

        allFetched.thenRun(() -> {
            ApiResponse merged = ApiResponse.merge(products.join(), reviews.join(), inventory.join());
            System.out.println("Homework 2+3 -> merged payload: " + merged.payload());
        }).join();
    }

    private static CompletableFuture<ApiResponse> fetchWithFallback(String url, String source) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> new ApiResponse(source, response.body()))
                .exceptionally(ex -> {
                    Throwable cause = ex instanceof CompletionException ? ex.getCause() : ex;
                    logError(source, cause);
                    return ApiResponse.defaultFor(source);
                });
    }

    private static void logError(String source, Throwable throwable) {
        System.err.printf("[%s] API call failed: %s%n", source, throwable.getMessage());
    }

    private record ApiResponse(String source, String payload) {
        private static ApiResponse defaultFor(String source) {
            return new ApiResponse(source, "{\"message\":\"default " + source + "\"}");
        }

        private static ApiResponse merge(ApiResponse products, ApiResponse reviews, ApiResponse inventory) {
            String mergedPayload = String.join(" | ", products.source(), reviews.source(), inventory.source());
            mergedPayload += " -> " + products.payload().hashCode();
            return new ApiResponse("merged", mergedPayload);
        }
    }
}
