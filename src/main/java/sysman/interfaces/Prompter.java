package sysman.interfaces;

import sysman.GlobalTypes.InboundData;

import java.util.Scanner;

public interface Prompter {
    default void locScheduleProc(InboundData in){
            Scanner sc = new Scanner(System.in);
            String executable="";
            int runIn=0;
            String timeUnit="min";
            System.out.println("Please provide Required arguments:");
            System.out.println("[!] Path to executable");
            executable=sc.nextLine();
            System.out.println("[!] Execution Time");
            runIn=Integer.parseInt(sc.nextLine());
            System.out.println("[!] Time unit: sec/min/hour. DEFAULT: min ");

            String inputTimeUnity=sc.nextLine();

            if(inputTimeUnity.equalsIgnoreCase("sec") ||
                inputTimeUnity.equalsIgnoreCase("min") ||
                inputTimeUnity.equalsIgnoreCase("hour"))
                timeUnit=inputTimeUnity;

            System.out.println("[*] Arguments has been dispatched!");

            in.addArgument(executable);
            in.addArgument(runIn);
            in.addArgument(timeUnit.toUpperCase());
    }

    default void locFileOperations(InboundData in){
        Scanner sc = new Scanner(System.in);
        String fileName="";
        System.out.println("Please provide Required arguments:");
        System.out.println("[!] File name:");
        fileName=sc.nextLine();
        in.addArgument(fileName);
    }
    default  void locCreateProcess(InboundData in){
        Scanner sc = new Scanner(System.in);
        String fileName="";
        System.out.println("Please provide Required arguments:");
        System.out.println("[!] Executable name:");
        fileName=sc.nextLine();
        in.addArgument(fileName);
    }
    default void locTerminateProcess(InboundData in){
        Scanner sc = new Scanner(System.in);
        String pid="";
        System.out.println("Please provide Required arguments:");
        System.out.println("[!] Process id:");
        pid=sc.nextLine();
        in.addArgument(pid);
    }

    default void locEncryptFile(InboundData in){
        Scanner sc = new Scanner(System.in);
        String fileName="";
        System.out.println("Please provide Required arguments:");
        System.out.println("[!] Target file path:");
        fileName=sc.nextLine();
        in.addArgument(fileName);
    }
    default void locDecryptFile(InboundData in){
        Scanner sc = new Scanner(System.in);
        String filePath="";
        String keyPath="";
        System.out.println("Please provide Required arguments:");
        System.out.println("[!] Encrypted File path:");
        filePath=sc.nextLine();
        System.out.println("[!] Crypto key path: ");
        keyPath=sc.nextLine();
        in.addArgument(filePath);
        in.addArgument(keyPath);
    }
    default void locInjectProcess(InboundData in){
        Scanner sc = new Scanner(System.in);
        String pid="";
        String toInject="";
        System.out.println("Please provide Required arguments:");
        System.out.println("[!] Process id:");
        pid=sc.nextLine();
        in.addArgument(pid);
        System.out.println("Shellcode OR Dll path:");
        toInject=sc.nextLine();
        in.addArgument(toInject);
    }
}
