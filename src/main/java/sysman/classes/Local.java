package sysman.classes;

import sysman.GlobalTypes.InboundData;
import sysman.abstracts.Backend;

import java.io.IOException;
import java.nio.ByteBuffer;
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
        instruction();
        while (true) {
            banner();
            Scanner sc = new Scanner(System.in);
            int code = sc.nextInt();
            if (code == 0)
                bye();
            else {
                InboundData data = new InboundData();
                data.setCode(code);
                if (execute(data, false).failed())
                    error();

            }

        }
    }
}

