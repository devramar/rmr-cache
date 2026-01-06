package dev.ramar.cache;

import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.Collections;


public class MemorySource<T> implements CacheSource<T>
{


    public MemorySource()
    {}

    public MemorySource(CacheInvalidator<T> invalidator)
    {
        this.invalidator = invalidator;
    }



    private final Map<Long, T> items = Collections.synchronizedMap(new HashMap<>());

    /* CacheSource
    --===------------
    */

    private CacheInvalidator<T> invalidator;
    public CacheInvalidator<T> invalidator()
    { return this.invalidator; }
    
    public MemorySource<T> invalidator(CacheInvalidator<T> invalidator)
    { this.invalidator = invalidator; return this; }


    public void set(long id, T value)
    {
        boolean changed = false;
        if( value == null )
            changed = this.items.remove(id) != null;

        else
            /// if value != what was at <id>, then something happened
            changed = !value.equals(this.items.put(id, value));

        if( changed )
            this.onSet(id, value);
    }

    public void remove(long id)
    {
        this.items.remove(id);
    }



    /// get without checking cache
    public Optional<T> dirtyGet(long id)
    {
        return Optional.ofNullable(this.items.get(id));
    }


    /* DataSource
    --====----------
    */

    public boolean has(long id)
    { return this.items.containsKey(id); }
}