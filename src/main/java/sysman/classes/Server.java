package sysman.classes;


import sysman.interfaces.Protocol;

import java.io.ObjectInputStream;
import java.net.*;

import java.io.IOException;


public class Server implements Protocol {
    private boolean quit = false;
    private ServerSocket serverSocket;
    private Socket connection;
    public Server(String ip, int port) {
        try {
            serverSocket = new ServerSocket();
            configure(ip,port);
            connEstab();

        } catch (IOException e) {
            throw new RuntimeException(e);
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

    private InData read() throws IOException {
          try {
              InData d = (InData)(new ObjectInputStream(connection.getInputStream()).readObject());
              return d;
          }catch (ClassNotFoundException e) {
              e.getException().printStackTrace();
              System.exit(1);
          }
          return null;
    }


    // main server loop
    private void run(){
        while(!quit){
            try {
                InData in=read();
                OutData out=build(in);
                out.send(connection);

            } catch (IOException e) {
                quit = true;
            }
        }
    }

    private  void closeConnection() throws IOException {
        connection.close();
        serverSocket.close();
    }

}

