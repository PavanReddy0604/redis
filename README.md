
## Caching
Caching is a technique that stores copies of frequently accessed data in a high-speed storage layer to improve retrieval times and reduce load on the primary data source. When an application needs data, it first checks the cache; if found (cache hit), it retrieves the data quickly, otherwise (cache miss), it fetches from the primary source and stores a copy in the cache for future requests

## Caching Strategies
### Cache-Aside (Lazy Loading)

- Application checks cache first
- If miss, loads from primary source and updates cache
- Best for: Read-heavy workloads with infrequent updates

### Write-Through

- Writes data to both cache and primary store simultaneously
- Ensures consistency but increases write latency
- Best for: Applications requiring data consistency

### Write-Behind (Write-Back)

- Writes only to cache initially
- Cache updates primary store asynchronously
- Best for: Write-heavy workloads where some data loss is acceptable

### Refresh-Ahead

- Cache proactively refreshes entries before they expire
- Reduces cache misses but may waste resources refreshing unused data
- Best for: Predictable access patterns with known hot items

### Redis
Redis is an in-memory data store that excels as a caching solution due to its speed, versatility, and features specifically designed for caching workloads.

**How Redis Stores Data** : 
Redis stores data entirely in memory (**RAM**), which provides several key characteristics:

- **Key-Value Storage**: All data in Redis is stored as key-value pairs
- **In-Memory First**: Primary storage is in RAM for extremely fast access
- **Binary-Safe**: Keys and values can contain any binary sequence
- **Value Type Awareness**: Unlike simple key-value stores, Redis understands the structure of stored values
- **Memory Mapping**: Redis uses specialized data structures optimized for memory efficiency

**The basic data flow in Redis:**

1. Data is read/written to RAM first
2. Optional persistence can write to disk asynchronously
3. Memory is managed with specialized algorithms and data structures

#### Redis Memory Management
Redis uses several techniques for efficient memory utilization:

- **Memory Allocation**: Redis uses a custom memory allocator (jemalloc) to reduce fragmentation
- **Internal Encoding**: Small data structures are encoded efficiently:
- Small integers are stored as actual integers rather than strings
- Short strings use an optimized representation
- **Shared Objects**: Common values (like small integers) are shared between keys
- **Memory Limits**: Configurable maximum memory usage prevents crashes
- **Eviction Policies**: Automatic removal of keys when memory limits are reached

**Redis Cache Performance**

Redis achieves high performance as a caching system through:

- Single-Threaded Model: Eliminates locking overhead and complex concurrency issues
- Event Loop Architecture: Efficiently handles multiple connections
- Optimized Data Structures: Specialized implementations for different use cases
- Pipeline Support: Batching commands reduces network overhead
- Atomic Operations: Built-in support for atomic primitives
- Minimal Copying: Zero-copy operations where possible

### Redis Cache in Spring Boot
To achieve caching with Redis in spring boot add the following dependency
```xml
	   <dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-redis</artifactId>
           </dependency>

```

and add `@EnableCaching` annotation on the main class

Now, we are ready to use some caching techniques like below
1. `@Cacheable`: This annotation is used to indicate that the result of a method should be cached. 
    - If the method is called again with the same parameters, the cached result is returned instead of executing the method.
```java
            @Cacheable(value = "users", key = "#id")
            public UserDTO getUserById(long id) {
                // Method implementation
            }
```
2. `@CachePut`: This annotation is used to update the cache with the result of the method. 
     - It ensures that the method is always executed and the result is placed in the cache.
```java
            @CachePut(value = "users", key = "#user.id")
            public UserDTO updateUser(UserDTO user) {
                // Method implementation
            }   
```
3.`@CacheEvict`: used to remove specific entries from the cache. 
    - It can be applied to methods to indicate that certain cache entries should be evicted when the method is called. This is useful for keeping the cache in sync with the underlying data store, especially when data is modified or deleted.