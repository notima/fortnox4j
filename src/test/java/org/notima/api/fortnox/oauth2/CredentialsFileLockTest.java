package org.notima.api.fortnox.oauth2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.io.Closeable;
import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.Test;
import org.notima.api.fortnox.clients.FortnoxCredentials;

public class CredentialsFileLockTest {

	@Test
	public void lockExcludesOtherThreadsAndIsReentrant() throws Exception {
		File dir = Files.createTempDirectory("cred").toFile();
		final CredentialsFile file = new CredentialsFile(new File(dir, "credentials.json"));
		final AtomicBoolean otherGotIt = new AtomicBoolean();
		final CountDownLatch started = new CountDownLatch(1);
		Thread other;
		try (Closeable outer = file.lock(); Closeable inner = file.lock()) {
			other = new Thread(() -> {
				started.countDown();
				try (Closeable l = file.lock()) {
					otherGotIt.set(true);
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
			});
			other.start();
			started.await();
			Thread.sleep(200);
			assertFalse(otherGotIt.get());
		}
		other.join(5000);
		assertEquals(true, otherGotIt.get());
	}

	@Test
	public void writeReplacesFileWithoutLeavingTemporaryFiles() throws Exception {
		File dir = Files.createTempDirectory("cred").toFile();
		File f = new File(dir, "credentials.json");
		FileCredentialsProvider p = new FileCredentialsProvider("556000-0000", f);
		FortnoxCredentials c = new FortnoxCredentials();
		c.setAccessToken("a");
		c.setRefreshToken("r");
		p.setCredentials(c);
		assertEquals("r", new FileCredentialsProvider("556000-0000", f).getCredentials().getRefreshToken());
		assertEquals(1, dir.listFiles().length);
	}
}
