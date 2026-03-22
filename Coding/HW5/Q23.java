package HW5;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Q23 {

    // ================== Solution 1: synchronized + wait/notify ==================
    private static final Object lock1 = new Object();
    private static boolean oddTurn1 = true;

    // ================== Solution 2: ReentrantLock + Condition ==================
    private static ReentrantLock lock2 = new ReentrantLock();
    private static Condition condition2 = lock2.newCondition();
    private static boolean oddTurn2 = true;

    public static void main(String[] args) {

        // ----------- Solution 1 Threads -----------
        Thread odd1 = new Thread(() -> {
            for (int i = 1; i <= 9; i += 2) {
                synchronized (lock1) {
                    while (!oddTurn1) {
                        try {
                            lock1.wait();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    System.out.print(i + " ");
                    oddTurn1 = false;
                    lock1.notify();
                }
            }
        });

        Thread even1 = new Thread(() -> {
            for (int i = 2; i <= 10; i += 2) {
                synchronized (lock1) {
                    while (oddTurn1) {
                        try {
                            lock1.wait();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    System.out.print(i + " ");
                    oddTurn1 = true;
                    lock1.notify();
                }
            }
        });

        // ----------- Solution 2 Threads -----------
        Thread odd2 = new Thread(() -> {
            for (int i = 1; i <= 9; i += 2) {
                lock2.lock();
                try {
                    while (!oddTurn2) {
                        condition2.await();
                    }
                    System.out.print(i + " ");
                    oddTurn2 = false;
                    condition2.signal();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } finally {
                    lock2.unlock();
                }
            }
        });

        Thread even2 = new Thread(() -> {
            for (int i = 2; i <= 10; i += 2) {
                lock2.lock();
                try {
                    while (oddTurn2) {
                        condition2.await();
                    }
                    System.out.print(i + " ");
                    oddTurn2 = true;
                    condition2.signal();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                } finally {
                    lock2.unlock();
                }
            }
        });


        //  Solution 1
        odd1.start();
        even1.start();

        // Solution 2
        // odd2.start();
        // even2.start();
    }
}
