package com.chuwa.tutorial.t08_multithreading.c05_waitNotify;

public class OddEvenWaitNotify {
    private static final Object MONITOR = new Object();
    private static final int MAX_NUMBER = 10;
    private static int current = 1;

    public static void main(String[] args) throws InterruptedException {
        Thread oddPrinter = new Thread(new Printer(true));
        Thread evenPrinter = new Thread(new Printer(false));

        oddPrinter.start();
        evenPrinter.start();

        oddPrinter.join();
        evenPrinter.join();
    }

    private static class Printer implements Runnable {
        private final boolean odd;

        Printer(boolean odd) {
            this.odd = odd;
        }

        @Override
        public void run() {
            while (true) {
                synchronized (MONITOR) {
                    while (current <= MAX_NUMBER && ((current % 2 == 1) != odd)) {
                        try {
                            MONITOR.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }

                    if (current > MAX_NUMBER) {
                        MONITOR.notifyAll();
                        return;
                    }

                    System.out.printf("%s: %d%n", Thread.currentThread().getName(), current);
                    current++;
                    MONITOR.notifyAll();
                }
            }
        }
    }
}
