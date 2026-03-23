
2. **Write a thread-safe singleton class**
Using the Double-Checked Locking approach:

```java
public class Singleton {
    // Volatile prevents memory writes from being re-ordered
    private static volatile Singleton instance;
    
    private Singleton() { }
    
    public static Singleton getInstance() {
        if (instance == null) { // First check (no locking)
            synchronized (Singleton.class) {
                if (instance == null) { // Second check (with locking)
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }
}
```

3. **How to create a new thread (Including Thread Pool approach)?**
There are 4 main ways to create threads in Java:
- **Extending Thread class:** `class MyThread extends Thread { public void run() {} }` then `new MyThread().start();`
- **Implementing Runnable interface:** `class MyRunnable implements Runnable { public void run() {} }` then `new Thread(new MyRunnable()).start();`
- **Implementing Callable interface:** `class MyCallable implements Callable<String> { public String call() {} }` (used with FutureTask or ExecutorService).
- **Using a Thread Pool:** ```java
ExecutorService executor = Executors.newFixedThreadPool(5);
executor.submit(() -> System.out.println("Thread pool task executing"));
executor.shutdown();


4. **Difference between Runnable and Callable?**
- **Runnable:** Its `run()` method does not return a value (void) and cannot throw checked exceptions.
- **Callable:** Its `call()` method returns a result (via a `Future` object) and is allowed to throw checked exceptions.

5. **What is the difference between t.start() and t.run()?**
- **t.start():** Creates a new, separate thread of execution and then invokes the `run()` method inside that new thread.
- **t.run():** Does not create a new thread. It simply executes the `run()` method in the current, calling thread like a normal method call.

6. **Which way of creating threads is better: Thread class or Runnable interface?**
Implementing the `Runnable` interface is generally better. Since Java does not support multiple inheritance, extending the `Thread` class prevents your class from extending any other class. `Runnable` also logically separates the task being executed from the thread running it, making it easier to use with Thread Pools (Executor framework).

7. **What are the thread statuses?**
According to `Thread.State` enum, the statuses are:
- `NEW`: Thread created but `start()` not yet called.
- `RUNNABLE`: Executing in the JVM (could be running or waiting for CPU time).
- `BLOCKED`: Waiting for a monitor lock to enter/re-enter a synchronized block.
- `WAITING`: Waiting indefinitely for another thread to perform a particular action (e.g., `Object.wait()`).
- `TIMED_WAITING`: Waiting for another thread for a specified maximum time (e.g., `Thread.sleep()`).
- `TERMINATED`: The thread has completed its execution.

8. **Demonstrate deadlock and how to resolve it in Java code.**
**Deadlock Code:**

```java
public class DeadlockDemo {
    public static void main(String[] args) {
        final Object lock1 = new Object();
        final Object lock2 = new Object();

        Thread t1 = new Thread(() -> {
            synchronized (lock1) {
                System.out.println("Thread 1: Locked lock1");
                try { Thread.sleep(100); } catch (InterruptedException e) {}
                synchronized (lock2) {
                    System.out.println("Thread 1: Locked lock2");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lock2) {
                System.out.println("Thread 2: Locked lock2");
                try { Thread.sleep(100); } catch (InterruptedException e) {}
                synchronized (lock1) {
                    System.out.println("Thread 2: Locked lock1");
                }
            }
        });

        t1.start();
        t2.start();
    }
}
```

**Resolution:** Always acquire locks in the same consistent order.

```java
// Fix t2 to acquire lock1 before lock2
Thread t2Resolved = new Thread(() -> {
    synchronized (lock1) {
        System.out.println("Thread 2: Locked lock1");
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        synchronized (lock2) {
            System.out.println("Thread 2: Locked lock2");
        }
    }
});
```

9. **How do threads communicate each other?**

Threads traditionally communicate using `wait()`, `notify()`, and `notifyAll()` methods within synchronized blocks. In modern Java, threads often communicate via higher-level concurrency utilities from `java.util.concurrent`, such as `BlockingQueue`, `CountDownLatch`, `CyclicBarrier`, or `Semaphore`.

10. **What’s the difference between class lock and object lock?**
- **Object Lock:** Applied to a specific instance (`synchronized(this)` or non-static `synchronized` methods). It prevents multiple threads from executing synchronized blocks on that *same specific object* instance simultaneously.
- **Class Lock:** Applied to the Class object itself (`synchronized(MyClass.class)` or `static synchronized` methods). It prevents multiple threads from entering any static synchronized blocks in *all instances* of that class simultaneously.

11. **What is join() method?**
The `join()` method forces the current thread to wait until the thread on which `join()` was called finishes its execution (terminates). For example, if `main` thread calls `t1.join()`, `main` stops executing until `t1` finishes.

12. **What is yield() method?**
`yield()` is a static method that acts as a hint to the thread scheduler that the current thread is willing to pause its execution to allow other threads of the same priority to execute. The scheduler can ignore this hint.

13. **What is ThreadPool? How many types of ThreadPool? What is the TaskQueue in ThreadPool?**
- **ThreadPool:** A managed group of worker threads that are reused to execute tasks, avoiding the overhead of creating and destroying threads constantly.
- **Types (created via `Executors` factory):** 1. FixedThreadPool 2. CachedThreadPool 3. SingleThreadExecutor 4. ScheduledThreadPool 5. WorkStealingPool
- **TaskQueue:** A BlockingQueue (like `LinkedBlockingQueue` or `SynchronousQueue`) used by the ThreadPool to hold tasks that are waiting to be picked up and executed by available worker threads.

14. **Which Library is used to create ThreadPool? Which Interface provides main functions of thread-pool?**
- **Library:** `java.util.concurrent`
- **Main Interface:** `ExecutorService` (which extends `Executor`).

15. **How to submit a task to ThreadPool?**
You can submit tasks using:
- `execute(Runnable task)`: Submits a Runnable, returns void.
- `submit(Runnable task)` / `submit(Callable task)`: Submits a task and returns a `Future` object to track the task's result or status.

16. **What is the advantage of ThreadPool?**
- **Better performance:** Reusing existing threads removes the CPU and memory overhead of thread creation/destruction.
- **Resource Management:** Limits the maximum number of active threads, preventing OutOfMemory errors and system crashes.
- **Simplified control:** Provides built-in methods for scheduling, shutting down, and tracking task completion.

17. **Difference between shutdown() and shutdownNow() methods of executor**
- **shutdown():** Initiates an orderly shutdown. No *new* tasks are accepted, but all previously submitted tasks (running and in the queue) are allowed to finish.
- **shutdownNow():** Attempts to aggressively stop all actively running tasks (usually by interrupting them) and halts the processing of waiting tasks in the queue. It returns a list of tasks that were in the queue and never executed.

18. **What is Atomic classes? Types? Code example & when to use it?**
- **What:** Classes in `java.util.concurrent.atomic` that support lock-free, thread-safe operations on single variables using Compare-And-Swap (CAS) CPU instructions.
- **Types:** `AtomicInteger`, `AtomicLong`, `AtomicBoolean`, `AtomicReference`, etc.
- **When to use:** Use them when you need thread-safe counters, flags, or references without the performance hit of traditional `synchronized` blocks.

**Code Example:**

```java
AtomicInteger counter = new AtomicInteger(0);

// Thread safe increment
int newValue = counter.incrementAndGet();

// Thread safe check and update
boolean success = counter.compareAndSet(1, 5); // If current value is 1, set to 5

int currentValue = counter.get();
```

19. **What is the concurrent collections? Can you list some concurrent data structures?**


Concurrent collections are thread-safe data structures found in `java.util.concurrent` optimized for highly concurrent environments. They use advanced techniques like lock striping or Copy-On-Write instead of locking the entire collection.
- `ConcurrentHashMap`
- `CopyOnWriteArrayList`
- `CopyOnWriteArraySet`
- `BlockingQueue` (e.g., `ArrayBlockingQueue`, `LinkedBlockingQueue`)

20. **What kind of locks do you know? What is the advantage of each lock?**
- **Intrinsic Lock (`synchronized`):** Built-in, easy to use, automatically releases the lock when the block exits or throws an exception.
- **ReentrantLock:** Implements `Lock`. Allows fairness (longest waiting thread gets lock first), interruptible lock waits, and non-blocking lock attempts (`tryLock()`).
- **ReadWriteLock (e.g., `ReentrantReadWriteLock`):** Maintains a pair of locks (one for read, one for write). Advantageous for read-heavy operations, as multiple threads can read simultaneously while writing requires exclusive access.
- **StampedLock:** An advanced, highly optimized lock introduced in Java 8 that provides optimistic reading, offering better performance than ReadWriteLock when contention is low.

21. **What is Future and CompletableFuture? List some main methods of CompletableFuture.**
- **Future:** An interface representing the result of an asynchronous computation. You can check if it's done, wait for it, and retrieve the result, but it lacks the ability to manually complete it or chain multiple asynchronous operations without blocking.
- **CompletableFuture:** An extension of `Future` (and `CompletionStage`) introduced in Java 8. It allows you to build complex, non-blocking asynchronous pipelines, combine multiple futures, handle exceptions functionally, and manually complete the future.
- **Main Methods:**
  - *Creation:* `supplyAsync()`, `runAsync()`
  - *Chaining:* `thenApply()`, `thenAccept()`, `thenRun()`
  - *Combining:* `thenCombine()`, `thenCompose()`, `allOf()`, `anyOf()`
  - *Exception Handling:* `exceptionally()`, `handle()`