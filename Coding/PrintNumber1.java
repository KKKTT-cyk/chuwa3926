package com.chuwa.exercise.t08_multithreading;

import java.util.stream.IntStream;

public class PrintNumber1 {
    public static void main(String[] args) {
        Thread first = createPrinter(1, 10);
        Thread second = createPrinter(11, 20);
        Thread third = createPrinter(21, 22);

        first.start();
        second.start();
        third.start();

        try {
            first.join();
            second.join();
            third.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static Thread createPrinter(int start, int end) {
        return new Thread(() -> IntStream.rangeClosed(start, end).forEach(number -> {
            System.out.printf("%s: %d%n", Thread.currentThread().getName(), number);
            try {
                Thread.sleep(5);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
    }
}
