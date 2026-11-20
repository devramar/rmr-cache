package dev.ramar.cache;

import java.io.IOException;
import java.io.OutputStream;

import java.nio.charset.StandardCharsets;

import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.nio.file.DirectoryNotEmptyException;

import java.util.Optional;


import dev.ramar.json.JObject;
import dev.ramar.json.jit.JITJObject;

public class FileTableSource implements CacheSource<JObject>
{
    private final Path root;
    private CacheInvalidator<JObject> invalidator;


    public FileTableSource(Path root)
    {
        this.root = root;

        this.EnsureRootExists();
    }

    public FileTableSource(CacheInvalidator<JObject> invalidator, Path root)
    {
        this(root);
        this.invalidator = invalidator;
    }



    private String jsonFileName = "entry.json";
    public FileTableSource jsonFileName(String name)
    { this.jsonFileName = name; return this; }

    private boolean prettyPrint = false;
    public FileTableSource prettyPrint()
    { this.prettyPrint = true; return this; }

    public FileTableSource prettyPrint(boolean val)
    { this.prettyPrint = val; return this; }



    /* CacheSource
    --===------------
    */
    public CacheInvalidator<JObject> invalidator()
    { return this.invalidator; }

    public FileTableSource invalidator(CacheInvalidator<JObject> invalidator)
    { this.invalidator = invalidator; return this; }


    /// potentially sets <value> to <id>.
    /// .set(id) does not explicitly mean .get(id) will return.
    /// you must check the contract of the implementer.
    /// ie: .set() might invoke an asynchronous flow that .get() might not instantly reflect.
    public void set(long id, JObject value)
    {
        Path jsonFile = this.ResolveJsonFile(id);

        if( value == null || value.isNothing() )
        {
            this.remove(id);
            return;
        }

        this.ensureParentExists(jsonFile);

        try(OutputStream os = Files.newOutputStream
        (
            jsonFile,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING,
            StandardOpenOption.WRITE
        ))
        {
            String outString;
            if( this.prettyPrint )
                outString = value.toPrettyString();

            else
                outString = value.toShortString();

            os.write(outString.getBytes(StandardCharsets.UTF_8));
        }
        catch(IOException ex)
        { throw new RuntimeException("Failed writing json file: " + jsonFile, ex); }

        this.onSet(id, value);
    }


    public void remove(long id)
    {
        Path jsonFile = this.ResolveJsonFile(id);
        this.deleteFileIfExists(jsonFile);

        this.tryDeleteIdDirectoryIfEmpty(id);
    }


    /// get without checking cache
    public Optional<JObject> dirtyGet(long id)
    {
        Path jsonFile = this.ResolveJsonFile(id);
        if( !Files.exists(jsonFile) )
            return Optional.empty();

        JObject obj = JITJObject.FromPath(jsonFile);
        return Optional.of(obj);
    }


    /* DataSource
    --====----------
    */
    public boolean has(long id)
    {
        Path jsonFile = this.ResolveJsonFile(id);
        return Files.exists(jsonFile);
    }


    /* Internal
    --====----------
    */
    private Path ResolveIdDirectory(long id)
    { return this.root.resolve(Long.toString(id)); }

    private Path ResolveJsonFile(long id)
    { return this.ResolveIdDirectory(id).resolve(this.jsonFileName); }


    private void EnsureRootExists()
    {
        try
        { Files.createDirectories(this.root); }

        catch(IOException ex)
        { throw new RuntimeException("Failed creating root directory: " + this.root, ex); }
    }

    private void ensureParentExists(Path filePath)
    {
        Path parent = filePath.getParent();
        if( parent == null )
            return;

        try
        { Files.createDirectories(parent); }

        catch(IOException ex)
        { throw new RuntimeException("Failed creating directory: " + parent, ex); }
    }

    private void deleteFileIfExists(Path filePath)
    {
        try
        { Files.deleteIfExists(filePath); }

        catch(IOException ex)
        { throw new RuntimeException("Failed deleting file: " + filePath, ex); }
    }

    private void tryDeleteIdDirectoryIfEmpty(long id)
    {
        Path idDir = this.ResolveIdDirectory(id);

        try
        { Files.deleteIfExists(idDir); }

        catch(DirectoryNotEmptyException ex)
        { /* ignore */ }

        catch(IOException ex2)
        { throw new RuntimeException("Failed deleting directory: " + idDir, ex2); }
    }
}
