package com.chuwa.tutorial.t08_multithreading.c05_waitNotify;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class OddEvenReentrantLock {
    private static final Lock LOCK = new ReentrantLock();
    private static final Condition TURN = LOCK.newCondition();
    private static final int MAX_NUMBER = 10;
    private static int current = 1;
    private static boolean oddTurn = true;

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
                LOCK.lock();
                try {
                    while (current <= MAX_NUMBER && oddTurn != odd) {
                        TRY_AWAIT();
                    }

                    if (current > MAX_NUMBER) {
                        TURN.signalAll();
                        return;
                    }

                    System.out.printf("%s: %d%n", Thread.currentThread().getName(), current);
                    current++;
                    oddTurn = !oddTurn;
                    TURN.signalAll();
                } finally {
                    LOCK.unlock();
                }
            }
        }

        private void TRY_AWAIT() {
            try {
                TURN.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
