package com.example.demo;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

public class Connect implements AutoCloseable {
    private final Socket socket;
    private final DataInputStream in;
    private final DataOutputStream out;
    private final ObjectInputStream inObject;
    private final ObjectOutputStream outObject;

    public Connect() throws IOException {
        socket = new Socket();
        try {
            socket.connect(new InetSocketAddress("127.0.0.1", Integer.getInteger("health.port", 1234)), 2000);
            socket.setSoTimeout(5000);
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
            outObject = new ObjectOutputStream(out);
            outObject.flush();
            inObject = new ObjectInputStream(in);
            socket.setSoTimeout(0);
        } catch (IOException error) {
            socket.close();
            throw error;
        }
    }

    public void sendMessage(String message) throws IOException {
        out.writeUTF(message);
        out.flush();
    }

    public String getMessage() throws IOException {
        return in.readUTF();
    }

    public void sendObject(Object object) throws IOException {
        outObject.writeObject(object);
        outObject.flush();
    }

    public Object getObject() throws IOException, ClassNotFoundException {
        return inObject.readObject();
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
