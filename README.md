# CACHE

Ramar's Caching package

this is a library for doing caching, and multiple tiers of caching, in java.

see:

```java

MemorySource;     // in-memory cache
FileSource;       // directory & file backed cache
CacheInvalidator; // generic way to invalidate an entry.

MemorySource<String> source = new MemorySource<>(new CacheInvalidator<String>(/* 1 second then invalid */));

source.set(1230l, "a string!");

source.get(1230l); // Optional<"a string!">

Thread.sleep(1500);

source.get(1230l); // Optional.empty
```

multi tiering works through TieredSource
```java

MemorySource<String> memoryTier = /* eg. 1s cache */;
/// v example class! not real. you gotta implement this if u want it
AWSS3BucketSource<String> cloudTier =  /* eg. 30day persistent cache */;

TieredCacheSource<String> tiering = new TieredCacheSource<>()
    .with(memoryTier)
    .with(cloudTier)
;
/// finds each CacheSource and synchronously .sets(id, String)
tiering.set(123123, "hello");
/// returns the first DataSource that .gets() a non empty Optional
tiering.get(123123, "hello");

```

common usage:
some class has a `List<?>` but only has getter for `Iterable<?>`, want to perform `Stream`-like filtering on results,
so I'll:
```java
StreamAssist.From(/*<the call>*/)
    .map(item -> operation(item))
    .forEach(item -> doSomething(item))
;
```
and although you usually can just `Stream::iterator` instead of `StreamAssist::Wrap`, past me thought itd be nice 
to be verbose sometimes, but i find myself not following that metric a lot of the times and do see its redundancy.

## Building / JRunner

This project is a JRunner project. if you wanna build it, you can't right now! gotta manually do it ;)