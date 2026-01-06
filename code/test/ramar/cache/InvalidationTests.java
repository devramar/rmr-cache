package test.ramar.cache;


import dev.ramar.test.*;
import dev.ramar.cache.*;

import java.util.*;

public class InvalidationTests
{
    public static final TestExecutor EXECUTOR = TestUtil.Build("test.ramar.cache",
        InvalidationTests::TestInvalidatorTests
    );

    public static void main(String... args)
    {
        TestUtil.Test(
            InvalidationTests.class
        );
    }


    public static void TestInvalidatorTests()
    {
        MemorySource<String> cache = new MemorySource<String>();
        cache.invalidator(new TestInvalidator<String>(cache));

        cache.set(123l, "hello!");

        try
        { Thread.sleep(1500); }
        catch(InterruptedException ex)
        { }

        Optional<String> value = cache.get(123l);
        assert value.isEmpty() : "instant access failed";

        try
        { Thread.sleep(1500); }
        catch(InterruptedException ex)
        { }

        System.out.println();
        Optional<String> value2 = cache.get(123l);

        assert value2.isEmpty() : "timed access succeeded";
    }

}