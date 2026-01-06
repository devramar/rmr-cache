package dev.ramar.cache;


import java.util.Set;
import java.util.Optional;
import java.util.LinkedHashSet;


public class TieredDataSource<T> implements DataSource<T>
{


    public TieredDataSource()
    {}



    private final Set<DataSource<T>> sources = new LinkedHashSet<>(); 

    public TieredDataSource<T> withSource(DataSource dataSource)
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



    /* DataSource
    --===-----------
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