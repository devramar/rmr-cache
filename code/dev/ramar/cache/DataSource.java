package dev.ramar.cache;

import java.util.Optional;

public interface DataSource<T>
{

    /* DataSource
    --===-----------
    */
    
    public boolean has(long id);

    public Optional<T> get(long id); 
}
