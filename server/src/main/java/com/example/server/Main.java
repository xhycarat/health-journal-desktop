package com.example.server;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

public class Main {
    public static void main(String[] args) throws IOException {
        int port = Integer.getInteger("health.port", 1234);
        try (ServerSocket server = new ServerSocket(port, 50, InetAddress.getByName("127.0.0.1"))) {
            System.out.println("健康记录服务已启动，监听 127.0.0.1:" + server.getLocalPort());
            while (true) {
                new TCPServer(server.accept()).start();
            }
        }
    }
}
