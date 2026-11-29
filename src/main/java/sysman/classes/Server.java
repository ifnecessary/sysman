package sysman.classes;


import sysman.interfaces.ProtocolProcedure;

import java.net.*;
import java.io.InputStreamReader;
import java.io.BufferedReader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;


public class Server extends Protocol implements ProtocolProcedure {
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
        connection=serverSocket.accept();
        connection.setTcpNoDelay(true);
        connection.setKeepAlive(true);
    }

    private String read() throws IOException {
          return  new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)).readLine();

    }


    private void write(){

    }

    private void run(){
        while(!quit){
            try {
                String request=read();
                decaps();
                write();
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

