import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.robolectric.internal.dependency.MavenDependencyResolver;
import org.robolectric.pluginapi.Sdk;
import org.robolectric.plugins.DefaultSdkProvider;

class PrepareRobolectricSdks {
    public static void main(String[] args) throws Exception {
        Path directory = Files.createDirectories(Path.of(args[0]));
        var resolver = new MavenDependencyResolver() {
            @Override
            protected ExecutorService createExecutorService() {
                return Executors.newFixedThreadPool(2, Thread.ofPlatform().daemon().factory());
            }
        };
        for (Sdk sdk : new DefaultSdkProvider(resolver).getSdks()) {
            if (sdk.isSupported()) {
                Path jar = sdk.getJarPath();
                Files.copy(jar, directory.resolve(jar.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}
