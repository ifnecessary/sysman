package sysman;

import sysman.classes.Local;
import sysman.classes.Server;

public class Main {
    public static void main(String[] args) {
        // program supports both networking and local mode
        System.getProperty("java.library.path");
        System.out.println();
        if(args.length>=1){
            String mode=args[0];
            if(mode.equals("net")) {
                //  read frrom json
                new Server("0.0.0.0", 4444);
            }else{
                new Local();
            }
        }else {
            new Local();
        }

    }
}