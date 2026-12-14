package sysman.interfaces;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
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
        return new SecretKeySpec(keyBytes, ALGORITHM);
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

       FileWriter fw = new FileWriter(targetFile);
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
        String encryptedFileName=targetFile+"_"+currentTime+".enc";
        // rename file with .enc format
        File f=new File(targetFile);
        f.renameTo(new File(encryptedFileName));

        // overwrite with encrypted bytes
       FileOutputStream fos= new FileOutputStream(encryptedFileName);
       fos.write(result,0,result.length);
       fos.flush();
       fos.close();

        String cryptoKeyFilePath=targetFile+"_"+currentTime+".key";
        new File(cryptoKeyFilePath);
        Files.write(Paths.get(cryptoKeyFilePath), keyBytes);
        OutboundData out = new OutboundData();
        out.init(true);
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

        final Path keyF = Paths.get(keyFile);
        byte[] keyBytes=Files.readAllBytes(keyF);

        // recovering SecretKey from key bytes
       SecretKey key= recoverKey(keyBytes);

        byte[] data = Files.readAllBytes(input);

        byte[] iv = Arrays.copyOfRange(data, 0, IV_LENGTH);
        byte[] ciphertext = Arrays.copyOfRange(data, IV_LENGTH, data.length);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
        byte[] plaintext = cipher.doFinal(ciphertext);

        FileOutputStream fos= new FileOutputStream(targetFile);
        fos.write(plaintext,0,plaintext.length);
        fos.flush();
        fos.close();
        cleanup(keyF,targetFile);
        OutboundData data= new OutboundData();
        data.init(true);
        return  data;
    }

    private void cleanup(Path key,String targetFile) throws Exception {
        String name=targetFile.substring(targetFile.lastIndexOf("_"));
        File f=new File(targetFile);
        f.renameTo(new File(name));
        Files.deleteIfExists(key);
    }

}
