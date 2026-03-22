# HW5

## 1. Read: https://www.interviewbit.com/multithreading-interview-questions/#class-level-lock-vs-object-level-lock

## 2. Write a thread-safesingletonclass

## 3. How to create a new thread (Please also consider Thread Pool approach)?

1. Thread class (basic, not recommended)
2. Runnable (most common)
3. Callable + Future (for result)
4. Thread pool (best practice)

## 4. Difference between Runnable and Callable?
runnable has no return;

callable has return and expect checked exception.

## 5. What is the difference between `t.start()` and `t.run()`?

t.start starts a new thread to excute the task(run())

t.run() excute the task in the current thread.

## 6. Which way of creating threads is better: `Thread` class or `Runnable` interface?

Runnable interface is better.

Implement runnable decoupled thread and task execution.

Otherwise thread and task are always binded and will be executed at the same time.

## 7. What are the thread statuses?
- NEW

    The thread is created but has not started yet.

    `Example: Thread t = new Thread();`

    RUNNABLE

    The thread is ready to run or is currently running, waiting for CPU scheduling.

    (In Java, RUNNABLE includes both “ready” and “running” states)


- BLOCKED

    The thread is waiting to acquire a lock to enter a synchronized block or method.

- WAITING

    The thread is waiting indefinitely until another thread notifies it.

    (It will not wake up by itself.)

- TIMED_WAITING

    It will wake up automatically after the time expires.

- TERMINATED

    The thread has finished execution.



## 9. How do threads communicate with each other?

Threads communicate with each other mainly through shared memory and coordination mechanisms 

such as 

wait/notify, join, and higher-level concurrency utilities.

## 10. What’s the difference between class lock and object lock?

In java, each and every class has a unique lock usually referred to as a class level lock. These locks are achieved using the keyword ‘static synchronized’ and can be used to make static data thread-safe. It is generally used when one wants to prevent multiple threads from entering a synchronized block. 

## 11. What is `join()` method?

`join()` is a method in Java used to make one thread wait for another thread to finish.

When thread A calls `threadB.join()`, thread A pauses and does not continue until thread B has completed execution.

## 12. What is `yield()` method?

yield() is a static method in Java that tells the scheduler:

```I am willing to pause now, and let other threads of the same priority run.```

It is only a hint, not a guarantee. The current thread may pause briefly, or it may continue running if the scheduler decides so.

## 13. What is ThreadPool? How many types of ThreadPool? What is the TaskQueue in ThreadPool?

A ThreadPool is a group of reusable threads used to execute tasks. It improves performance by avoiding frequent thread creation and destruction.

Common types of ThreadPool are:
- FixedThreadPool
- CachedThreadPool
- SingleThreadExecutor
- ScheduledThreadPool

The TaskQueue is the queue that stores tasks waiting to be executed when all threads are busy.


## 14. Which library is used to create ThreadPool? Which interface provides main functions of thread pool?

The library used to create a ThreadPool is `java.util.concurrent`.

The main interface that provides thread pool functions is `ExecutorService`.

Executors is a utility class used to create thread pools, and `ExecutorService` provides methods such as `submit()`, `execute()`, and `shutdown()`.

## 15. How to submit a task to ThreadPool?

A task can be submitted to a ThreadPool by using execute() or submit() methods of ExecutorService.

- `execute()` is used to run a task without returning a result.
- `submit()` is used to run a task and can return a Future result.

## 16. What is the advantage of ThreadPool?

The advantages of ThreadPool are:

- It reuses threads instead of creating new threads for every task.
- It reduces the overhead of thread creation and destruction.
- It improves performance.
- It helps control the number of concurrent threads.
- It makes task management easier.

## 17. Difference between `shutdown()` and `shutdownNow()` methods of executor

`shutdown()` stops the executor from accepting new tasks, but allows already submitted tasks to continue until they finish.

`shutdownNow()` stops the executor from accepting new tasks, tries to interrupt the tasks that are currently running, and returns the tasks that are still waiting in the queue.


## 18. What is Atomic classes? How many types of Atomic classes? Give some code examples of Atomic classes and their main methods. When to use them?

Atomic classes are thread-safe classes in Java used to perform atomic operations on a single variable without using `synchronized`.

Common Atomic classes are:

- `AtomicInteger`
- `AtomicLong`
- `AtomicBoolean`
- `AtomicReference`

Common methods:

- `get()`
- `set()`
- `incrementAndGet()`
- `decrementAndGet()`
- `compareAndSet()`

e.g.
```java
// AtomicInteger
AtomicInteger count = new AtomicInteger(0);
count.incrementAndGet();
count.addAndGet(5);
count.compareAndSet(6, 10);

// AtomicBoolean
AtomicBoolean flag = new AtomicBoolean(false);
flag.set(true);
flag.compareAndSet(true, false);

```

## 19. What is concurrent collections? Can you list some concurrent data structures (thread-safe)?

Concurrent collections are thread-safe collection classes in Java designed for use in multithreaded environments.

They allow multiple threads to access and modify collections more safely than normal collections such as `ArrayList` or `HashMap`.

Some common concurrent data structures are:

- `ConcurrentHashMap`
- `CopyOnWriteArrayList`
- `CopyOnWriteArraySet`
- `ConcurrentLinkedQueue`
- `BlockingQueue`
- `ConcurrentSkipListMap`
- `ConcurrentSkipListSet`

## 20. What kinds of locks do you know? What is the advantage of each lock?

- `synchronized` lock  
  Easy to use and built into Java. It provides simple thread safety.

- `ReentrantLock`  
  More flexible than `synchronized`. It supports manual lock and unlock, tryLock, and fair locking.

- `ReadWriteLock`  
  Allows multiple threads to read at the same time, but only one thread to write. It improves performance when reads are more frequent than writes.

- `Object lock`  
  Locks a specific object. It is useful when different objects should not affect each other.

## 21. What is `Future` and `CompletableFuture`? List some main methods of `CompletableFuture`.

`Future` represents the result of an asynchronous task. It allows a program to check whether a task is done and get the result later.

`CompletableFuture` is an advanced version of `Future`. It supports asynchronous programming, task chaining, combining multiple tasks, and exception handling.

Some main methods of `CompletableFuture` are:

- `supplyAsync()`
- `runAsync()`
- `thenApply()`
- `thenAccept()`
- `thenRun()`
- `thenCombine()`
- `allOf()`
- `anyOf()`
- `exceptionally()`
- `get()`
- `join()`


