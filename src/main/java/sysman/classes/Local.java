package sysman.classes;

import sysman.GlobalTypes.InboundData;
import sysman.abstracts.Backend;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Scanner;

public class Local extends Backend {
    private void instruction() {

    }

    private void bye() {
        System.out.println("Tschus!");
        System.exit(0);
    }

    private void banner() {
        dumpDocs();
    }

    private void error() {
        System.out.println("API code is required!");
    }

    public Local() {
        HashMap<String,String> map = new HashMap<>();
        
        instruction();
        while (true) {
            banner();
            Scanner sc = new Scanner(System.in);
            int code=0;
            try {
                code=  Integer.parseInt(sc.nextLine());

            }catch (Exception e){
                System.out.println("Invalid input!");
                continue;
            }
            if (code == 0)
                bye();
            else {
                InboundData data = new InboundData();
                data.setCode(code);
                if (execute(data, false).isFailed())
                    error();

            }

        }
    }
}

