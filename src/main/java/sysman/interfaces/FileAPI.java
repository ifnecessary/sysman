package sysman.interfaces;

import sysman.Types.OutboundData;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

// creting readaing encrypting decrypting
public interface FileAPI {

    default OutboundData createFile(boolean isNet,String fileName,String path){
        String fname= path.isEmpty() ? fileName:path+"/"+fileName;
        File file = new File(fname);
        int status=file.exists()?1:0;
        if(isNet){

            OutboundData data=new OutboundData();
            if(status==0)
                return data;

            return data;
        }
        String msg=status==1?"File "+fname+" has been created!":"Failed to create file "+fname;
        System.out.println(msg);
        return null;
    }

    default OutboundData readFile(boolean isNet, String path){
        Path p= Paths.get(path);
        try {
           if(isNet){
              byte[] content=  Files.readAllBytes(p);
             OutboundData data= new OutboundData();
             data.init(content.length, content);
             return data;
           }else{
               List<String>contentLines= Files.readAllLines(p);
               System.out.println(path+":");
               for(String line:contentLines){
                   System.out.println(line);
               }
               return null;
           }
        } catch (IOException e) {
            if(!isNet){
                System.out.println("Failed to read file "+path);
                return null;
            }
            OutboundData data= new OutboundData();
            data.negative();
            return data;
        }

    }

}
