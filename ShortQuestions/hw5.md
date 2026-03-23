Answer to Question 2

public class Singleton {
    private static volatile Singleton instance;
    private Singleton() {}

    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }
}

Answer to Question 3

// Create a pool with 10 fixed threads
ExecutorService executor = Executors.newFixedThreadPool(10);

// Submit a task
executor.execute(() -> {
    System.out.println("Task executed by: " + Thread.currentThread().getName());
});

// Always remember to shut it down
executor.shutdown();

Answer to Question 4

Feature,Runnable,Callable<V>
Method Name,run(),call()
Return Value,void (Returns nothing),Returns a result (Generic V)
Exceptions,Cannot throw checked exceptions,Can throw checked exceptions
Usage,Used with Thread or Executor,Used primarily with ExecutorService.submit()

Answer to Question 5

t.start(): This tells the JVM to create a new OS thread, set up a new stack, and then call the run() method in that new thread. It enables asynchronous execution.

t.run(): This is just a regular method call. It executes the code inside the current thread (e.g., the main thread). It is synchronous and does not start a new thread.

Answer to Question 6
Implementing the Runnable interface is generally considered better than extending the Thread class for three main reasons:

Java's Single Inheritance: Since Java only allows a class to extend one parent, extending Thread prevents you from inheriting from any other class. Implementing Runnable leaves your inheritance option open.

Separation of Concerns: Runnable separates the task (the code to run) from the runner (the Thread object). This makes your code cleaner and more modular.

Thread Pooling: Runnable tasks are easily submitted to ExecutorService and thread pools, which is the standard way to handle concurrency in professional environments.

Answer to Question 7
A thread in Java can be in one of the following 6 states (as defined by Thread.State):

NEW: Created but start() hasn't been called.

RUNNABLE: Executing in the JVM (might be waiting for the OS processor).

BLOCKED: Waiting for a monitor lock to enter a synchronized block/method.

WAITING: Waiting indefinitely for another thread to perform a particular action (e.g., Object.wait() or join()).

TIMED_WAITING: Waiting for a specified waiting time (e.g., Thread.sleep(ms) or wait(ms)).

TERMINATED: The thread has completed execution.

Answer to Question 8
Deadlock occurs when two threads are stuck waiting for each other to release a resource.

Demonstration (Deadlock):

public class DeadlockDemo {
    public static void main(String[] args) {
        Object lock1 = new Object();
        Object lock2 = new Object();

        new Thread(() -> {
            synchronized (lock1) {
                try { Thread.sleep(50); } catch (Exception e) {}
                synchronized (lock2) { } // Thread 1 waits for lock2
            }
        }).start();

        new Thread(() -> {
            synchronized (lock2) {
                synchronized (lock1) { } // Thread 2 waits for lock1
            }
        }).start();
    }
}
Resolution:
The simplest way to resolve/prevent deadlock is Lock Ordering. Ensure all threads acquire locks in the exact same order (e.g., always lock1, then lock2).

Answer to Question 9
Threads communicate primarily through Shared Objects and Signaling mechanisms:

Wait/Notify: Using object.wait(), object.notify(), and object.notifyAll() within synchronized blocks.

Condition Variables: Using condition.await() and condition.signal() with ReentrantLock.

Blocking Queues: High-level structures (like ArrayBlockingQueue) where one thread puts data and another takes it, handling the waiting logic automatically.

Volatile Keyword: Ensuring one thread's changes to a flag are immediately visible to others.

Answer to Question 10
The difference lies in what is being locked:

Object Lock: Synchronizes on a specific instance of a class.

Usage: synchronized(this) or a non-static synchronized method.

Effect: Two threads can execute the same method simultaneously if they use different objects.

Class Lock: Synchronizes on the Class object (the blueprint).

Usage: synchronized(Service.class) or a static synchronized method.

Effect: Only one thread can execute that code across all instances of the class at once.

Answer to Question 11
The join() method allows one thread to wait for the completion of another.

If Thread A calls threadB.join(), Thread A will pause (enter WAITING state) and won't continue until Thread B has finished its work.

It is essentially saying: "I can't move forward until you are done."

Answer to Question 12
The yield() method is a "hint" to the thread scheduler.

It tells the JVM: "I'm willing to give up my current use of the CPU so other threads of the same priority can run."

Note: The scheduler is free to ignore this hint. It doesn't put the thread into a blocked or waiting state; the thread remains in the RUNNABLE state and could potentially be picked to run again immediately.

Answer to Question 13
A ThreadPool is a managed collection of worker threads that are kept alive to execute multiple tasks. Instead of creating a new thread for every task (which is expensive), tasks are submitted to a TaskQueue.

TaskQueue: This is a thread-safe buffer (usually a BlockingQueue) that holds tasks waiting to be executed if all threads in the pool are currently busy.

Main Types (via Executors factory):

FixedThreadPool: A set number of threads.

CachedThreadPool: Creates new threads as needed, reuses idle ones; good for many short-lived tasks.

SingleThreadExecutor: Exactly one thread; ensures tasks execute sequentially.

ScheduledThreadPool: For tasks that need to run after a delay or periodically.

Answer to Question 14
Library: The core functionality is in the java.util.concurrent (JUC) package.

Interface: The ExecutorService interface provides the main management functions (submit, shutdown, etc.), while Executor is the top-level functional interface.

Answer to Question 15
You can submit tasks in two primary ways:

execute(Runnable): For tasks that don't return a result (fire and forget).

submit(Callable<T>): Returns a Future<T> object that allows you to retrieve the result later or check for exceptions.

Answer to Question 16
Resource Management: Reduces the overhead of constant thread creation/destruction.

Performance: Improves response time because threads are already "warm" and ready.

Stability: Prevents the system from crashing due to "out of memory" errors caused by spawning too many threads.

Controlled Concurrency: Limits the number of active threads to match hardware capabilities.

Answer to Question 17
shutdown(): "Graceful" shutdown. It stops accepting new tasks but allows previously submitted tasks (including those in the queue) to finish.

shutdownNow(): "Aggressive" shutdown. It attempts to stop all actively executing tasks (via interrupts) and returns a list of tasks that were waiting in the queue but never started.

Answer to Question 18
Atomic classes (like AtomicInteger) provide lock-free, thread-safe operations on single variables using CAS (Compare-And-Swap) hardware instructions.

Types: AtomicInteger, AtomicLong, AtomicBoolean, and AtomicReference<V>.

Example:

Java
AtomicInteger count = new AtomicInteger(0);
count.incrementAndGet(); // Atomic ++i
count.compareAndSet(1, 10); // If current is 1, set to 10
When to use: Use them for simple counters or flags where using synchronized would be overkill and too slow.

Answer to Question 19
Concurrent Collections are specialized data structures designed for high-performance multi-threaded access without locking the entire structure.

ConcurrentHashMap: Lock-striping allows multiple threads to read/write different segments simultaneously.

CopyOnWriteArrayList: Thread-safe version of ArrayList; creates a new copy on every modification (good for mostly-read lists).

ArrayBlockingQueue / LinkedBlockingQueue: Used for producer-consumer patterns.

Answer to Question 20
Synchronized (Built-in): Easy to use, automatically released; good for simple logic.

ReentrantLock: Advanced features like "fairness," attempt-to-lock (tryLock), and interrupts.

ReadWriteLock: Allows multiple readers simultaneously but only one writer; massive performance boost for read-heavy apps.

Optimistic Lock (StampedLock): Extremely fast; assumes no conflict occurs and validates at the end.

Answer to Question 21
Future: A placeholder for a result that hasn't arrived yet. It is "blocking" (you have to call .get() and wait).

CompletableFuture: A powerful evolution that allows "chaining" tasks (Callback-style).

Main Methods: thenApply() (transform result), thenAccept() (consume result), exceptionally() (handle errors), and allOf() (wait for many tasks).

Answer to Question 23
1. Using Synchronized (Wait/Notify)
public class OddEvenWaitNotify {
    private int count = 1;
    private final Object lock = new Object();

    public void printNumbers(boolean isEven) {
        while (count <= 10) {
            synchronized (lock) {
                if ((count % 2 == 0) != isEven) {
                    try { lock.wait(); } catch (InterruptedException e) {}
                } else {
                    if (count <= 10) System.out.println(Thread.currentThread().getName() + ": " + count++);
                    lock.notify();
                }
            }
        }
    }
}
2. Using ReentrantLock (Await/Signal)
public class OddEvenLock {
    private final Lock lock = new ReentrantLock();
    private final Condition condition = lock.newCondition();
    private int count = 1;

    public void print(boolean even) {
        while (count <= 10) {
            lock.lock();
            try {
                if ((count % 2 == 0) != even) {
                    condition.await();
                } else {
                    if (count <= 10) System.out.println(count++);
                    condition.signal();
                }
            } catch (Exception e) {} finally { lock.unlock(); }
        }
    }
}

Answer to Question 24

public class RandomThreads {
    public static void main(String[] args) {
        ExecutorService es = Executors.newFixedThreadPool(3);
        es.execute(() -> printRange(1, 10));
        es.execute(() -> printRange(11, 20));
        es.execute(() -> printRange(21, 22));
        es.shutdown();
    }
    private static void printRange(int start, int end) {
        for (int i = start; i <= end; i++) System.out.print(i + " ");
    }
}

Answer to Question 25
These homework exercises focus on the power of CompletableFuture for handling non-blocking, asynchronous tasks and orchestrating multiple API calls.

1. Homework 1: Async Sum and Product
This simple program demonstrates supplyAsync for starting tasks and thenAccept for consuming the results.

import java.util.concurrent.CompletableFuture;

public class AsyncMath {
    public static void main(String[] args) throws Exception {
        int a = 10, b = 5;

        // Calculate Sum asynchronously
        CompletableFuture<Integer> sumFuture = CompletableFuture.supplyAsync(() -> a + b);
        
        // Calculate Product asynchronously
        CompletableFuture<Integer> prodFuture = CompletableFuture.supplyAsync(() -> a * b);

        // Combine and print results
        sumFuture.thenAccept(sum -> System.out.println("Sum: " + sum));
        prodFuture.thenAccept(prod -> System.out.println("Product: " + prod));

        // Block main thread briefly to see results before program exits
        CompletableFuture.allOf(sumFuture, prodFuture).join();
    }
}
2. Homework 2: Merging Data from Three APIs
In a real-world scenario, you want to fetch independent data (Products, Reviews, Inventory) in parallel to save time. We use thenCombine or allOf to merge them.

import java.util.concurrent.CompletableFuture;

public class OnlineStoreAsync {
    public static void main(String[] args) {
        // Task 1: Fetch Products
        CompletableFuture<String> productsFuture = CompletableFuture.supplyAsync(() -> {
            simulateDelay();
            return "Laptop, Smartphone"; 
        });

        // Task 2: Fetch Reviews
        CompletableFuture<String> reviewsFuture = CompletableFuture.supplyAsync(() -> {
            simulateDelay();
            return "Average 4.5 Stars";
        });

        // Task 3: Fetch Inventory
        CompletableFuture<String> inventoryFuture = CompletableFuture.supplyAsync(() -> {
            simulateDelay();
            return "In Stock: 50 units";
        });

        // Merge all data when finished
        CompletableFuture<String> combinedData = CompletableFuture.allOf(productsFuture, reviewsFuture, inventoryFuture)
                .thenApply(v -> {
                    String p = productsFuture.join();
                    String r = reviewsFuture.join();
                    String i = inventoryFuture.join();
                    return String.format("Store Data: [Products: %s | %s | %s]", p, r, i);
                });

        System.out.println(combinedData.join());
    }

    private static void simulateDelay() {
        try { Thread.sleep(1000); } catch (InterruptedException e) {}
    }
}
3. Homework 3: Exception Handling for APIs
When dealing with network calls (like the GitHub or Fake APIs mentioned), things often go wrong. We use .exceptionally() to provide fallback values.

import java.util.concurrent.CompletableFuture;

public class StoreWithExceptionHandling {
    public static void main(String[] args) {
        
        CompletableFuture<String> productTask = CompletableFuture.supplyAsync(() -> {
            if (Math.random() > 0.5) throw new RuntimeException("API Connection Failed!");
            return "MacBook Pro";
        }).exceptionally(ex -> {
            // Log the error
            System.err.println("Logging Exception: " + ex.getMessage());
            // Return default value
            return "Product Info Unavailable"; 
        });

        CompletableFuture<String> inventoryTask = CompletableFuture.supplyAsync(() -> "10 units")
                .exceptionally(ex -> "Inventory Check Failed");

        // Merge results
        productTask.thenCombine(inventoryTask, (p, i) -> p + " - " + i)
                   .thenAccept(System.out::println)
                   .join();
    }
}