import java.nio.file.*;
import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.security.interfaces.*;
import java.util.Base64;
import java.math.BigInteger;

public class Setup {
    static String encode(byte[] b) { return Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
    static String random() {
        byte[] b = new byte[32];
        new SecureRandom().nextBytes(b);
        return encode(b);
    }
    static void put(byte[] out, int pos, BigInteger n) {
        byte[] b = n.toByteArray();
        int len = Math.min(32,b.length);
        System.arraycopy(b,b.length-len,out,pos+32-len,len);
    }
    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !args[0].matches("[a-zA-Z0-9._+-]+@[a-zA-Z0-9.-]+[.][a-zA-Z]+")) {
            System.out.println("Usage: java tools/Setup.java your@email.example");
            return;
        }
        var gen = KeyPairGenerator.getInstance("EC");
        gen.initialize(new ECGenParameterSpec("secp256r1"));
        var pair = gen.generateKeyPair();
        var point = ((ECPublicKey)pair.getPublic()).getW();
        byte[] pub = new byte[65], priv = new byte[32];
        pub[0] = 4;
        put(pub,1,point.getAffineX());
        put(pub,33,point.getAffineY());
        put(priv,0,((ECPrivateKey)pair.getPrivate()).getS());
        Files.writeString(Path.of(".env"), "PUSH_PUBLIC="+encode(pub)+"\nPUSH_PRIVATE="+encode(priv)
            +"\nPUSH_SUBJECT=mailto:"+args[0]+"\nCRON_SECRET="+random()+"\nLOCAL_DB_PASSWORD="+random()+"\n",
            StandardOpenOption.CREATE_NEW);
        System.out.println("Created .env - keep private. Do not commit.");
    }
}
