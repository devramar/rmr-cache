package dev.ramar.cache;


public class CacheInvalidator<T>
{
    public CacheInvalidator(CacheSource<T> source)
    { this.source = source; }

    public final CacheSource<T> source;


    public boolean isInvalid(long id, T item)
    {
        return false;
    }



    /// hook for when <source> .set(), and a change occurred
    public void onSet(long id, T item)
    {

    }
}
