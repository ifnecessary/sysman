package sysman.interfaces;

import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;


public interface FileAPI extends APIConfig {
    default OutboundData createFile(InboundData in, boolean isNet){
        if(!isNet)
            locFileOperations(in);
        if(!valFileOperations(in))
            return validationFail();
        String fname=in.getArguments().getFirst().toString();
        File file = new File(fname);
        try {
            int status=file.exists()?1:0;
            if(status==1)
                throw new IOException("File "+fname+" already exists");
            if(!file.createNewFile())
                throw new IOException("Failed to create file "+fname);
            if(isNet){
                OutboundData d= new OutboundData();
                d.init(1);
                return d;
            }
            System.out.println("File "+fname+" created");
            return new OutboundData();
        } catch (IOException e) {
            String msg=e.getMessage();
            if(isNet){
                OutboundData data=new OutboundData();
                try {
                    data.init(msg);
                }catch (IOException ignored){}
                return data;
            }
            System.out.println(msg);
            return new OutboundData();
        }

    }

    default OutboundData readFile(InboundData in,boolean isNet){
        if(!isNet)
            locFileOperations(in);
        if(!valFileOperations(in))
            return validationFail();
        String path=in.getArguments().getFirst().toString();
        Path p= Paths.get(path);
        try {
           if(isNet){
              byte[] content=  Files.readAllBytes(p);
             OutboundData data= new OutboundData();
             data.init(content);
             return data;
           }else{
               List<String>contentLines= Files.readAllLines(p);
               System.out.println(path+":");
               for(String line:contentLines){
                   System.out.println(line);
               }
               return new OutboundData();
           }
        } catch (IOException e) {
            if(!isNet){
                System.out.println("Failed to read file "+path);
                return null;
            }
            // by default negative
            return new OutboundData();
        }

    }

    default OutboundData getFileHash(InboundData in,boolean isNet){
       // read from config file the hash algorithm
        if(!isNet)
            locFileOperations(in);
        if(!valFileOperations(in))
            return  validationFail();
        String path=in.getArguments().getFirst().toString();
        String hashAlgo="SHA-256";
        try {
            MessageDigest digest=MessageDigest.getInstance(hashAlgo);
            Path p= Paths.get(path);
            byte[] fileContent= Files.readAllBytes(p);
            digest.update(fileContent);
            byte[] hashed=digest.digest();
            String hashedHex=HexFormat.of().formatHex(hashed);
            OutboundData data=new OutboundData();
            if(isNet){
                data.init(hashedHex.getBytes(StandardCharsets.UTF_8));
            return data;
        }
       else{
            System.out.println(p+":"+hashedHex);
        }
        }catch(NoSuchAlgorithmException |  IOException exception){
            if(!isNet){
                if(NoSuchAlgorithmException.class.equals(exception.getClass())){
                    System.out.println("Failed to hash file "+path);
                    System.out.println("Hash algorithm "+hashAlgo+" does not exist");
                }else{
                    System.out.println("Failed to read file "+path);
                }
                return null;
            }
        }
        return new  OutboundData();
    }

}
