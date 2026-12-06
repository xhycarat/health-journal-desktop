package com.example.server;

import java.io.*;
import java.net.Socket;
import java.sql.SQLException;

public class TCPServer extends Thread {
    private InputStream inFromClient;
    private OutputStream outToClient;
    private final Socket socket;
    private DataInputStream in;
    private DataOutputStream out;
    private ObjectOutputStream writer;
    public TCPServer(Socket socket) {
        this.socket = socket;
    }
    public void run() {
        try (Socket connection = socket; SQLiteServer sql = new SQLiteServer()) {
            inFromClient = socket.getInputStream();
            outToClient = socket.getOutputStream();
            in = new DataInputStream(inFromClient);
            out = new DataOutputStream(outToClient);
            // The Java serialization header is part of the original protocol.
            // Subsequent requests from the client consist of UTF strings only.
            new ObjectInputStream(inFromClient);
            writer = new ObjectOutputStream(outToClient);
            while(true) {
                String str = getMessage();
                if (str.equals("exit")) {
                    return;
                }
                if (!str.equals("registerRequest") && !str.equals("loginRequest") && sql.username == null) {
                    return;
                }
                if ((str.equals("searchPersonRequest") || str.equals("deletePersonRequest")
                        || str.equals("searchPersonInformationRequest")) && !"admin".equals(sql.username)) {
                    return;
                }
                sql.init();
                if (str.equals("registerRequest")) {
                    String username = getMessage();
                    String password = getMessage();
                    String result = sql.solveRegister(username, password);
                    sendMessage(result);
                }
                if(str.equals("loginRequest")) {
                    String username = getMessage();
                    String password = getMessage();
                    String result = sql.solveLogin(username, password);
                    sendMessage(result);
                }
                if (str.equals("deleteRequest"))
                {
                    String date = getMessage();
                    sql.solveDelete(date);
                }
                if (str.equals("searchRequest")) {
                    String startYear = getMessage();
                    String startMonth = getMessage();
                    String startDate = getMessage();
                    String endYear = getMessage();
                    String endMonth = getMessage();
                    String endDate = getMessage();
                    Object result = sql.solveSearch(startYear, startMonth, startDate, endYear, endMonth, endDate);
                    sendObject(result);
                }
                if (str.equals("enterRequest")) {
                    String year = getMessage();
                    String month = getMessage();
                    String date = getMessage();
                    String height = getMessage(); if (height.equals("")) height = "0";
                    String weight = getMessage(); if (weight.equals("")) weight = "0";
                    String sleep = getMessage(); if (sleep.equals("")) sleep = "0";
                    String step = getMessage(); if (step.equals("")) step = "0";
                    String result = sql.solveInsert(year, month, date, height, step, sleep, weight);
                    sendMessage(result);
                }
                if (str.equals("changeRequest")) {
                    String Date = getMessage();
                    String height = getMessage(); if (height.equals("")) height = "0";
                    String weight = getMessage(); if (weight.equals("")) weight = "0";
                    String sleep = getMessage(); if (sleep.equals("")) sleep = "0";
                    String step = getMessage(); if (step.equals("")) step = "0";
                    String result = sql.solveChange(Date, height, step, sleep, weight);
                    sendMessage(result);
                }
                if (str.equals("heightAverageRequest"))
                {
                    String year = getMessage();
                    Object result = sql.solveHeightAverage(year);
                    sendObject(result);
                }
                if (str.equals("weightAverageRequest"))
                {
                    String year = getMessage();
                    Object result = sql.solveWeightAverage(year);
                    sendObject(result);
                }
                if (str.equals("sleepAverageRequest"))
                {
                    String year = getMessage();
                    Object result = sql.solveSleepAverage(year);
                    sendObject(result);
                }
                if (str.equals("stepAverageRequest"))
                {
                    String year = getMessage();
                    Object result = sql.solveStepAverage(year);
                    sendObject(result);
                }
                if (str.equals("BMIAverageRequest"))
                {
                    String year = getMessage();
                    Object result = sql.solveBMIAverage(year);
                    sendObject(result);
                }
                if (str.equals("ReportRequest"))
                {
                    String year = getMessage();
                    Object result = sql.solveReport(year);
                    sendObject(result);
                }
                if (str.equals("StepMonthRequest"))
                {
                    String year = getMessage();
                    String month = getMessage();
                    Object result = sql.solveStepMonth(year,month);
                    sendObject(result);
                }
                if (str.equals("WeightMonthRequest"))
                {
                    String year = getMessage();
                    String month = getMessage();
                    Object result = sql.solveWeightMonth(year,month);
                    sendObject(result);
                }
                if (str.equals("BMIMonthRequest"))
                {
                    String year = getMessage();
                    String month = getMessage();
                    Object result = sql.solveBMIMonth(year,month);
                    sendObject(result);
                }
                if (str.equals("SleepMonthRequest"))
                {
                    String year = getMessage();
                    String month = getMessage();
                    Object result = sql.solveSleepMonth(year,month);
                    sendObject(result);
                }
                if (str.equals("HeightMonthRequest"))
                {
                    String year = getMessage();
                    String month = getMessage();
                    Object result = sql.solveHeightMonth(year,month);
                    sendObject(result);
                }
                if (str.equals("searchPersonRequest"))
                {
                    Object result = sql.solveSearchPerson();
                    sendObject(result);
                }
                if (str.equals("deletePersonRequest"))
                {
                    String person = getMessage();
                    sql.solveDeletePerson(person);
                }
                if (str.equals("searchPersonInformationRequest"))
                {
                    String person = getMessage();
                    String startYear = getMessage();
                    String startMonth = getMessage();
                    String startDate = getMessage();
                    String endYear = getMessage();
                    String endMonth = getMessage();
                    String endDate = getMessage();
                    Object result = sql.solveSearchPersonInformation(person,startYear,startMonth,startDate,endYear,endMonth,endDate);
                    sendObject(result);
                }
            }
        } catch (EOFException | java.net.SocketException e) {
            // The client closed the connection.
        } catch (IOException | SQLException e) {
            e.printStackTrace();
        }
    }
    public void sendObject(Object object) throws IOException {
        writer.writeObject(object);
        writer.flush();
    }
    public void sendMessage(String message) throws IOException {
        out.writeUTF(message);
        out.flush();
    }
    public String getMessage() throws IOException {
        return in.readUTF();
    }
}
