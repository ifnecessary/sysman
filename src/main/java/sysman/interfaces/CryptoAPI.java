package sysman.interfaces;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.file.*;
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
        return new SecretKeySpec(keyBytes, "AES");
    }

    default OutboundData encryptFile(InboundData in, Boolean isNet)  {
        // input file path, key  file path
        // generate key
        if(!isNet)
            locEncryptFile(in);

        if(!valEnrypt(in))
           return validationFail();

       OutboundData data= new OutboundData();
       try {
           String targetFile = (String) in.getArguments().getFirst();
           Path input = Paths.get(targetFile);


           SecretKey key = generateKey();
           byte[] keyBytes = key.getEncoded();

           byte[] iv = new byte[IV_LENGTH];
           new SecureRandom().nextBytes(iv);

           Cipher cipher = Cipher.getInstance(ALGORITHM);
           cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
           byte[] ciphertext = cipher.doFinal(Files.readAllBytes(input));


           byte[] result = new byte[IV_LENGTH + ciphertext.length];
           System.arraycopy(iv, 0, result, 0, IV_LENGTH);
           System.arraycopy(ciphertext, 0, result, IV_LENGTH, ciphertext.length);
           String encryptedFileName = targetFile +".enc";

           FileOutputStream fos = new FileOutputStream(targetFile);
           fos.write(result);
           fos.flush();
           fos.close();
           // rename file with .enc format
           File f = new File(targetFile);
           f.renameTo(new File(encryptedFileName));

           String cryptoKeyFilePath = targetFile +  ".key";
           new File(cryptoKeyFilePath);
           Files.write(Paths.get(cryptoKeyFilePath), keyBytes);
           if(!isNet){
               System.out.println("File has been encrypted");
               System.out.println("***Encryption key is stored within same folder as file***");
               System.out.println(encryptedFileName+":::"+cryptoKeyFilePath);
           }
           data.init(true);
           return data;
       }catch (Exception e){
           try {
               data.init(false);
           } catch (IOException ex) {
               throw new RuntimeException(ex);
           }
           if(!isNet) {
            System.out.println("Encryption has been failed");
           }
           return data;
       }
    }

    // bug
    default OutboundData decryptFile(InboundData in,Boolean isNet)  {
        if(!isNet)
            locDecryptFile(in);

        if(!valDecrypt(in))
            return validationFail();
        OutboundData out_data = new OutboundData();

    try {

        final String targetFile = (String) in.getArguments().getFirst();
        final String keyFile = (String) in.getArguments().get(1);
        final Path input = Paths.get(targetFile);
        final Path keyF = Paths.get(keyFile);
        final byte[] keyBytes = Files.readAllBytes(keyF);

        // recovering SecretKey from key bytes
        final SecretKey key = recoverKey(keyBytes);

        final byte[] data = Files.readAllBytes(input);

       final byte[] iv = Arrays.copyOfRange(data, 0, IV_LENGTH);
       final byte[] ciphertext = Arrays.copyOfRange(data, IV_LENGTH, data.length);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH, iv));
        byte[] plaintext = cipher.doFinal(ciphertext);
        // backup if writing decrypted bytes to encrypted file fails
        Path tmp = Files.createTempFile(input.toAbsolutePath().getParent(), "dec-", ".tmp");
        try {
            Files.write(tmp, plaintext);
            out_data.init(true);
            cleanup(keyF, targetFile);
            try {
                Files.move(tmp, input, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
                if(!isNet) {
                    System.out.println("Failed to write decrypted bytes to encrypted file!");
                }
                out_data.init(false);

            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, input, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
        return out_data;
    }
    catch (Exception e) {
        try {
            out_data.init(false);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        if(!isNet)
            System.out.println("Decryption has been failed");

        return out_data;
    }
    }

    private void cleanup(Path key,String targetFile) throws Exception {
        String name=targetFile.substring(0,targetFile.lastIndexOf("."));
        new File(targetFile).renameTo(new File(name));
        Files.deleteIfExists(key);
    }

}
