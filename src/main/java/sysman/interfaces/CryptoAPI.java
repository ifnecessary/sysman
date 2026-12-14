package sysman.interfaces;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.Arrays;

import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;

public interface CryptoAPI extends APIConfig {
     final String ALGORITHM = "AES/GCM/NoPadding";
     final int IV_LENGTH = 12;
     final int TAG_LENGTH = 128;

    private SecretKey generateKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256);
        return keyGen.generateKey();
    }
    private SecretKey recoverKey(byte[] keyBytes){


    }
    default OutboundData encryptFile(InboundData in, Boolean isNet) throws Exception {
        // input file path, key  file path
        // generate key
        if(!isNet)
            locEncryptFile(in);

        if(!valEnrypt(in))
           return validationFail();

       String targetFile=(String) in.getArguments().getFirst();
       Path input = Paths.get(targetFile);

       SecretKey key= generateKey();
       byte[]  keyBytes= key.getEncoded();

       byte[] iv = new byte[IV_LENGTH];
       new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
        byte[] ciphertext = cipher.doFinal(Files.readAllBytes(input));


        byte[] result = new byte[IV_LENGTH + ciphertext.length];
        System.arraycopy(iv, 0, result, 0, IV_LENGTH);
        System.arraycopy(ciphertext, 0, result, IV_LENGTH, ciphertext.length);
        long currentTime=System.currentTimeMillis();
        String encryptedFilePath=targetFile+"_"+currentTime+".enc";
        Files.write(Paths.get(encryptedFilePath), result);
        String cryptoKeyFilePath=targetFile+"_"+currentTime+".key";
        new File(cryptoKeyFilePath);
        Files.write(Paths.get(cryptoKeyFilePath), keyBytes);
        OutboundData out = new OutboundData();
        return out;
    }

    default OutboundData decryptFile(InboundData in,Boolean isNet) throws Exception {
        // Path input, Path output, SecretKey key
        if(!isNet)
            locDecryptFile(in);

        if(!valDecrypt(in))
            return validationFail();

        String targetFile=(String) in.getArguments().getFirst();
        String keyFile=(String) in.getArguments().get(1);
        Path input = Paths.get(targetFile);

        byte[] keyBytes=Files.readAllBytes(Paths.get(keyFile));

        // recovering SecretKey from key bytes
        SecretKey key= new SecretKeySpec(keyBytes, ALGORITHM);

        byte[] data = Files.readAllBytes(input);

        byte[] iv = Arrays.copyOfRange(data, 0, IV_LENGTH);
        byte[] ciphertext = Arrays.copyOfRange(data, IV_LENGTH, data.length);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
        byte[] plaintext = cipher.doFinal(ciphertext);

        Files.write(output, plaintext);
    }

}
