package test.ramar.cache;


import dev.ramar.test.*;
import dev.ramar.cache.*;

import java.util.*;

public class TieredDataTests
{
    public static final TestExecutor EXECUTOR = TestUtil.Build("test.ramar.cache",
        TieredDataTests::TieredInvalidation
    );

    public static void main(String... args)
    {
        TestUtil.Test(
            TieredDataTests.class
        );
    }


    static double BASE_TIME = 0.1;

    public static void TieredInvalidation()
    {
        MemorySource<String> cache = new MemorySource<String>();
        cache.invalidator(new TestInvalidator<String>(cache, BASE_TIME));

        MemorySource<String> cache2 = new MemorySource<String>();
        cache2.invalidator(new TestInvalidator<String>(cache, BASE_TIME * 2));

        TieredDataSource<String> tcs = new TieredDataSource<>();
        tcs.addSource(cache);
        tcs.addSource(cache2);
        

        cache.set(123123, "hello");
        cache2.set(123123, "hello");

        Optional<String> one = tcs.get(123123);
        assert one.isPresent() && "hello".equals(one.get()) : "instant get failed";
        assert cache.get(123123).isPresent() : "instant get wasn't from the first cache";

        TrySleep(BASE_TIME * 1.5);

        Optional<String> two = tcs.get(123123);
        assert two.isPresent() && "hello".equals(two.get()) : "both caches failed when only the first should've";

        Optional<String> one_one = cache.get(123123);
        assert one_one.isEmpty() : "cache 1 has entry when it's meant to not";

        TrySleep(BASE_TIME * 3);

        Optional<String> three = tcs.get(123123);
        assert three.isEmpty() : "second cache should've dropped, but instead kept the value";
    }


    private static void TrySleep(double seconds)
    {
        try
        {
            Thread.sleep((int)(seconds * 1000));
        }
        catch(InterruptedException ex)
        { }
    }

}