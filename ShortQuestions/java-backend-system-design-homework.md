# Java Backend System Design Homework

**Topics:** Message Queue Semantics, Database Connection Pool, Distributed Lock, Circuit Breaker

---

## Conceptual Questions

### Q1. Payment System — Which Delivery Semantic?

Use **exactly-once** (or at-least-once + idempotency).

- **At-most-once:** If the consumer crashes before committing, the message is lost — the $100 deduction never happens.
- **At-least-once without idempotency:** If the consumer crashes after processing but before committing the offset, Kafka redelivers the message and the user gets charged twice.
- **Exactly-once implementation:**
  1. Use Kafka transactions — wrap offset commit and downstream produce inside `beginTransaction()` / `commitTransaction()`.
  2. Store `orderId` in the DB with a UNIQUE constraint. A redelivered message hits the constraint and is skipped.
  3. Set `isolation.level=read_committed` so consumers only see committed messages.

---

### Q2. Connection Pool — What Happens When the Pool Is Full?

Since `availableConnections` is empty and `usedConnections.size() == maxPoolSize`:

1. `availableConnections.poll()` returns `null` right away.
2. The size check fails, so no new connection is created.
3. The code calls `availableConnections.poll(maxWaitMs, MILLISECONDS)` and blocks.
4. If another thread releases a connection in time, it's returned to the caller.
5. If the timeout expires, a `SQLException("Timeout waiting for connection")` is thrown.

---

### Q3. Redis Unlock — Race Condition and Fix

**Problem:** `get` and `del` are two separate commands — not atomic. Between them, the TTL can expire and another client can acquire the lock. The original client then deletes someone else's lock.

**Fix:** Use a Lua script so the check-and-delete runs atomically:

```java
private static final String UNLOCK_SCRIPT =
    "if redis.call('get', KEYS[1]) == ARGV[1] then " +
    "  return redis.call('del', KEYS[1]) " +
    "else return 0 end";

public void unlock(String resource, String lockId) {
    try (Jedis jedis = pool.getResource()) {
        jedis.eval(UNLOCK_SCRIPT,
            Collections.singletonList(resource),
            Collections.singletonList(lockId));
    }
}
```

---

### Q4. Circuit Breaker State Matching

| State | Matches |
|-------|---------|
| CLOSED | C — Normal operation, requests pass through, failures counted |
| OPEN | B — All requests blocked, downstream service not called |
| HALF_OPEN | A — A few test requests allowed to check if service recovered |

---

### Q5. Redlock Quorum

Quorum ensures a lock is only granted when a **majority** of nodes agree, preventing two clients from each holding the lock on different node subsets.

For 5 nodes: minimum quorum = `floor(5/2) + 1 = 3`. The client must acquire the lock on at least 3 nodes, tolerating up to 2 failures.

---

### Q6. Why the Kafka Listener Is At-least-once, Not Exactly-once

Kafka auto-commits the offset after the listener returns. If the consumer crashes after `processOrder()` succeeds but before the commit fires, Kafka replays the same message on restart — processing it twice.

For exactly-once you need either Kafka transactions or an idempotent `processOrder()` (e.g., a unique DB constraint on `orderId`).

---

### Q7. Test-on-Borrow vs Background Validation

- **Test-on-borrow:** Validates the connection (e.g., `SELECT 1`) right before handing it to the caller. Always safe, but adds latency to every borrow.
- **Background validation:** A separate thread periodically evicts stale idle connections. Zero latency on borrow, but there's a small window where a connection could go stale.

**Background validation has better performance** — validation cost is spread over time rather than paid on every request.

---

### Q8. ZooKeeper Lock — Why Watch Only the Predecessor?

Watching all nodes (or just the smallest) causes the **herd effect**: when one lock is released, every waiting client wakes up, races to check, and all but one go back to sleep — wasting resources.

Watching only the immediate predecessor means exactly **one** client is notified per release. That client checks if it's now the smallest node, acquires the lock, and everyone else keeps sleeping.

---

## Programming Questions

### Q9. TokenBucketRateLimiter

```java
public class TokenBucketRateLimiter {
    private final int capacity;
    private final int refillRate;
    private double tokens;
    private long lastRefillTime;

    public TokenBucketRateLimiter(int capacity, int refillRate) {
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.tokens = capacity;
        this.lastRefillTime = System.nanoTime();
    }

    public synchronized boolean tryAcquire() {
        long now = System.nanoTime();
        double elapsed = (now - lastRefillTime) / 1_000_000_000.0;
        tokens = Math.min(capacity, tokens + elapsed * refillRate);
        lastRefillTime = now;

        if (tokens >= 1) {
            tokens--;
            return true;
        }
        return false;
    }
}
```

---

### Q10. SimpleCircuitBreaker — canExecute()

```java
public boolean canExecute() {
    if (state == State.CLOSED) {
        return true;
    }
    if (state == State.OPEN) {
        if (System.currentTimeMillis() - lastFailureTime >= waitDurationMs) {
            state = State.HALF_OPEN;
            return true;
        }
        return false;
    }
    return true; // HALF_OPEN
}
```

---

### Q11. At-least-once Kafka Consumer with Manual Commit

```java
// application.properties:
// spring.kafka.consumer.enable-auto-commit=false
// spring.kafka.listener.ack-mode=manual

@KafkaListener(topics = "events")
public void consume(Event event, Acknowledgment ack) {
    eventProcessor.process(event);
    ack.acknowledge(); // only commits if processing succeeded
}
```

If `process()` throws, `ack.acknowledge()` is never called and Kafka redelivers the message. Make `process()` idempotent to handle duplicates safely.

---

### Q12. SimpleConnectionPool

```java
public class SimpleConnectionPool {
    private final BlockingQueue<Connection> available;
    private final Set<Connection> inUse;
    private final int maxSize;
    private final DataSource dataSource;

    public SimpleConnectionPool(DataSource ds, int minSize, int maxSize) throws SQLException {
        this.dataSource = ds;
        this.maxSize = maxSize;
        this.available = new LinkedBlockingQueue<>();
        this.inUse = ConcurrentHashMap.newKeySet();
        for (int i = 0; i < minSize; i++) {
            available.add(dataSource.getConnection());
        }
    }

    public Connection getConnection(long timeoutMs) throws SQLException, InterruptedException {
        Connection conn = available.poll();
        if (conn == null) {
            synchronized (this) {
                if (totalConnections() < maxSize) {
                    conn = dataSource.getConnection();
                }
            }
        }
        if (conn == null) {
            conn = available.poll(timeoutMs, TimeUnit.MILLISECONDS);
            if (conn == null) throw new SQLException("Timeout waiting for connection");
        }
        inUse.add(conn);
        return conn;
    }

    public void releaseConnection(Connection conn) {
        if (inUse.remove(conn)) {
            available.offer(conn);
        }
    }

    private int totalConnections() {
        return available.size() + inUse.size();
    }
}
```
