# Java Multithreading Homework 5 Answers
**Submitted by:** Liwen Wang

## 1. Class-level lock vs object-level lock

**Object-level lock**
- Used when a `synchronized` **instance method** is called, or when code uses `synchronized(this)` / `synchronized(someObject)`.
- The lock belongs to a **specific object instance**.
- Different objects have different locks, so two threads can enter synchronized instance methods **at the same time** if they are using **different objects**.

**Class-level lock**
- Used when a `synchronized` **static method** is called, or when code uses `synchronized(MyClass.class)`.
- The lock belongs to the **Class object**.
- All instances of that class share the same class lock.

### Example
```java
class Counter {
    public synchronized void objectLockMethod() {
        // locks this object
    }

    public static synchronized void classLockMethod() {
        // locks Counter.class
    }
}
```

---

## 2. Write a thread-safe singleton class

### A solution using the **Initialization-on-demand holder idiom**

```java
public final class Singleton {
    private Singleton() {
        // prevent external instantiation
    }

    private static class Holder {
        private static final Singleton INSTANCE = new Singleton();
    }

    public static Singleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

This is thread-safe because:
- The inner class is loaded only when `getInstance()` is first called-lazy initialization.
- Class loading in Java is thread-safe.

### Another solution using enum
```java
public enum SingletonEnum {
    INSTANCE;

    public void doSomething() {
        System.out.println("Singleton enum method");
    }
}
```

This is also thread-safe and protects against serialization/reflection issues.

---

## 3. How to create a new thread (also consider Thread Pool)

### Option 1: Extend `Thread`
```java
class MyThread extends Thread {
    @Override
    public void run() {
        System.out.println("Running in " + Thread.currentThread().getName());
    }
}

public class Demo1 {
    public static void main(String[] args) {
        Thread t = new MyThread();
        t.start();
    }
}
```

### Option 2: Implement `Runnable`
```java
class MyTask implements Runnable {
    @Override
    public void run() {
        System.out.println("Runnable task in " + Thread.currentThread().getName());
    }
}

public class Demo2 {
    public static void main(String[] args) {
        Thread t = new Thread(new MyTask());
        t.start();
    }
}
```

### Option 3: Implement `Callable` with `Future`
```java
import java.util.concurrent.*;

public class Demo3 {
    public static void main(String[] args) throws Exception {
        Callable<Integer> task = () -> 1 + 2;
        FutureTask<Integer> futureTask = new FutureTask<>(task);
        Thread t = new Thread(futureTask);
        t.start();

        System.out.println("Result = " + futureTask.get());
    }
}
```

### Option 4: Use a Thread Pool (**recommended for most real applications**)
```java
import java.util.concurrent.*;

public class Demo4 {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);

        pool.submit(() -> System.out.println("Task 1: " + Thread.currentThread().getName()));
        Future<Integer> future = pool.submit(() -> 100);

        System.out.println("Future result = " + future.get());
        pool.shutdown();
    }
}
```

---

## 4. Difference between `Runnable` and `Callable`

| Feature | Runnable | Callable |
|---|---|---|
| Package | `java.lang` | `java.util.concurrent` |
| Method | `run()` | `call()` |
| Return value | No | Yes |
| Checked exception | Cannot throw checked exceptions directly | Can throw checked exceptions |
| Used with | `Thread`, `ExecutorService` | `ExecutorService`, `Future`, `FutureTask` |

### Example
```java
Runnable r = () -> System.out.println("No return value");
Callable<Integer> c = () -> 42;
```

---

## 5. Difference between `t.start()` and `t.run()`

### `t.start()`
- Creates a **new thread**.
- JVM schedules that thread and then calls `run()` on that new thread.
- Runs concurrently with the main thread.

### `t.run()`
- Just a normal method call.
- No new thread is created.
- Runs on the **current thread**.

### Example
```java
public class StartVsRun {
    public static void main(String[] args) {
        Thread t = new Thread(() -> {
            System.out.println("Inside run(): " + Thread.currentThread().getName());
        });

        t.run();   // runs on main thread
        t.start(); // runs on a new thread
    }
}
```

---

## 6. Which way of creating threads is better: `Thread` class or `Runnable` interface?

Usually, **`Runnable` is better** because:
- Your task logic is separated from the thread itself.
- Your class can still extend another class (Java only supports single inheritance).
- It is easier to reuse the same task in a thread pool.
- It creates a better design for real applications.

Only extending `Thread` when you truly want to customize thread behavior itself.

---

## 7. What are the thread statuses?

Java thread states in `Thread.State`:

1. **NEW** - thread created but not started yet
2. **RUNNABLE** - ready to run or currently running
3. **BLOCKED** - waiting to acquire a monitor lock
4. **WAITING** - waiting indefinitely for another thread to act
5. **TIMED_WAITING** - waiting for a specified time
6. **TERMINATED** - finished execution

### Example transitions
- `new Thread(...)` -> `NEW`
- `start()` -> `RUNNABLE`
- waiting to enter `synchronized` block -> `BLOCKED`
- `wait()` / `join()` without timeout -> `WAITING`
- `sleep(1000)` / `join(1000)` -> `TIMED_WAITING`
- `run()` completes -> `TERMINATED`

---

## 8. Demonstrate deadlock and how to resolve it in Java code

## Deadlock example
```java
public class DeadlockDemo {
    private static final Object LOCK1 = new Object();
    private static final Object LOCK2 = new Object();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized (LOCK1) {
                System.out.println("T1 acquired LOCK1");
                sleep(100);
                synchronized (LOCK2) {
                    System.out.println("T1 acquired LOCK2");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (LOCK2) {
                System.out.println("T2 acquired LOCK2");
                sleep(100);
                synchronized (LOCK1) {
                    System.out.println("T2 acquired LOCK1");
                }
            }
        });

        t1.start();
        t2.start();
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
```

### Why deadlock happens
- `t1` holds `LOCK1` and waits for `LOCK2`
- `t2` holds `LOCK2` and waits for `LOCK1`
- Neither can terminate and release lock to continue

## Resolve deadlock - solution 1: always lock in the same order
```java
public class DeadlockResolvedOrdered {
    private static final Object LOCK1 = new Object();
    private static final Object LOCK2 = new Object();

    public static void main(String[] args) {
        Runnable task = () -> {
            synchronized (LOCK1) {
                System.out.println(Thread.currentThread().getName() + " acquired LOCK1");
                synchronized (LOCK2) {
                    System.out.println(Thread.currentThread().getName() + " acquired LOCK2");
                }
            }
        };

        new Thread(task, "T1").start();
        new Thread(task, "T2").start();
    }
}
```

## Resolve deadlock - solution 2: use `ReentrantLock.tryLock()`
```java
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class DeadlockResolvedTryLock {
    private static final ReentrantLock LOCK1 = new ReentrantLock();
    private static final ReentrantLock LOCK2 = new ReentrantLock();

    public static void main(String[] args) {
        Runnable task = () -> {
            while (true) {
                try {
                    if (LOCK1.tryLock(100, TimeUnit.MILLISECONDS)) {
                        try {
                            if (LOCK2.tryLock(100, TimeUnit.MILLISECONDS)) {
                                try {
                                    System.out.println(Thread.currentThread().getName() + " acquired both locks");
                                    break;
                                } finally {
                                    LOCK2.unlock();
                                }
                            }
                        } finally {
                            LOCK1.unlock();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        };

        new Thread(task, "T1").start();
        new Thread(task, "T2").start();
    }
}
```

---

## 9. How do threads communicate with each other?

### 1. Shared memory
- Threads read and write shared variables
- Must use synchronization / volatile / atomic classes when needed

### 2. `wait()`, `notify()`, `notifyAll()`
- Used with an object's monitor lock
- One thread waits, another thread notifies

### 3. `join()`
- One thread jumps in, and the current thread waits for it to finish

### 4. `Condition` (`await()` / `signal()`)
- Used with `ReentrantLock`
- Similar to `wait/notify`, but more flexible

### 5. Blocking queues
- Such as `BlockingQueue`
- Producer-consumer communication is easy and thread-safe

### Example using `wait/notify`
```java
class Shared {
    private boolean ready = false;

    public synchronized void produce() {
        ready = true;
        notifyAll();
    }

    public synchronized void consume() throws InterruptedException {
        while (!ready) {
            wait();
        }
        System.out.println("Consumed after notification");
    }
}
```

---

## 10. Difference between class lock and object lock

**Object lock** locks the current object instance: `this` and controls access **per object**.
```java
public synchronized void instanceMethod() {}
```
**Class lock** locks the `Class` object: `MyClass.class` and controls access **for the whole class**.
```java
public static synchronized void staticMethod() {}
```

---

## 11. What is `join()` method?

`join()` makes the current thread wait until another thread finishes.

### Example
```java
public class JoinDemo {
    public static void main(String[] args) throws InterruptedException {
        Thread t = new Thread(() -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println("Child: " + i);
            }
        });

        t.start();
        t.join();

        System.out.println("Main continues after child finishes");
    }
}
```

---

## 12. What is `yield()` method?

`Thread.yield()` is a hint to the scheduler that the current thread is willing to pause and let other runnable threads execute. It is only a **hint**, not a guarantee. The same thread may still continue running. It is rarely used in modern production code.

### Example
```java
public class YieldDemo {
    public static void main(String[] args) {
        Runnable task = () -> {
            for (int i = 1; i <= 5; i++) {
                System.out.println(Thread.currentThread().getName() + ": " + i);
                Thread.yield();
            }
        };

        new Thread(task, "T1").start();
        new Thread(task, "T2").start();
    }
}
```

---

## 13. What is ThreadPool? How many types of ThreadPool? What is the TaskQueue in ThreadPool?

## What is a ThreadPool?
A **ThreadPool** is a group of reusable worker threads used to execute tasks.

Instead of creating a new thread for every task, tasks are submitted to the pool and executed by available worker threads.

## Common ThreadPool types in Java
Using `Executors`:
1. `newFixedThreadPool(n)`
2. `newCachedThreadPool()`
3. `newSingleThreadExecutor()`
4. `newScheduledThreadPool(n)`
5. `newWorkStealingPool()`

## What is the TaskQueue?
The **TaskQueue** stores submitted tasks that are waiting for execution.

In `ThreadPoolExecutor`, the queue is usually a `BlockingQueue<Runnable>`.

Common queue types:
- `LinkedBlockingQueue`
- `ArrayBlockingQueue`
- `SynchronousQueue`
- `PriorityBlockingQueue`

### How it works
- If a worker thread is free, it takes a task from the queue
- If all worker threads are busy, incoming tasks wait in the queue
- Depending on pool configuration, more threads may be created or tasks may be rejected

---

## 14. Which library is used to create ThreadPool? Which interface provides main functions of thread-pool?

### Library
`java.util.concurrent`

### Main interfaces
- `Executor`
- `ExecutorService`
- `ScheduledExecutorService`

### Main implementation classes
- `ThreadPoolExecutor`
- `ScheduledThreadPoolExecutor`
- `ForkJoinPool`

### Example
```java
import java.util.concurrent.*;

ExecutorService pool = Executors.newFixedThreadPool(4);
```

---

## 15. How to submit a task to ThreadPool?

### Use `execute()`, returns nothing
```java
ExecutorService pool = Executors.newFixedThreadPool(2);
pool.execute(() -> System.out.println("Runnable task"));
pool.shutdown();
```

### Use `submit()`, returns a `Future` for getting the result
```java
import java.util.concurrent.*;

public class SubmitDemo {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        Future<Integer> future = pool.submit(() -> 123);
        System.out.println(future.get());

        pool.shutdown();
    }
}
```

---

## 16. What is the advantage of ThreadPool?

1. **Reuses threads** instead of creating/destroying many threads
2. **Better performance**
3. **Controls concurrency level**
4. **Improves resource management**
5. **Supports task queueing**
6. **Supports `Future` / async result handling**
7. **Easier shutdown and lifecycle management**

---

## 17. Difference between `shutdown()` and `shutdownNow()` methods of executor

## `shutdown()`
- Stops accepting new tasks
- Already submitted tasks continue running
- Graceful shutdown

## `shutdownNow()`
- Tries to stop currently executing tasks by interrupting worker threads
- Not guaranteed to stop a running task immediately
- Stops waiting tasks and returns a list of tasks that never started

---

## 18. What is Atomic classes? How many types of Atomic classes? Give code examples and main methods. When to use it?

## What are Atomic classes?
Atomic classes provide **lock-free, thread-safe operations** on single variables using low-level CPU atomic instructions such as Compare-And-Set (CAS).

They are in:
```java
java.util.concurrent.atomic
```

## Main categories of Atomic classes
1. **Primitive atomics**
   - `AtomicInteger`
   - `AtomicLong`
   - `AtomicBoolean`

2. **Reference atomics**
   - `AtomicReference<T>`
   - `AtomicStampedReference<T>`
   - `AtomicMarkableReference<T>`

3. **Array atomics**
   - `AtomicIntegerArray`
   - `AtomicLongArray`
   - `AtomicReferenceArray<T>`

4. **Field updaters**
   - `AtomicIntegerFieldUpdater`
   - `AtomicLongFieldUpdater`
   - `AtomicReferenceFieldUpdater`

## Common main methods
- `get()`
- `set(newValue)`
- `compareAndSet(expected, update)`
- `incrementAndGet()`
- `getAndIncrement()`
- `decrementAndGet()`
- `addAndGet(x)`
- `getAndSet(x)`
- `updateAndGet(fn)`
- `accumulateAndGet(x, fn)`

## Example 1: `AtomicInteger`
```java
import java.util.concurrent.atomic.AtomicInteger;

public class AtomicIntegerDemo {
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger counter = new AtomicInteger(0);

        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                counter.incrementAndGet();
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Counter = " + counter.get());
    }
}
```

## Example 2: `compareAndSet`
```java
import java.util.concurrent.atomic.AtomicInteger;

public class CASDemo {
    public static void main(String[] args) {
        AtomicInteger ai = new AtomicInteger(10);

        boolean updated = ai.compareAndSet(10, 20);
        System.out.println(updated); // true
        System.out.println(ai.get()); // 20
    }
}
```

## Example 3: `AtomicReference`
```java
import java.util.concurrent.atomic.AtomicReference;

public class AtomicReferenceDemo {
    public static void main(String[] args) {
        AtomicReference<String> ref = new AtomicReference<>("A");
        ref.compareAndSet("A", "B");
        System.out.println(ref.get());
    }
}
```

## When to use Atomic classes
Use them when:
- you need thread-safe updates on **one variable**
- operations are simple, like increment, swap, compare-and-set
- you want less overhead than `synchronized`

Do **not** use them when:
- you need to protect **multiple variables together** as one critical section
- operations involve complex invariants

In those cases, use locks or synchronized blocks.

---

## 19. What is concurrent collections? Can you list some concurrent data structures (thread-safe)?

Concurrent collections are thread-safe collection classes designed for concurrent access by multiple threads.

They are usually better than wrapping regular collections with `Collections.synchronizedXxx(...)` because they are more scalable.

## Examples
- `ConcurrentHashMap`
- `CopyOnWriteArrayList`
- `CopyOnWriteArraySet`
- `ConcurrentLinkedQueue`
- `ConcurrentLinkedDeque`
- `BlockingQueue` implementations:
  - `ArrayBlockingQueue`
  - `LinkedBlockingQueue`
  - `PriorityBlockingQueue`
  - `DelayQueue`
  - `SynchronousQueue`
- `ConcurrentSkipListMap`
- `ConcurrentSkipListSet`

### Example
```java
import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentMapDemo {
    public static void main(String[] args) {
        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();
        map.put("A", 1);
        map.putIfAbsent("B", 2);
        map.compute("A", (k, v) -> v + 1);
        System.out.println(map);
    }
}
```

---

## 20. What kind of locks do you know? What is the advantage of each lock?

## 1. Intrinsic lock / monitor lock (`synchronized`)
### Advantage
- Simple and built into Java
- Automatically released when leaving the synchronized block/method
- Good for many common cases

## 2. `ReentrantLock`
### Advantage
- More flexible than `synchronized`
- Can use `tryLock()`
- Can use interruptible lock acquisition
- Can create fair lock
- Works with multiple `Condition` objects

## 3. `ReadWriteLock` / `ReentrantReadWriteLock`
### Advantage
- Multiple readers can read concurrently
- Only writers need exclusive access
- Good when reads are much more frequent than writes

## 4. `StampedLock`
### Advantage
- Supports read lock, write lock, and optimistic read
- Often performs well in read-heavy scenarios

## 5. Class lock
### Advantage
- Protects static/shared class-level resources

## 6. Object lock
### Advantage
- Protects data per instance

---

## 21. What is `Future` and `CompletableFuture`? List some main methods of `CompletableFuture`.

## `Future`
`Future<T>` represents the result of an asynchronous computation.

### Main methods
- `get()`
- `get(timeout, unit)`
- `isDone()`
- `isCancelled()`
- `cancel(boolean)`

### Limitation of `Future`
- Hard to chain tasks
- Hard to combine multiple async tasks
- No elegant callback-style composition

## `CompletableFuture`
`CompletableFuture<T>` is a more powerful async programming API that supports chaining, combining, callbacks, and exception handling.

### Common static methods
- `supplyAsync(...)`
- `runAsync(...)`
- `completedFuture(...)`
- `allOf(...)`
- `anyOf(...)`

### Common instance methods
- `thenApply(...)`
- `thenAccept(...)`
- `thenRun(...)`
- `thenCompose(...)`
- `thenCombine(...)`
- `thenAcceptBoth(...)`
- `handle(...)`
- `exceptionally(...)`
- `whenComplete(...)`
- `join()`

### Example
```java
import java.util.concurrent.CompletableFuture;

public class CompletableFutureDemo {
    public static void main(String[] args) {
        CompletableFuture<Integer> future = CompletableFuture
                .supplyAsync(() -> 10)
                .thenApply(x -> x * 2);

        System.out.println(future.join()); // 20
    }
}
```

---

## 22. Code from `t08_multithreading`

Source: `Chuwa-Labs/chuwa-eij-tutorial`, `02-java-core/src/main/java/com/chuwa/tutorial/t08_multithreading`

## CountdownLatch/CountdownLatchLearn.java

```java
package com.chuwa.tutorial.t08_multithreading.CountdownLatch;

import java.util.concurrent.CountDownLatch;

class Worker extends Thread
{
    private final int delay;
    private final CountDownLatch latch;

    public Worker(int delay, CountDownLatch latch, String name)
    {
        super(name);
        this.delay = delay;
        this.latch = latch;
    }

    @Override
    public void run()
    {
        try
        {
            Thread.sleep(delay);
            latch.countDown();
            System.out.println(Thread.currentThread().getName()
                    + " finished");
            System.out.println();
        }
        catch (InterruptedException e)
        {
            e.printStackTrace();
        }
    }
}

public class CountdownLatchLearn {
    public static CountDownLatch latch = new CountDownLatch(4);

    public static void main(String[] args) throws InterruptedException {

        Worker first = new Worker(5,latch,
                "WORKER-1");
        Worker second = new Worker(5,latch,
                "WORKER-2");
        Worker third = new Worker(5,latch,
                "WORKER-3");
        Worker fourth = new Worker(5,latch,
                "WORKER-4");
//        first.start();
//        second.start();
//        third.start();
//        fourth.start();
        first.join();

        // The main task waits for four threads
        latch.await();
        System.out.println("finally countdown = " + latch.getCount());
        System.out.println(Thread.currentThread().getName() + " has finished");
    }
}
```

## c01_creat/CallableTest.java

```java
package com.chuwa.tutorial.t08_multithreading.c01_creat;

import java.util.concurrent.Callable;

public class CallableTest {

    public static void main(String[] args) {
        final int n = 10;
        // anonymous class
        Callable<Integer> sumTask = new Callable<Integer>() {
            @Override
            public Integer call() {
                int sum = 0;
                for (int i = 1; i <= n; i++) {
                    sum += i;
                }
                return sum;
            }
        };

        try {
            // have return value
            Integer call = sumTask.call();
            System.out.println(call);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("done");
    }
}
```

## c01_creat/Main.java

```java
package com.chuwa.tutorial.t08_multithreading.c01_creat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // use extends thread
        Thread t = new MyThread();
        t.start(); // -> create a new thread then run the task in the new thread.
//         t.run(); // -> run task in current process/thread
        System.out.println("***********");

//        // use implements Runnable
//        Thread t2 = new Thread(new MyRunnable());
//        t2.start();
//
//        // use lambda
//        Thread t3 = new Thread(() -> System.out.println("Start new thread by implementing Runnable with lambda"));
//        t3.start();

//        // user implements Callable
//        // 1. new our callable implementation class
//        Callable<String> callable = new MyCallable();
//        //Get ExecutorService from Executors utility class, thread pool size is 10
//        ExecutorService executor = Executors.newFixedThreadPool(10);
//        //create a list to hold the Future object associated with Callable
//        List<Future<String>> list = new ArrayList<Future<String>>();
//        Future<String> future = executor.submit(callable);
//        list.add(future);
//        Future<String> stringFuture = list.get(0);
//
//
//        for (int i = 0; i < 5; i++) {
//            Thread.sleep(1000);
//            String s = future.get();
//            System.out.println(s);
//        }

//        executor.shutdown();
    }
}
```

## c01_creat/MyCallable.java

```java
package com.chuwa.tutorial.t08_multithreading.c01_creat;

import java.util.Random;
import java.util.concurrent.Callable;

public class MyCallable implements Callable<String> {
    @Override
    public String call() throws Exception {
        Thread.sleep(5000);
        return "Start new thread using Callable";
    }
}
```

## c01_creat/MyRunnable.java

```java
package com.chuwa.tutorial.t08_multithreading.c01_creat;

public class MyRunnable implements Runnable{
    @Override
    public void run() {
        System.out.println("Start new thread using Runnable");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
```

## c01_creat/MyThread.java

```java
package com.chuwa.tutorial.t08_multithreading.c01_creat;

public class MyThread extends Thread {
    @Override
    public void run() {
        try {
            Thread.sleep(5000);
            System.out.println("start new thread using extends thread");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
```

## c02_basic_thread_handling/Daemon.java

```java
package com.chuwa.tutorial.t08_multithreading.c02_basic_thread_handling;

public class Daemon {
    public static void main(String[] args) {

        Thread tPpl = new Thread(new People());
        Thread tGod = new Thread(new God());
        Thread tGod2 = new Thread(new God());

        tGod.setDaemon(true);
        tGod.start();
        tPpl.start();
        tGod2.setDaemon(true);
        tGod2.start(); 
        System.out.println("Main end");
    }
}

class People implements Runnable {
    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println("ppl live");
        }

        System.out.println("People thread end");
    }
}

class God implements Runnable {
    @Override
    public void run() {
        while(true) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println("上帝守护你");
        }
    }
}
```

## c02_basic_thread_handling/InterruptTest.java

```java
package com.chuwa.tutorial.t08_multithreading.c02_basic_thread_handling;

import com.chuwa.tutorial.t08_multithreading.c01_creat.MyThread;
import org.junit.Test;

public class InterruptTest {


    @Test
    public void testIsInterrupted() throws InterruptedException {
        Thread t = new MyThreadWithIsInterrupted();
        execute(t);
    }

    @Test
    public void testInterruptWhileTrue() throws InterruptedException {
        Thread t = new WhileTrue();
        execute(t);
    }

    @Test
    public void testInterruptSleep() throws InterruptedException {
        Thread t = new SleepForever();
        execute(t);
    }

    @Test
    public void demoJoin() throws InterruptedException {
        Thread t  = new MyThread();
        demoJoin(t);
    }

    private void execute(Thread t) throws InterruptedException {
        t.start();
        Thread.sleep(2000); 
//        t.interrupt(); 
        t.join(); 
        System.out.println("end");
    }

    private void demoJoin(Thread t) throws InterruptedException {
        t.start();
        Thread.sleep(2000);
        t.join();
        System.out.println("end");
    }
}


class MyThreadWithIsInterrupted extends Thread {
    @Override
    public void run() {
        int n = 0;
        while (!isInterrupted()) {
            n++;
            System.out.println(n + " hello!");
        }
    }
}

class WhileTrue extends Thread {
    @Override
    public void run() {
        int n = 0;
        while (true) {
            n++;
            System.out.println(n + " hello!");
        }
    }
}


class SleepForever extends Thread {
    @Override
    public void run() {
        int n = 0;
        try {
            Thread.sleep(5000 * 1000);
        } catch (InterruptedException e) {
            System.out.println("t thread is interrupted");
            e.printStackTrace();
        }
    }
}
```

## c02_basic_thread_handling/JoinTest.java

```java
package com.chuwa.tutorial.t08_multithreading.c02_basic_thread_handling;

public class JoinTest {
    public static void main(String[] args) {
        Thread t = new Thread(() -> {
            System.out.println("Thread start");
            try {
                Thread.sleep(2000); // question, who sleep?
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println("Thread end");
        });

        System.out.println("Main start");
        t.start();
        try {
            System.out.println("Main thread is stopped and waiting for t thread end");
            t.join(); 
            System.out.println("Main thread continues...");
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Main stop");
    }
}
```

## c02_basic_thread_handling/SleepTest.java

```java
package com.chuwa.tutorial.t08_multithreading.c02_basic_thread_handling;

public class SleepTest {

    public static void main(String[] args) throws InterruptedException {
        Thread t = new Thread(() -> {
            System.out.println("t thread starts...");
            try {
                System.out.println("t thread starts to sleep 5 second");
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println("t thread done");
        });

        System.out.println("Main thread starts...");
        t.start();
        Thread.sleep(3000);
        System.out.println("Main thread starts to sleep 3 seconds");
        System.out.println("Main thread done");
    }
}
```

## c03_syncronized/SynchronizedThreads.java

```java
package com.chuwa.tutorial.t08_multithreading.c03_syncronized;

public class SynchronizedThreads {
    public static void main(String[] args) throws InterruptedException {
        Thread[] ts = new Thread[]{
                new AddStudentThread(),
                new DecStudentThread(),
                new AddTeacherThread(),
                new DecTeacherThread()
        };
        for (Thread t : ts) {
            t.start();
        }

        for (Thread t : ts) {
            t.join();
        }

        System.out.println(Counter.studentCount);
        System.out.println(Counter.teacherCount);
    }
}

class Counter {
    public static final Object LOCK_STUDENT = new Object();
    public static final Object LOCK_TEACHER = new Object();
    public static int studentCount = 0;
    public static int teacherCount = 0;
}

class AddStudentThread extends Thread {
    @Override
    public void run() {
        for (int i = 0; i < 10000; i++) {
            synchronized (Counter.LOCK_STUDENT) {
                Counter.studentCount += 1;
            }
//            Counter.studentCount += 1;
        }
    }
}

class DecStudentThread extends Thread {
    @Override
    public void run() {
        for (int i = 0; i < 10000; i++) {
            synchronized (Counter.LOCK_STUDENT) {
                Counter.studentCount -= 1;
            }
//            Counter.studentCount -= 1;
        }
    }
}

class AddTeacherThread extends Thread {
    @Override
    public void run() {
        for (int i = 0; i < 10000; i++) {
            synchronized (Counter.LOCK_TEACHER) {
                Counter.teacherCount += 1;
            }
//            Counter.teacherCount += 1;
        }
    }
}

class DecTeacherThread extends Thread {
    @Override
    public void run() {
        for (int i = 0; i < 10000; i++) {
            synchronized (Counter.LOCK_TEACHER) {
                Counter.teacherCount -= 1;
            }
//            Counter.teacherCount -= 1;
        }
    }
}
```

## c03_syncronized/SynchronizedThreadsFailed.java

```java
package com.chuwa.tutorial.t08_multithreading.c03_syncronized;


public class SynchronizedThreadsFailed {
    public static void main(String[] args) throws InterruptedException {
        Thread[] ts = new Thread[]{
                new AddThread(),
                new DecThread(),
                new AddThread2(),
                new DecThread2()
        };
        for (Thread t : ts) {
            t.start();
        }

        for (Thread t : ts) {
            t.join();
        }


        System.out.println("永远在变， 因为用的不同的锁。       => " + Counter1.studentCount);

        System.out.println("永远为0，因为用的同一把锁。         => " + Counter1.teacherCount);
    }
}

class Counter1 {
    public static final Object LOCK_STUDENT = new Object();
    public static final Object LOCK_TEACHER = new Object();
    public static final Object LOCK_COMMON = new Object();
    public static int studentCount = 0;
    public static int teacherCount = 0;
}

class AddThread extends Thread {
    @Override
    public void run() {
        for (int i = 0; i < 10000; i++) {
            synchronized (Counter1.LOCK_STUDENT) {
                Counter1.studentCount += 1;
            }
        }
    }
}

class DecThread extends Thread {
    @Override
    public void run() {
        for (int i = 0; i < 10000; i++) {
            synchronized (Counter1.LOCK_TEACHER) {
                Counter1.studentCount -= 1;
            }
        }
    }
}

class AddThread2 extends Thread {
    @Override
    public void run() {
        for (int i = 0; i < 10000; i++) {
            synchronized (Counter1.LOCK_COMMON) {
                Counter1.teacherCount += 1;
            }
        }
    }
}

class DecThread2 extends Thread {
    @Override
    public void run() {
        for (int i = 0; i < 10000; i++) {
            synchronized (Counter1.LOCK_COMMON) {
                Counter1.teacherCount -= 1;
            }
        }
    }
}
```

## c04_deadlock/DeadLock.java

```java
package com.chuwa.tutorial.t08_multithreading.c04_deadlock;


public class DeadLock {
    //Demo deadlock scenario
    public static void main(String[] args) throws InterruptedException {
        Thread[] ts = new Thread[] {
                new Thread(() -> {
                    while(true) {
                        Counter.add(2);
                    }
                }),
                new Thread(() -> {
                    while(true) {
                        Counter.dec(2);
                    }
                }),
        };
        for (Thread t : ts) {
            t.start();
        }

        for (Thread t : ts) {
            t.join();
        }

        System.out.println("main end");
    }
}


class Counter {
    public static final Object LOCK_A = new Object();
    public static final Object LOCK_B = new Object();
    private static int value = 0;
    private static int another = 0;

    public static void add (int m) {
        synchronized (LOCK_A) {
            value += m; // A
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            synchronized (LOCK_B) {
                another += m;
            }
        }

        System.out.println("value is: " + value + ", another is: " + another);
    }

    public static void dec(int m) {
        synchronized (LOCK_B) {
            another -= m; //B
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            synchronized (LOCK_A) {
                value -= m;
            }
        }

        System.out.println("value is: " + value + ", another is: " + another);
    }
}
```

## c05_waitNotify/OddEventPrinter.java

```java
package com.chuwa.tutorial.t08_multithreading.c05_waitNotify;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class OddEventPrinter {
    private static final Object monitor = new Object();
    private static int value = 1;

    public static void main(String[] args) {
        PrintRunnable runnable = new PrintRunnable();
        new Thread(runnable).start();//t0
        new Thread(runnable).start();//t1
        new Thread(runnable).start();//t2
    }

    static class PrintRunnable implements Runnable {
        private final Lock lock = new ReentrantLock();
        private final Condition condition = lock.newCondition();
        @Override
        public void run() {
            lock.lock();
            try   {
                while (value <= 10) {
                    System.out.println(Thread.currentThread().getName() + ": " + value++);
                    condition.signalAll();
                    try {
                        condition.await(); // 解锁
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            } finally {
                lock.unlock();
            }
        }
    }
}
```

## c05_waitNotify/WaitNotify.java

```java
package com.chuwa.tutorial.t08_multithreading.c05_waitNotify;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class WaitNotify {
    public static void main(String[] args) throws InterruptedException {
        TaskQueue q = new TaskQueue();
        ArrayList<Thread> ts = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Thread t = new Thread() {
                @Override
                public void run() {
                    // 执行task
                    while (true) {
                        try {
                            String s = q.getTask();
                            System.out.println("execute task: " + s);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                            return;
                        }
                    }
                }
            };
            t.start();
            ts.add(t);
        }

        Thread add = new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                // 放入task
                String s = "t-" + Math.random();
                System.out.println("add task: " + s);
                q.addTask(s);
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        add.start();
        add.join();
        Thread.sleep(100);
        for (Thread t : ts) {
            t.interrupt();
        }
    }
}

class TaskQueue {
    private final Lock lock = new ReentrantLock();
    private final Condition condition = lock.newCondition();

    Queue<String> queue = new LinkedList<>();

    public void addTask(String s) {
        lock.lock();
        try {
            queue.add(s);
            condition.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public String getTask() throws InterruptedException {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                condition.await();
            }
            return queue.remove();
        } finally {
            lock.unlock();
        }
    }
}
```

## c06_util_concurrent_locks/AtomicLearn.java

```java
package com.chuwa.tutorial.t08_multithreading.c06_util_concurrent_locks;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class AtomicLearn {
    public static int incrementAndGet(AtomicInteger var) {
        int prev, next;
        do {
            prev = var.get();
            next = prev + 1;
            //Keep looping until actual value equals to expected value.
            //which means latest var.get() == current var.get()
            //return false if actual value is NOT equal to expected value
        } while ( ! var.compareAndSet(prev, next));
        return next;
    }
}


class IdGenerator {
    AtomicLong var = new AtomicLong(0);

    public long getNextId() {
        return var.incrementAndGet();
    }
}
```

## c06_util_concurrent_locks/ConcurrentCollection.java

```java
package com.chuwa.tutorial.t08_multithreading.c06_util_concurrent_locks;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;


public class ConcurrentCollection {
private static final int THREAD_COUNT = 10;
    private static final int OPERATIONS_PER_THREAD = 1000;

    public static void main(String[] args) throws InterruptedException {
//        ConcurrentHashMap<Integer, Integer> map = new ConcurrentHashMap<>();
        HashMap<Integer, Integer> map = new HashMap<>();
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_COUNT);

        for(int i=0; i<5; i++) {
            executorService.submit(() -> {
                for (int j = 0; j < OPERATIONS_PER_THREAD; j++) {
                    map.put(j, j);
                }});
            executorService.submit(() -> {
                for (int j = 0; j < OPERATIONS_PER_THREAD; j++) {
                    map.putIfAbsent(j, j);
                }
            });
        }

        executorService.awaitTermination(3, TimeUnit.SECONDS);

        System.out.println("Final map size: " + map.size());
        map.forEach((k,v)->{
            System.out.println(k + ": "+ v);
        });
        System.out.println("Expected map size: " + 1000);
    }
}
```

## c06_util_concurrent_locks/ConditionLearn.java

```java
package com.chuwa.tutorial.t08_multithreading.c06_util_concurrent_locks;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;


public class ConditionLearn {
    public static void main(String[] args) throws InterruptedException {
        TaskQueue q = new TaskQueue();
        List<Thread> ts = new ArrayList<>();

        // create 5 threads
        for (int i = 0; i < 5; i++) {
            // execute task
            Thread consumer = new Thread(() -> {
                while (true) {
                    try {
                        String task = q.getTask();
                        System.out.println(task + " is executed");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            System.out.println("Consumer Thread " + i + " start...");
            consumer.start();
            ts.add(consumer);
        }

        Thread producer = new Thread() {
            @Override
            public void run() {
                System.out.println("Producer Thread Run...");
                // create task
                for (int i = 0; i < 15; i++) {
                    String s = "t-" + (int) (Math.random() * 1000);
                    System.out.println("add task: " + s);
                    q.addTask(s);
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        };

        producer.start();
        producer.join();
        Thread.sleep(1000);
        for (Thread t : ts) {
            t.interrupt();
        }
    }
}

class TaskQueue extends Thread {
    private final Lock lock = new ReentrantLock();
    private final Condition condition = lock.newCondition();
    private final Queue<String> queue = new LinkedList<>();

    public void addTask(String s) {
        lock.lock();
        try {
            queue.add(s);
            condition.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public String getTask() throws InterruptedException {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                condition.await();
            }

            return queue.remove();
        } finally {
            lock.unlock();
        }
    }
}
```

## c06_util_concurrent_locks/ReadWriteLockLearn.java

```java
package com.chuwa.tutorial.t08_multithreading.c06_util_concurrent_locks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;


public class ReadWriteLockLearn {
    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();
        List<Thread> threads = new ArrayList<>();
        List<Thread> tWrites = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Thread tRead = new Thread(() -> {
                int[] nums = counter.get();
                for (int num : nums) {
                    System.out.print(num + " ");
                }
                System.out.println();
            });
            tRead.start();
            threads.add(tRead);
        }

        for (int j = 0; j < 2; j++) {
            Thread tWrite = new Thread(() -> {
                for (int i = 0; i < 5; i++) {
                    counter.inc(i);
                }
            });
            tWrite.start();
            tWrites.add(tWrite);
        }



        Thread.sleep(15000);
        for (Thread thread : threads) {
            thread.interrupt();
        }
    }
}

class Counter {
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Lock rLock = rwLock.readLock();
    private final Lock wLock = rwLock.writeLock();
    private final int[] counts = new int[10];

    public void inc(int index) {
        wLock.lock();
        try {
            System.out.println("Get from counts");
            counts[index] += 1;
        } finally {
            wLock.unlock();
        }
    }

    public int[] get() {
        rLock.lock();
        try {
            System.out.println("Get from counts");
            return Arrays.copyOf(counts, counts.length);
        } finally {
            rLock.unlock();
        }
    }
}
```

## c06_util_concurrent_locks/ReentrantLockLearn.java

```java
package com.chuwa.tutorial.t08_multithreading.c06_util_concurrent_locks;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;


public class ReentrantLockLearn {
    public static void main(String[] args) {
        CounterReentrant counterReentrant = new CounterReentrant();

        Thread t1 = new Thread(() -> {
            int n = 20;
            while (n-- > 0) {
                counterReentrant.add(2);
                System.out.println("t1 add 2: " + counterReentrant.getCount());
            }
        });

        Thread t2 = new Thread() {
            @Override
            public void run() {
                int n = 20;
                while (n-- > 0) {
                    counterReentrant.add(100);
                    System.out.println("t2 add 100: " + counterReentrant.getCount());
                }
            }
        };

        t1.start();
        t2.start();
        System.out.println("Main end");
    }
}

class CounterSynchronized {
    private int count;

    public void add(int n) {
        synchronized (this) {
            count += n;
        }
    }

    public int getCount() {
        return count;
    }
}

class CounterReentrant {
    private final Lock lock = new ReentrantLock();
    private int count;

    public void add(int n) {
        lock.lock();
        try {
            count += n;
        } finally {
            lock.unlock();
        }
    }

    public int getCount() {
        return count;
    }
}
```

## c06_util_concurrent_locks/ReentrantLockReentryBySameThread.java

```java
package com.chuwa.tutorial.t08_multithreading.c06_util_concurrent_locks;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.locks.ReentrantLock;

class MyReentrantLock {
    public static final ReentrantLock lock = new ReentrantLock();
}

public class ReentrantLockReentryBySameThread extends Thread {

    public void run() {
        MyReentrantLock.lock.lock();//Acquire lock
        try {
            System.out.println("Entered entry area, acquired lock...");
            System.out.println("Current Thread ID:" + Thread.currentThread().getId());
            reentry();
        } finally {
            MyReentrantLock.lock.unlock();
            System.out.println("Exited entry area, released lock...");
        }
    }

    public void reentry() {
        MyReentrantLock.lock.lock();//Acquire lock again
        try{
            System.out.println("Entered reentry area, acquired lock AGAIN...");
            rereentry();
        } finally {
            MyReentrantLock.lock.unlock();
            System.out.println("Exited reentry area, released lock...");
        }
    }

    public void rereentry() {
        MyReentrantLock.lock.lock();//Acquire lock again again
        try{
            System.out.println("Entered rereentry area, acquired lock AGAIN...");
        } finally {
            MyReentrantLock.lock.unlock();
            System.out.println("Exited rereentry area, released lock...");
        }
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ReentrantLockReentryBySameThread reentry = new ReentrantLockReentryBySameThread();
        Thread[] ts = new Thread[]{new ReentrantLockReentryBySameThread(), new ReentrantLockReentryBySameThread()};
        for(Thread t: ts)
            t.start();
        for(Thread t: ts)
            t.join();
    }
}
```

## c06_util_concurrent_locks/StampedLockLearn.java

```java
package com.chuwa.tutorial.t08_multithreading.c06_util_concurrent_locks;

import java.util.concurrent.locks.StampedLock;


public class StampedLockLearn {
    public static void main(String[] args) {
        Point point = new Point();
        Thread tWrite = new Thread(() -> {
            for (int i = 0; i < 3; i++) {
                point.move(100, 200);
            }
            System.out.println("Write Done");
        });

        Thread tRead = new Thread(() -> System.out.println(point.distanceFromOrigin()));

        tWrite.start();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        tRead.start();
    }
}

class Point {
    private final StampedLock stampedLock = new StampedLock();
    private double x;
    private double y;

    public void move(double deltaX, double deltaY) {
        long stamp = stampedLock.writeLock();
        try {
            x += deltaX;
            y += deltaY;
        } finally {
            stampedLock.unlockWrite(stamp);
        }
    }

    public double distanceFromOrigin() {
        long stamp = stampedLock.tryOptimisticRead();
        double currentX = x;

        double currentY = y;
        if (!stampedLock.validate(stamp)) {

            stamp = stampedLock.readLock();
            try {
                currentX = x;
                currentY = y;
            } finally {

                stampedLock.unlockRead(stamp);
            }
        }

        return Math.sqrt(currentX * currentX + currentY * currentY);
    }
}
```

## c07_executor_framework/ThreadPoolExample.java

```java
package com.chuwa.tutorial.t08_multithreading.c07_executor_framework;

import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

public class ThreadPoolExample {

    @Test
    public void fixedThreadPool() {
        ExecutorService executorService = Executors.newFixedThreadPool(5);

        for (int i = 0; i < 10; i++) {
            int taskId = i + 1;
            executorService.submit(() ->
                    System.out.println("Task " + taskId + " is running on thread " + Thread.currentThread().getName()));
        }

        executorService.shutdown();
    }

    @Test
    public void cachedThreadPoolExample() {
        ExecutorService executorService = Executors.newCachedThreadPool();

        for (int i = 0; i < 10; i++) {
            int taskId = i + 1;
            executorService.submit(() ->
                    System.out.println("Task " + taskId + " is running on thread " + Thread.currentThread().getName()));
        }

        executorService.shutdown();
    }

    @Test
    public void singleThreadExecutorExample() {
        ExecutorService executorService = Executors.newSingleThreadExecutor();

        for (int i = 0; i < 10; i++) {
            int taskId = i + 1;
            executorService.submit(() ->
                    System.out.println("Task " + taskId + " is running on thread " + Thread.currentThread().getName()));
        }

        executorService.shutdown();
    }

    @Test
    public void scheduledThreadPoolExample() {
        ScheduledExecutorService executorService = Executors.newScheduledThreadPool(5);

        executorService.scheduleAtFixedRate(() ->
                System.out.println("Task is running on thread " +
                        Thread.currentThread().getName()), 0, 2, TimeUnit.SECONDS);
    }

    @Test
    public void customThreadPoolExample() {
        int corePoolSize = 5;
        int maximumPoolSize = 10;
        long keepAliveTime = 0L;
        TimeUnit timeUnit = TimeUnit.MILLISECONDS;
        int queueCapacity = 100;

        ThreadPoolExecutor executorService = new ThreadPoolExecutor(
                corePoolSize,
                maximumPoolSize,
                keepAliveTime,
                timeUnit,
                new ArrayBlockingQueue<>(queueCapacity)
        );

        for (int i = 0; i < 100; i++) {
            int taskId = i + 1;
            executorService.submit(() ->
                    System.out.println("Task " + taskId + " is running on thread " + Thread.currentThread().getName()));
            //return htmlToJson;
        }

        executorService.shutdown();
    }

}
```

## c08_future/ApiIntegration.java

```java
package com.chuwa.tutorial.t08_multithreading.c08_future;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;


public class ApiIntegration {
    private static final HttpClient httpClient = HttpClient.newHttpClient();

    public static CompletableFuture<String> getProductInformation() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.bestbuy.com/v1/products?format=json&apiKey=YOUR_API_KEY"))
                .build();
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body);
    }

    public static CompletableFuture<String> getReviews() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.yelp.com/v3/businesses/{business_id}/reviews"))
                .header("Authorization", "Bearer YOUR_API_KEY")
                .build();
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body);
    }

    public static CompletableFuture<String> getInventory() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://world.openfoodfacts.org/api/v0/product/{barcode}.json"))
                .build();
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body);
    }
}

```

## c08_future/CompletableFutureApiLearn.java

```java
package com.chuwa.tutorial.t08_multithreading.c08_future;

import org.junit.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertTrue;

public class CompletableFutureApiLearn {


    @Test
    public void demo01() {
        CompletableFuture<String> completableFuture = new CompletableFuture();

        ExecutorService executorService = Executors.newCachedThreadPool();

        executorService.submit(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            completableFuture.complete("Hello");
        });

        try {
            System.out.println(completableFuture.get());
            System.out.println("main thread won't wait for the result");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Test
    public void demo02() {


        CompletableFuture<String> cf1 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(2000);
                System.out.println(Thread.currentThread() + ": Hello2");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return "Hello1";
        });
        CompletableFuture<Void> cf2 = CompletableFuture.runAsync(() -> {
                    try {
                        Thread.sleep(1000);
                        System.out.println(Thread.currentThread() + ": Hello2");
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                );
        try {
            System.out.println(cf1.get());
            System.out.println(cf2.get());
            System.out.println("main thread won't wait for the result");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Test
    public void demo03() {
        CompletableFuture<String> completableFuture = CompletableFuture.supplyAsync(() -> "Hello");
        CompletableFuture<String> future = completableFuture
                .thenApply(s -> s + " World");

        try {
            System.out.println(future.get());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Test
    public void demo04() {
        CompletableFuture<String> completableFuture = CompletableFuture.supplyAsync(() -> "Hello");

        CompletableFuture<Void> future = completableFuture
                .thenAccept(s -> System.out.println("Computation returned: " + s));

        try {
            future.get();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void demo05() {
        CompletableFuture<String> completableFuture = CompletableFuture.supplyAsync(() -> "Hello");

        CompletableFuture<Void> future = completableFuture
                .thenRun(() -> System.out.println("Computation finished."));

        try {
            future.get();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

 
    @Test
    public void demo06() {
        CompletableFuture<String> future1
                = CompletableFuture.supplyAsync(() -> "Hello")
                .thenCompose(s -> CompletableFuture.supplyAsync(() -> s + " World"));

        CompletableFuture<CompletableFuture<String>> future2 = CompletableFuture.supplyAsync(() -> "Hello")
                .thenApply(s -> CompletableFuture.supplyAsync(() -> s + " World"));

        try {
            System.out.println(future1.get());

            System.out.println(future2.get());
            System.out.println(future2.get().get());
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }

  
    @Test
    public void demo07() {
        CompletableFuture<String> completableFuture
                = CompletableFuture.supplyAsync(() -> {
                    System.out.println("1");
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    System.out.println("2");
                    return "Hello";
                })
                .thenCombine(CompletableFuture.supplyAsync(() -> {
                    System.out.println("3");
                    return " World";
                }), (s1, s2) -> s1 + s2);

        try {
            System.out.println(completableFuture.get());
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }

   
    @Test
    public void demo08() {
        CompletableFuture future = CompletableFuture.supplyAsync(() -> "Hello")
                .thenAcceptBoth(CompletableFuture.supplyAsync(() -> " World"),
                        (s1, s2) -> System.out.println(s1 + s2));
    }

   
    @Test
    public void demo09() {
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> "Hello");
        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> "Beautiful");
        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> "World");

        CompletableFuture<Void> combinedFuture = CompletableFuture.allOf(future1, future2, future3);

        try {
            combinedFuture.get();

            assertTrue(future1.isDone());
            assertTrue(future2.isDone());
            assertTrue(future3.isDone());
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void demo10() {
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> "Hello");
        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> "Beautiful");
        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> "World");

        CompletableFuture<Void> combinedFuture = CompletableFuture.allOf(future1, future2, future3);

        try {
            String combined = Stream.of(future1, future2, future3)
                    .map(CompletableFuture::join)
                    .collect(Collectors.joining(" "));

            System.out.println(combined);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

 
    @Test
    public void demo11() {
        CompletableFuture<Integer> completableFuture = CompletableFuture.supplyAsync(() -> {
            System.out.println("111");
            return 1;
        }).handle((f, e) -> {
            int i = 10 / 0;
            System.out.println("222");
            return f + 2;
        }).handle((f, e) -> {
            System.out.println("333");
            return f + 3;
        }).whenComplete((v, e) -> {
            System.out.println("complete");
            if (e == null) {
                System.out.println("calculate result： " + v);
            }
        }).exceptionally(e -> {
            e.printStackTrace();
            System.out.println(e.getMessage());
            return null;
        });

        try {
            System.out.println(completableFuture.get());
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }
}
```

## c08_future/FutureExample.java

```java
package com.chuwa.tutorial.t08_multithreading.c08_future;

import java.util.concurrent.*;

public class FutureExample {

    public static void main(String[] args) {

        ExecutorService executorService = Executors.newSingleThreadExecutor();


        Callable<String> task = () -> {

            Thread.sleep(5000);
            System.out.println("Printing something...");
            return "Task completed";
        };


        Future<String> resFuture = executorService.submit(task);

        System.out.println("Task submitted, waiting for result...");

        try {

            String result = resFuture.get(2, TimeUnit.SECONDS);
            System.out.println("Result from task: " + result);
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        } catch (TimeoutException e) {
            throw new RuntimeException(e);
        }


        executorService.shutdown();
    }
}
```

## c08_future/FutureVsCompletableFuture.java

```java
package com.chuwa.tutorial.t08_multithreading.c08_future;

import org.junit.jupiter.api.Test;

import java.util.concurrent.*;


public class FutureVsCompletableFuture {

    @Test
    public void testFuture() {
        ExecutorService executorService = Executors.newFixedThreadPool(2);

        Future<Integer> futureResult = executorService.submit(() -> {
            TimeUnit.SECONDS.sleep(5); // Simulate a delay
            return 10 + 20;
        });

        try {
            // Perform other tasks while waiting for the result
            System.out.println("Performing other tasks...");

            // Get the result from the Future (blocking)
            int result = futureResult.get();
            System.out.println("Result from the future: " + result);

            System.out.println("----");
            // Prevent the main thread from exiting immediately
            for (int i = 0; i < 7; i++) {
                System.out.println("step " + i);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        } finally {
            executorService.shutdown();
        }
    }

    @Test
    public void testCompletableFuture() {
        CompletableFuture<Integer> completableFuture = CompletableFuture.supplyAsync(() -> {
            try {
                TimeUnit.SECONDS.sleep(5); // Simulate a delay
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return 10 + 20;
        });

        // Perform other tasks while waiting for the result
        System.out.println("Performing other tasks...");

        // Handle the result from the CompletableFuture (non-blocking)
        completableFuture.thenAccept(result -> System.out.println("Result from the CompletableFuture: " + result));

        System.out.println("----");
        // Prevent the main thread from exiting immediately
        for (int i = 0; i < 7; i++) {
            System.out.println("step " + i);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

    }
}

```

## c08_future/batch_payments/BatchPayment.java

```java
package com.chuwa.tutorial.t08_multithreading.c08_future.batch_payments;

import java.util.Arrays;
import java.util.List;

import static com.chuwa.tutorial.t08_multithreading.c08_future.batch_payments.OrderProcessUtil.*;

public class BatchPayment {

    public static void main(String[] args) {
        List<String> orderIds = Arrays.asList("order1", "order2", "order3");

        for (String orderId : orderIds) {
            Order order = queryOrder(orderId);
            boolean paymentResult = makePayment(order);
            sendEmail(order, paymentResult);
        }
    }



}

```

## c08_future/batch_payments/BatchPaymentCompletableFuture.java

```java
package com.chuwa.tutorial.t08_multithreading.c08_future.batch_payments;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.chuwa.tutorial.t08_multithreading.c08_future.batch_payments.OrderProcessUtil.*;

public class BatchPaymentCompletableFuture {
 
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        List<String> orderIds = Arrays.asList("order1", "order2", "order3");
        ExecutorService executorService = Executors.newFixedThreadPool(3);

        List<CompletableFuture<Order>> orderFutures = new ArrayList<>();
        for (String orderId : orderIds) {
            CompletableFuture<Order> future = CompletableFuture.supplyAsync(() -> queryOrder(orderId), executorService);
            orderFutures.add(future);
        }

        List<CompletableFuture<Void>> emailFutures = new ArrayList<>();
        for (CompletableFuture<Order> orderFuture : orderFutures) {

            CompletableFuture<Void> future = orderFuture
                    .thenApplyAsync(OrderProcessUtil::makePayment, executorService)
                    .thenAcceptAsync(paymentResult -> sendEmail(orderFuture.join(), paymentResult), executorService);
            emailFutures.add(future);
        }

        CompletableFuture.allOf(emailFutures.toArray(new CompletableFuture[0])).join();
        executorService.shutdown();
    }

```

## c08_future/batch_payments/BatchPaymentFuture.java

```java
package com.chuwa.tutorial.t08_multithreading.c08_future.batch_payments;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.chuwa.tutorial.t08_multithreading.c08_future.batch_payments.OrderProcessUtil.*;

public class BatchPaymentFuture {


    public static void main(String[] args) throws ExecutionException, InterruptedException {

        List<String> orderIds = Arrays.asList("order1", "order2", "order3");
        ExecutorService executorService = Executors.newFixedThreadPool(3);

        List<Future<Order>> orderFutures = new ArrayList<>();
        for (String orderId : orderIds) {
            Future<Order> future = executorService.submit(() -> queryOrder(orderId));
            orderFutures.add(future);
        }

        List<Future<Boolean>> paymentFutures = new ArrayList<>();
        for (Future<Order> orderFuture : orderFutures) {
            Order order = orderFuture.get();
            Future<Boolean> future = executorService.submit(() -> makePayment(order));
            paymentFutures.add(future);
        }

        for (int i = 0; i < paymentFutures.size(); i++) {
            boolean paymentResult = paymentFutures.get(i).get();
            sendEmail(orderFutures.get(i).get(), paymentResult);
        }

        executorService.shutdown();

    }

}
```

## c08_future/batch_payments/Order.java

```java
package com.chuwa.tutorial.t08_multithreading.c08_future.batch_payments;

public class Order {
    String id;
    double amount;

    Order(String id, double amount) {
        this.id = id;
        this.amount = amount;
    }


}
```

## c08_future/batch_payments/OrderProcessUtil.java

```java
package com.chuwa.tutorial.t08_multithreading.c08_future.batch_payments;

public class OrderProcessUtil {
    public static Order queryOrder(String orderId) {
        // Query order from database or other source
        return new Order(orderId, 100.0);
    }

    public static boolean makePayment(Order order) {
        // Process payment for the order
        return true;
    }

    public static void sendEmail(Order order, boolean paymentResult) {
        // Send email notification based on the payment result
    }
}
```

## c09_ForkJoin/ForkJoinLearn.java

```java
package com.chuwa.tutorial.t08_multithreading.c09_ForkJoin;

import org.junit.Test;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Future;
import java.util.concurrent.RecursiveTask;

public class ForkJoinLearn {
    @Test
    public void demo01() {
        ForkJoinTask forkJoinTask = new ForkJoinTask(1, 10000);
        ForkJoinPool forkJoinPool = new ForkJoinPool();
        Future<Integer> future = forkJoinPool.submit(forkJoinTask);

        try {
            System.out.println(future.get());
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }
}


class ForkJoinTask extends RecursiveTask<Integer> {
    private final int threhold = 5;
    private int first;
    private int last;

    public ForkJoinTask(int first, int last) {
        this.first = first;
        this.last = last;
    }

    @Override
    protected Integer compute() {
        int result = 0;
        if (last - first <= threhold) {
            // small task calculate the result directly
            for (int i = first; i <= last; i++) {
                result += i;
            }
        } else {
            // divide the big task into small ones
            int middle = first + (last - first) / 2;
            ForkJoinTask leftTask = new ForkJoinTask(first, middle);
            ForkJoinTask rightTask = new ForkJoinTask(middle + 1, last);

            leftTask.fork();
            rightTask.fork();
            result = leftTask.join() + rightTask.join();
        }
        return result;
    }
}
```

## c10_ThreadLocal/ThreadLocalLearn.java

```java
package com.chuwa.tutorial.t08_multithreading.c10_ThreadLocal;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadLocalLearn {

    public static void main(String[] args) {
        MyData myData = new MyData();

        ExecutorService threadPool = Executors.newFixedThreadPool(3);

        try {
            for (int i = 0; i < 3; i++) {
                threadPool.submit(() -> {
                    try {
                        for (int j = 0; j < 5; j++) {
                            Integer beforeInt = myData.threadLocalField.get();
//                            Integer beforeInt = myData.sharedField;
                            myData.add();
                            Integer afterInt = myData.threadLocalField.get();
//                            Integer afterInt = myData.sharedField;
                            System.out.println(Thread.currentThread().getName() + "\t" + "beforeInt:" + beforeInt + "\t afterInt: " + afterInt);
                        }
                    } finally {
                        // The current thread's value for this thread-local variable must be removed, or it may cause
                        // memory leaks.
                        myData.threadLocalField.remove();
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            threadPool.shutdown();
        }
    }
}


class MyData {
    ThreadLocal<Integer> threadLocalField = ThreadLocal.withInitial(() -> 0);

    public void add() {
        threadLocalField.set(1 + threadLocalField.get());
    }
}

//class MyData {
//    Integer sharedField = 0;
//
//    public void add() {
//        sharedField++;
//    }
//}
```

---

## 23. Create 2 threads: one prints 1,3,5,7,9 and the other prints 2,4,6,8,10

## Solution 1: use `synchronized` + `wait/notifyAll`
```java
public class OddEvenPrinterSync {
    private final Object lock = new Object();
    private int number = 1;
    private final int max = 10;

    public void printOdd() {
        while (true) {
            synchronized (lock) {
                while (number <= max && number % 2 == 0) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                if (number > max) {
                    lock.notifyAll();
                    return;
                }

                System.out.println(Thread.currentThread().getName() + ": " + number++);
                lock.notifyAll();
            }
        }
    }

    public void printEven() {
        while (true) {
            synchronized (lock) {
                while (number <= max && number % 2 == 1) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                if (number > max) {
                    lock.notifyAll();
                    return;
                }

                System.out.println(Thread.currentThread().getName() + ": " + number++);
                lock.notifyAll();
            }
        }
    }

    public static void main(String[] args) {
        OddEvenPrinterSync printer = new OddEvenPrinterSync();

        Thread odd = new Thread(printer::printOdd, "OddThread");
        Thread even = new Thread(printer::printEven, "EvenThread");

        odd.start();
        even.start();
    }
}
```

## Solution 2: use `ReentrantLock` + `Condition`
```java
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class OddEvenPrinterLock {
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition condition = lock.newCondition();
    private int number = 1;
    private final int max = 10;

    public void printOdd() {
        while (true) {
            lock.lock();
            try {
                while (number <= max && number % 2 == 0) {
                    condition.await();
                }

                if (number > max) {
                    condition.signalAll();
                    return;
                }

                System.out.println(Thread.currentThread().getName() + ": " + number++);
                condition.signalAll();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } finally {
                lock.unlock();
            }
        }
    }

    public void printEven() {
        while (true) {
            lock.lock();
            try {
                while (number <= max && number % 2 == 1) {
                    condition.await();
                }

                if (number > max) {
                    condition.signalAll();
                    return;
                }

                System.out.println(Thread.currentThread().getName() + ": " + number++);
                condition.signalAll();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } finally {
                lock.unlock();
            }
        }
    }

    public static void main(String[] args) {
        OddEvenPrinterLock printer = new OddEvenPrinterLock();

        Thread odd = new Thread(printer::printOdd, "OddThread");
        Thread even = new Thread(printer::printEven, "EvenThread");

        odd.start();
        even.start();
    }
}
```

---

## 24. Create 3 threads: one outputs 1-10, one outputs 11-20, one outputs 21-30

```java
public class PrintNumberRanges {
    static class RangeTask implements Runnable {
        private final int start;
        private final int end;

        public RangeTask(int start, int end) {
            this.start = start;
            this.end = end;
        }

        @Override
        public void run() {
            for (int i = start; i <= end; i++) {
                System.out.println(Thread.currentThread().getName() + ": " + i);
            }
        }
    }

    public static void main(String[] args) {
        Thread t1 = new Thread(new RangeTask(1, 10), "Thread-0");
        Thread t2 = new Thread(new RangeTask(11, 20), "Thread-1");
        Thread t3 = new Thread(new RangeTask(21, 30), "Thread-2");

        t1.start();
        t2.start();
        t3.start();
    }
}
```

---

## 25. CompletableFuture

## Homework 1: asynchronously get the sum and product of two integers
```java
import java.util.concurrent.CompletableFuture;

public class CompletableFutureHomework1 {
    public static void main(String[] args) {
        int a = 4;
        int b = 5;

        CompletableFuture<Integer> sumFuture = CompletableFuture.supplyAsync(() -> a + b);
        CompletableFuture<Integer> productFuture = CompletableFuture.supplyAsync(() -> a * b);

        sumFuture.thenAccept(sum -> System.out.println("Sum = " + sum));
        productFuture.thenAccept(product -> System.out.println("Product = " + product));

        CompletableFuture.allOf(sumFuture, productFuture).join();
    }
}
```

## Homework 2: fetch data from three APIs and merge for further processing

This example uses Java 11+ `HttpClient` and fake public APIs from `jsonplaceholder.typicode.com`.

### Mapping used for simulation
- product -> `/posts/1`
- reviews -> `/comments?postId=1`
- inventory -> `/todos/1`

```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class CompletableFutureHomework2 {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public static void main(String[] args) {
        CompletableFuture<String> productFuture = fetch("https://jsonplaceholder.typicode.com/posts/1");
        CompletableFuture<String> reviewsFuture = fetch("https://jsonplaceholder.typicode.com/comments?postId=1");
        CompletableFuture<String> inventoryFuture = fetch("https://jsonplaceholder.typicode.com/todos/1");

        CompletableFuture<MergedData> mergedFuture = productFuture.thenCombine(reviewsFuture,
                        (product, reviews) -> new PartialData(product, reviews))
                .thenCombine(inventoryFuture,
                        (partial, inventory) -> new MergedData(partial.product(), partial.reviews(), inventory));

        MergedData result = mergedFuture.join();

        System.out.println("=== Merged Result ===");
        System.out.println("Product JSON: " + result.productJson());
        System.out.println("Reviews JSON: " + result.reviewsJson());
        System.out.println("Inventory JSON: " + result.inventoryJson());
    }

    private static CompletableFuture<String> fetch(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body);
    }

    record PartialData(String product, String reviews) {}
    record MergedData(String productJson, String reviewsJson, String inventoryJson) {}
}
```

## Homework 3: add exception handling, return default values, and log the exception
```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class CompletableFutureHomework3 {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public static void main(String[] args) {
        CompletableFuture<String> productFuture = fetchWithFallback(
                "https://jsonplaceholder.typicode.com/posts/1",
                "{\"id\":0,\"title\":\"default product\"}"
        );

        CompletableFuture<String> reviewsFuture = fetchWithFallback(
                "https://jsonplaceholder.typicode.com/comments?postId=1",
                "[]"
        );

        CompletableFuture<String> inventoryFuture = fetchWithFallback(
                "https://jsonplaceholder.typicode.com/todos/1",
                "{\"id\":0,\"status\":\"unknown\"}"
        );

        CompletableFuture<MergedData> mergedFuture = productFuture.thenCombine(reviewsFuture,
                        (product, reviews) -> new PartialData(product, reviews))
                .thenCombine(inventoryFuture,
                        (partial, inventory) -> new MergedData(partial.product(), partial.reviews(), inventory));

        MergedData result = mergedFuture.join();

        System.out.println("=== Safe Merged Result ===");
        System.out.println("Product JSON: " + result.productJson());
        System.out.println("Reviews JSON: " + result.reviewsJson());
        System.out.println("Inventory JSON: " + result.inventoryJson());
    }

    private static CompletableFuture<String> fetchWithFallback(String url, String defaultValue) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .exceptionally(ex -> {
                    System.err.println("Failed to fetch " + url + ": " + ex.getMessage());
                    return defaultValue;
                });
    }

    record PartialData(String product, String reviews) {}
    record MergedData(String productJson, String reviewsJson, String inventoryJson) {}
}
```

Exception is handled with `exceptionally(...)`. It catches the error, logs exception information, returns a safe default value, and lets the full async pipeline continue instead of failing completely.

---