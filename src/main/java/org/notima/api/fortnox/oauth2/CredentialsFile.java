package org.notima.api.fortnox.oauth2;

import java.io.Closeable;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import org.notima.api.fortnox.clients.FortnoxCredentials;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;

public class CredentialsFile {

    public static final Type KEYS_TYPE = new TypeToken<List<FortnoxCredentials>>() {}.getType();
    public static final String CREDENTIALS_FILE_PROPERTY = "FortnoxCredentialsFile";
    public static final String DEFAULT_CREDENTIALS_FILE_NAME="FortnoxCredentials.json";
	
    private Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private File file;
    private List<FortnoxCredentials> keyList;
    private String fileName;
    

    public CredentialsFile() throws IOException {
    	this(defaultFile());
    }

    /**
     * Uses the given file instead of the one named by the system property {@value #CREDENTIALS_FILE_PROPERTY}.
     * A new file is created readable and writable by the owner only (where the file system supports it).
     * 
     * @param credentialsFile	The file.
     * @throws IOException		If the file can't be created.
     */
    public CredentialsFile(File credentialsFile) throws IOException {
    	file = credentialsFile;
    	fileName = file.getPath();
        if(!file.exists()) {
        	if (file.getParentFile()!=null) {
        		Files.createDirectories(file.getParentFile().toPath());
        	}
            Files.createFile(file.toPath());
            restrictToOwner(file);
        }
    }

    private static File defaultFile() {
    	String name = System.getProperty(CREDENTIALS_FILE_PROPERTY);
    	if (name==null) {
    		name = System.getProperty("user.home") + File.separator + DEFAULT_CREDENTIALS_FILE_NAME;
    	}
    	return new File(name);
    }

    /**
     * Makes the file readable and writable by the owner only, where the file system supports
     * POSIX permissions. On other file systems (Windows) the file keeps the permissions of the
     * directory (the user profile).
     */
    public static void restrictToOwner(File f) {
    	try {
    		Files.setPosixFilePermissions(f.toPath(), PosixFilePermissions.fromString(f.isDirectory() ? "rwx------" : "rw-------"));
    	} catch (UnsupportedOperationException | IOException e) {
    		// Not a POSIX file system
    	}
    }

    public List<FortnoxCredentials> getKeyList() throws FileNotFoundException {
        try (JsonReader reader = new JsonReader(new FileReader(file.getPath()))) {
        	keyList = gson.fromJson(reader, KEYS_TYPE);
        } catch (FileNotFoundException e) {
        	throw e;
        } catch (IOException e) {
        	throw new JsonIOException(e);
        }
        if (keyList == null) {
        	keyList = new ArrayList<FortnoxCredentials>();
        }
        return keyList;
    }
    
    public String getFilePath() {
    	return file.getAbsolutePath();
    }
    
    /**
     * Writes the credentials to a temporary file that then replaces the file, so that another
     * process reading the file never sees it half written.
     */
    public void writeToFile() throws JsonIOException, IOException {
    	Path target = file.toPath().toAbsolutePath();
    	Path tmp = Files.createTempFile(target.getParent(), file.getName(), ".tmp");
    	try {
    		restrictToOwner(tmp.toFile());
    		try (Writer w = new OutputStreamWriter(Files.newOutputStream(tmp), StandardCharsets.UTF_8)) {
    			gson.toJson(keyList, w);
    		}
    		try {
    			Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    		} catch (AtomicMoveNotSupportedException e) {
    			Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
    		}
    	} finally {
    		Files.deleteIfExists(tmp);
    	}
    }

    /** One lock per credentials file within the JVM; a file lock only guards against other processes. */
    private static final Map<String, ReentrantLock> LOCKS = new ConcurrentHashMap<String, ReentrantLock>();

    /**
     * Locks the file for a refresh of the tokens, against other threads and other processes (ie
     * two applications using the same credentials). The refresh token can be used once only, so
     * whoever refreshes must read the tokens, refresh and write them while holding the lock.
     * The lock is a separate file next to this one ({@code <file>.lock}), since this one is replaced
     * when written.
     *
     * @return				The lock, released when closed.
     * @throws IOException	If the lock can't be taken.
     */
    public Closeable lock() throws IOException {
    	final String key = file.getAbsolutePath();
    	final ReentrantLock local = LOCKS.computeIfAbsent(key, k -> new ReentrantLock());
    	local.lock();
    	if (local.getHoldCount() > 1) {
    		// Already held by this thread: the file lock too
    		return local::unlock;
    	}
    	try {
    		File lockFile = new File(key + ".lock");
    		boolean created = !lockFile.exists();
    		final RandomAccessFile raf = new RandomAccessFile(lockFile, "rw");
    		if (created) restrictToOwner(lockFile);
    		final FileChannel channel = raf.getChannel();
    		final FileLock fileLock = channel.lock();
    		return new Closeable() {
    			private boolean closed;
    			@Override
    			public void close() throws IOException {
    				if (closed) return;
    				closed = true;
    				try {
    					fileLock.release();
    					raf.close();
    				} finally {
    					local.unlock();
    				}
    			}
    		};
    	} catch (IOException | RuntimeException e) {
    		local.unlock();
    		throw e;
    	}
    }
    
}
