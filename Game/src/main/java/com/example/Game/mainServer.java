package com.example.Game;

import com.google.gson.Gson;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public class mainServer extends Application {
    private static final int PORT = 12345;
    private static Set<PrintWriter> clientWriters = new HashSet<>();
    private static Set<String> clientNames = new HashSet<>();
    private static Set<String> activeClients = new HashSet<>();
    private static ArrayList<String> names = new ArrayList<>();
    private static int maxClients;
    private static int currentClients = 0;
    private static boolean unknown = true;
    private static boolean isRunning = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Диалоговое окно для ввода максимального количества клиентов
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Chat Server");
        dialog.setHeaderText("Введите максимальное количество клиентов:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                maxClients = Integer.parseInt(result.get());
                if (maxClients <= 0 || maxClients > 4) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                showAlert("Некорректный ввод! Программа завершена.");
                return; // Завершаем выполнение программы при некорректном вводе
            }

            System.out.println("Chat server started with a maximum of " + maxClients + " clients...");
            startServer();
        }
    }

    private void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                if (currentClients < maxClients) {
                    new ClientHandler(socket, in.readLine()).start();
                } else {
                    //BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    //in.mark(1024);
                    String name = in.readLine();
                    if(name.contains("I'm an android")){
                        System.out.println("Новый наблюдатель");
                        //in.reset();
                        System.out.println("Я очень хочу посмотреть ");
                        new ClientHandler(socket, name).start();
                    } else {
                        System.out.println("Максимальное количество клиентов достигнуто. Отклонение подключения.");
                        socket.close(); // Закрываем сокет, если лимит достигнут
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private String clientName;

        Gson json = new Gson();

        public ClientHandler(Socket socket, String clientName) {
            this.socket = socket;
            this.clientName = clientName;
        }

        public void run() {
            try {
                System.out.println("Я тут");
                setupStreams();
                System.out.println("Я все еще тут");
                getClientName();
                broadcastMessage(clientName + " присоединился к чату.");
                handleClientMessages();
            } catch (IOException e) {
                System.err.println("Ошибка при обработке клиента: " + e.getMessage());
            } finally {
                cleanup();
            }
        }

        private void setupStreams() throws IOException {
            out = new PrintWriter(socket.getOutputStream(), true);
        }

        private void getClientName() throws IOException {
            //BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            while (true) {
                //out.println("Введите ваше имя:");
                //System.out.println("Живой");
                //if (in.readLine() == null){
                //    System.out.println("Без имени, без отчества, а значит без судьбы");
                //}
                //clientName = in.readLine();
                System.out.println("Меня зовут: " + clientName);
                if(!clientName.contains("I'm an android")) {
                        if (clientName == null || clientName.trim().isEmpty()) {
                            continue; // Игнорируем пустые имена
                        }
                        synchronized (clientNames) {
                            if (!clientNames.contains(clientName)) {
                                clientNames.add(clientName);
                                clientWriters.add(out);
                                names.add(clientName);
                                currentClients++;
                                out.println("Приятно познакомиться");
                                break; // Имя уникально, выходим из цикла
                            } else {
                                out.println("Имя уже занято. Пожалуйста, введите другое имя:");
                                clientName += "s";
                                cleanup();
                                break;
                            }
                        }
                } else {
                    System.out.println("Ку-ку");
                    out.println("Приятно познакомиться");
                    break;
                }
            }
        }

        private void handleClientMessages() throws IOException {

            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String message;

            while ((message = in.readLine()) != null) {
                System.out.println("Получил " + message);
                    if(unknown && (currentClients == maxClients)){
                        broadcastMessage(json.toJson(new ActionMsg(ActionType.ClientsCount, Integer.toString(currentClients))));
                        names.forEach(name -> {broadcastMessage(json.toJson(new ActionMsg(ActionType.NewClientName, name)));});
                        unknown = false;
                        System.out.println("Игроки разосланы");
                    }
                    else if (!unknown || clientName.contains("I'm an android")) {
                        //message = in.readLine();
                        ActionMsg msg = json.fromJson(message, ActionMsg.class);
                        System.out.println("Обрабатываю " + msg);
                        switch (msg.getType()) {
                            case Ready -> {
                                System.out.println("Получил сообщение о готовности");
                                activeClients.add(msg.getMy_name());
                                broadcastMessage(message);
                                if (activeClients.equals(clientNames)) {
                                    isRunning = true;
                                    broadcastMessage(json.toJson(new ActionMsg(ActionType.Run, "")));
                                }
                            }
                            case Shoot -> {
                                System.out.println("Получил сообщение о выстреле");
                                broadcastMessage(message);
                            }
                            case Stop -> {
                                System.out.println("Получил сообщение о паузе");
                                activeClients.remove(msg.getMy_name());
                                broadcastMessage(message);
                            }
                            case Hit -> {
                                System.out.println("Получил сообщение о наличии попадания");
                                broadcastMessage(message);
                            }
                            case End -> {
                                if(isRunning) {
                                    isRunning = false;
                                    System.out.println("Получил сообщение о наличии победителя");
                                    activeClients.clear();
                                    broadcastMessage(message);
                                    String str = String.format("SELECT * FROM MyEntity WHERE name='%s'", msg.getMy_name());
                                    MyEntity entity = HibernateSessionFactoryUtil.getSessionFactory().openSession()
                                            .createNativeQuery(str, MyEntity.class).uniqueResult();
                                    //System.out.println(entity.toString());
                                    if (entity == null) {
                                        Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession();
                                        Transaction tr1 = session.beginTransaction();;
                                        entity = new MyEntity(msg.getMy_name(), 1);
                                        session.save(entity);
                                        tr1.commit();
                                        session.close();
                                    } else {
                                        Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession();
                                        Transaction tr1 = session.beginTransaction();;
                                        entity.setValue(entity.getValue() + 1);
                                        session.update(entity);
                                        tr1.commit();
                                        session.close();
                                    }
                                }
                            }
                            case Again -> {
                                System.out.println("Получено сообщение о новой игре");
                                activeClients.add(msg.getMy_name());
                                if (activeClients.equals(clientNames)) {
                                    broadcastMessage(message);
                                    activeClients.clear();
                                }
                            }
                            case ViewDatabase -> {
                                List<MyEntity> items = (List<MyEntity>) HibernateSessionFactoryUtil.getSessionFactory().openSession()
                                        .createNativeQuery("SELECT * FROM MyEntity ORDER BY value DESC", MyEntity.class).list();
                                SendPersonalMessage(json.toJson(new ActionMsg(ActionType.ViewDatabase, clientName, items.size())));
                                for (MyEntity item : items) {
                                    SendPersonalMessage(json.toJson(new ActionMsg(ActionType.NewRecord, item.getName(), item.getValue())));
                                }
                            }
                        }
                    }
                    //broadcastMessage(clientName + ": " + message);
            }
        }

        private void broadcastMessage(String message) {
            System.out.println(message); // Выводим сообщение на сервере
            synchronized (clientWriters) {
                for (PrintWriter writer : clientWriters) {
                    writer.println(message); // Рассылаем сообщение всем клиентам
                }
            }
        }

        private void SendPersonalMessage(String message) {
            System.out.println(message);
            synchronized (out) {
                out.println(message); //Отправляем сообщение
            }
        }

        private void cleanup() {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Ошибка при закрытии соединения: " + e.getMessage());
            }
            synchronized (clientNames) {
                clientNames.remove(clientName);
            }
            synchronized (clientWriters) {
                clientWriters.remove(out);
            }
            broadcastMessage(clientName + " покинул чат.");
        }
    }
}

