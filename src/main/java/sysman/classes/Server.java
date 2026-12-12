package sysman.classes;


import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;
import sysman.abstracts.Protocol;

import java.io.ObjectInputStream;
import java.net.*;

import java.io.IOException;


public class Server extends Protocol {
   private boolean debug=true;
    private boolean quit = false;
    private ServerSocket serverSocket;
    private Socket connection;
    public Server(String ip, int port) {
        registerApis();
        try {
            serverSocket = new ServerSocket();
            configure(ip,port);
            if(debug) {
                System.out.println("[*] Service has been started!");
                System.out.println("[*] Waiting for connection...");
            }
            connEstab();
            if(debug) {
                System.out.println("[*] Connection has been established!");
                System.out.println("[*] Waiting for request code...");
            }
            run();
            closeConnection();
        } catch (IOException e) {
            System.err.println("[*] IO Exception!");
            try {
                closeConnection();
            }catch (IOException e1) {
                System.exit(1);
            }
        }
    }

    private void configure(String ip,int port) throws IOException {
        SocketAddress sockAddr= new InetSocketAddress(ip,port);
        serverSocket.bind(sockAddr);
        serverSocket.setReuseAddress(true);
        serverSocket.setReceiveBufferSize(1024);
    }

    private void connEstab() throws IOException {
        // deliberately accepts only one connection
        connection=serverSocket.accept();
        connection.setTcpNoDelay(true);
        connection.setKeepAlive(true);
    }

    private InboundData read() throws IOException {
          try {
              // only accepts object instance of InboundData class
             return (InboundData)(new ObjectInputStream(connection.getInputStream()).readObject());

          }catch (Exception e) {
            throw new IOException();
          }
    }
    // code-->bytecode(instruction for runtime engine)
    
    // main server loop
    private void run() throws IOException {
        int counter=1;
        while(!quit){
                InboundData in=read();
                if(in.getCode()==0)
                    break;
                if(debug)
                    System.out.println("["+(counter++)+"] User has requested execution of "+in.getCode());
                OutboundData out=build(in,true);
                out.send(connection);
        }
    }

    private  void closeConnection() throws IOException {
        connection.close();
        serverSocket.close();
        if(debug)
         System.out.println("[*] Connection closed!");
    }

}

