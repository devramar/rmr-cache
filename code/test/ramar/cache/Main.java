package test.ramar.cache;


import dev.ramar.test.*;


public class Main
{
    public static void main(String... args)
    {
        TestUtil.Test(
            InvalidationTests.class,
            TieredCacheTests.class,
            TieredDataTests.class
        );
    }
}