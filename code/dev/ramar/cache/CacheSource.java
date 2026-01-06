package dev.ramar.cache;

import java.util.Optional;

public interface CacheSource<T> extends DataSource<T>
{
    /* CacheSource
    --===------------
    */
    public CacheInvalidator<T> invalidator();


    /// potentially sets <value> to <id>.
    /// .set(id) does not explicitly mean .get(id) will return.
    /// you must check the contract of the implementer.
    /// ie: .set() might invoke an asynchronous flow that .get() might not instantly reflect.
    public void set(long id, T value);

    /// if a change to the implemented CacheSource is changed, call this method
    default void onSet(long id, T value)
    {
        CacheInvalidator<T> invalidator = this.invalidatorOrThrow();

        invalidator.onSet(id, value);
    }



    public void remove(long id);

    /// get without checking cache
    public Optional<T> dirtyGet(long id);


    /* DataSource
    --====----------
    */

    // public boolean has(long id);


    /* Implementation
    --===---------------
    */

    public default Optional<T> get(long id)
    {
        Optional<T> _item = this.dirtyGet(id);
        if( _item.isEmpty() )
            return Optional.empty();


        T item = _item.get();
        CacheInvalidator<T> invalidator = this.invalidatorOrThrow();

        boolean invalid = invalidator.isInvalid(id, item);
        if( !invalid )
            return Optional.of(item);

        /// entry is invalid, remove from self and return empty
        this.remove(id);

        return Optional.empty();
    }


    public default CacheInvalidator<T> invalidatorOrThrow()
    {
        CacheInvalidator<T> exp = this.invalidator();
        if( exp == null )
            throw new IllegalStateException("CacheSource " + this + " has a null invalidator");

        return exp;
    }
}