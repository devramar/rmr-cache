package test.ramar.cache;

import dev.ramar.cache.*;

import java.util.*;

public class TestInvalidator<T> extends CacheInvalidator<T>
{

    public TestInvalidator(CacheSource<T> source, double expiryTimeSec)
    {
        this(source);
        this.expiryTimeMsec = (long)(expiryTimeSec * 1000l);
    }

    private long expiryTimeMsec = 1000;

    public TestInvalidator(CacheSource<T> source)
    {
        super(source);
    }
    
    Map<Long, Long> timeAdded = new HashMap<>();


    @Override
    public void onSet(long id, T item)
    {
        timeAdded.put(id, System.currentTimeMillis());
    }


    public boolean isInvalid(long id, T item)
    {
        Long addedTime = timeAdded.get(id);
        if( addedTime == null )
            return true;

        long addedDelta = Math.abs(addedTime - System.currentTimeMillis());

        boolean valid = addedDelta <= this.expiryTimeMsec;
        if( !valid )
            timeAdded.remove(id);

        return !valid;
    }
}