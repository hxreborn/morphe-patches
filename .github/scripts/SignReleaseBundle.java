import app.morphe.patcher.patch.PatchBundleSignature;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

class SignReleaseBundle {
    public static void main(String[] args) throws Exception {
        File bundle = new File(args[0]);
        Path publicKey = Path.of(args[1]);
        String privateKey = System.getenv("MORPHE_SIGNING_KEY");
        if (privateKey == null || privateKey.isBlank()) {
            throw new IllegalStateException("Missing bundle signing key");
        }
        PatchBundleSignature signer = PatchBundleSignature.INSTANCE;
        String signedBy = signer.sign(bundle, privateKey);
        if (!signedBy.equals(signer.verify(bundle))
                || (Files.exists(publicKey) && !signedBy.equals(Files.readString(publicKey).trim()))) {
            throw new IllegalStateException("Bundle signer differs from expected public key");
        }
    }
}
