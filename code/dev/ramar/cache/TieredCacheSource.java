package dev.ramar.cache;


import java.util.Set;
import java.util.Optional;
import java.util.LinkedHashSet;

import java.util.stream.Stream;

import dev.ramar.iter.StreamAssist;

public class TieredCacheSource<T> implements CacheSource<T>
{


    public TieredCacheSource()
    {}



    private final Set<DataSource<T>> sources = new LinkedHashSet<>();

    private Stream<CacheSource<T>> cacheSources()
    {
        return sources.stream()
            .filter(dsrc -> dsrc instanceof CacheSource)
            .map(dsrc -> (CacheSource<T>)dsrc)
        ;
    }

    public TieredCacheSource<T> withSource(DataSource dataSource)
    {
        this.sources.add(dataSource); return this;
    }

    public void addSource(DataSource source)
    {
        this.sources.add(source);
    }


    public void removeSource(DataSource source)
    {
        this.sources.remove(source);
    }



    /* CacheSource
    --===------------
    */
    public CacheInvalidator<T> invalidator()
    { throw new IllegalStateException("TieredCacheSource.invalidator() accessed!"); }


    /// potentially sets <value> to <id>.
    /// .set(id) does not explicitly mean .get(id) will return.
    /// you must check the contract of the implementer.
    /// ie: .set() might invoke an asynchronous flow that .get() might not instantly reflect.
    public void set(long id, T value)
    {
        for(CacheSource<T> csrc : StreamAssist.Wrap(this.cacheSources()))
            csrc.set(id, value);

        this.onSet(id, value);
    }

    /// if a change to the implemented CacheSource is changed, call this method
    public void onSet(long id, T value)
    {
    }



    public void remove(long id)
    {
        for(CacheSource<T> csrc : StreamAssist.Wrap(this.cacheSources()))
            csrc.remove(id);
    }

    /// get without checking cache
    ///  if we were to call .dirtyGet() of our sources with a default .get() implementation,
    ///  then we'd never actually run the validation logic, so we override .get() and use this
    ///  to fulfill the expected responsibility of dirtyGet
    public Optional<T> dirtyGet(long id)
    {
        for(DataSource<T> dsrc : this.sources)
        {
            Optional<T> item;
            if( dsrc instanceof CacheSource<T> )
            {
                CacheSource<T> csrc = (CacheSource<T>)dsrc;
                item = csrc.dirtyGet(id);
            }
            else
                item = dsrc.get(id);

            if( item.isPresent() )
                return item;
        }
        return Optional.empty();
    }


    /* DataSource
    --====----------
    */

    public boolean has(long id)
    {
        synchronized(this.sources)
        {
            for(DataSource source : this.sources)
            {
                if( source.has(id) )
                    return true;
            }
        }

        return false;
    }


    /// this .get() will check the internal validators
    @Override
    public Optional<T> get(long id)
    {
        synchronized(this.sources)
        {
            for(DataSource source : this.sources)
            {
                Optional<T> item = source.get(id);
                if( item.isPresent() )
                    return item;
            }
        }
        
        return Optional.empty();
    }

}