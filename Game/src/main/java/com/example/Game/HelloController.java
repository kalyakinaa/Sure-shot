package com.example.Game;

import com.google.gson.Gson;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

//import javax.persistence.Table;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.*;

public class HelloController {

//    @FXML
//    private TextArea textArea;
//    @FXML
//    private TextField textField;

    @FXML
    Pane pane1;
    @FXML
    Pane pane2;
    @FXML
    Circle target1;
    @FXML
    Circle target2;
    @FXML
    Line bound;
    @FXML
    Line line1;
    @FXML
    Line line2;
    @FXML
    Button loadButton;
    @FXML
    Button readyButton;
    @FXML
    Button play_button;
    @FXML
    Button shotButton;
    @FXML
    Button againButton;
    @FXML
    TableView<MyEntity> table;
    @FXML
    TableColumn<MyEntity, String> name;
    @FXML
    TableColumn<MyEntity, Integer> win;

    boolean run = false;
    boolean play = false;
    int time = 0;
    int num = 0;
    int num2 = 0;
    int n = 0;



    BufferedReader in;
    private PrintWriter out;
    private Socket socket;
    private String clientName;
    private Map<String, Player> players;

    private Gson json = new Gson();
    private boolean isRunning = false;
    private boolean isTableOpened = false;
    private Thread th = null;


    private ObservableList<MyEntity> listOfWinners = FXCollections.observableArrayList();


    @FXML
    public void initialize() {
        try {
            connectToServer();
            getClientName();
            name.setCellValueFactory(new PropertyValueFactory<>("name"));
            win.setCellValueFactory(new PropertyValueFactory<>("value"));
            //textField.setOnAction(e -> sendMessage());
        } catch (IOException e) {
            showAlert("Ошибка подключения к серверу: " + e.getMessage());
        }
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", 12345);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            new Thread(() -> {
                String message;
                try {
                    while ((message = in.readLine()) != null) {
                        //appendMessage(message);

                        if ((message.contains("Имя уже занято. Пожалуйста, введите другое имя:"))
                                || (message.contains("Приятно познакомиться"))
                                || (message.contains(" присоединился к чату."))
                                || (message.contains("Ошибка при обработке клиента:"))
                                || (message.contains(" покинул чат."))) {
                            System.out.println(message);
                        } else {
                            System.out.println('\n' + message);
                            ActionMsg msg = json.fromJson(message, ActionMsg.class);
                            switch (msg.getType()) {
                                case ClientsCount -> {
                                    System.out.println("Получено сообщение о количестве клиентов");
                                    num = Integer.parseInt(msg.getMy_name());
                                    players = new HashMap<>();
                                }
                                case NewClientName -> {
                                    if (num > 0) {
                                        System.out.println("Получено сообщение о новом клиенте");
                                        n = 0;
                                        if(msg.getMy_name().contains(clientName)){
                                            players.put(msg.getMy_name(), new MyPlayer(msg.getMy_name(), 0,
                                                    pane2.getHeight() / 4 * players.size()));
                                        } else {
                                            players.put(msg.getMy_name(), new Player(msg.getMy_name(), 0,
                                                    pane2.getHeight() / 4 * players.size()));
                                        }
                                        players.forEach((name, player) -> {
                                            player.setY(pane1.getHeight() / players.size() / 2 + n * pane1.getHeight()
                                                    / players.size() + 15);
                                            n++;
                                        });
                                        num--;
                                    }
                                    if (num == 0){
                                        System.out.println("Вывожу игроков на экран");
                                        ShowAll();
                                    }
                                }
                                case Ready -> {
                                    System.out.println("Получено сообщение о готовности");
                                    players.get(msg.getMy_name()).setReady(true);
                                }
                                case Shoot -> {
                                    System.out.println("Получено сообщение о выстреле");
                                    javafx.application.Platform.runLater(() -> {players.get(msg.getMy_name()).shot();});
                                }
                                case Stop -> {
                                    System.out.println("Получено сообщение о паузе");
                                    players.get(msg.getMy_name()).setReady(false);
                                    stopGame();
                                }
                                case Run -> {
                                    System.out.println("Получено сообщение о старте игры");
                                    isRunning = true;
                                    javafx.application.Platform.runLater(() -> {
                                        play_button.setVisible(true);
                                        shotButton.setVisible(true);
                                    });
                                    if (th == null) startGame();
                                }
                                case Hit -> {
                                    System.out.println("Получено сообщение о наличии попадания");
                                    javafx.application.Platform.runLater(() -> {
                                        if (!msg.getMy_name().contains(clientName))
                                            players.get(msg.getMy_name()).addToScore(msg.getNumber());
                                    });
                                }
                                case End -> {
                                    System.out.println("Получено сообщение о наличии победителя");
                                    run = false;
                                    javafx.application.Platform.runLater(() -> {
                                        players.get(msg.getMy_name()).setLabelColor("RED");
                                        shotButton.setVisible(false);
                                        play_button.setVisible(false);
                                        againButton.setVisible(true);
                                    });
                                }
                                case Again -> {
                                    System.out.println("Получено сообщение о новой игре");
                                    javafx.application.Platform.runLater(() -> {
                                        readyButton.setVisible(true);
                                    });
                                    run = false;
                                    th = null;
                                    time = 0;
                                    javafx.application.Platform.runLater( ()-> {
                                        players.forEach((n, p) -> {
                                            p.allToBegin();
                                        });
                                    });
                                }
                                case ViewDatabase -> {
                                    num2 = msg.getNumber();
                                    isTableOpened = true;
                                    //javafx.application.Platform.runLater(() -> {
                                    //table.setVisible(true);
                                    //});
                                    listOfWinners.clear();
                                }
                                case NewRecord -> {
                                    listOfWinners.add(new MyEntity(msg.getMy_name(), msg.getNumber()));
                                    System.out.println(listOfWinners.get(listOfWinners.size() - 1).toString());
                                    num2--;
                                    if (num2 == 0){
                                        System.out.println("Все записи переданы");
                                        showListOfWinners();
                                    }
                                }
                            }
                        }


                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void getClientName() throws IOException {
        while (true) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Имя пользователя");
            dialog.setHeaderText("Введите ваше имя:");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                clientName = result.get();
                out.println(clientName); // Отправляем имя на сервер

                // Ожидаем ответ от сервера
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String response = in.readLine();
                if (response.equals("Имя уже занято. Пожалуйста, введите другое имя:")) {
                    showAlert("Это имя уже используется. Пожалуйста, выберите другое.");
                } else {
                    System.out.println("Имя приняли");
                    break; // Имя уникально, выходим из цикла
                }
            }
        }
    }

    private void sendMessage(ActionMsg msg) {
        System.out.println("Ожидает отправки " + msg);
        String message = json.toJson(msg);//textField.getText();
        if (!message.trim().isEmpty()) {
            System.out.println("Отправляю " + msg);
            out.println(message);
            //textField.clear();
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void ShowAll(){
        javafx.application.Platform.runLater(() -> {
            pane1.getChildren().removeAll();
            pane2.getChildren().removeAll();
            players.forEach((name, player) -> {
                pane1.getChildren().add(player.triangle);
                pane1.getChildren().add(player.arrow);
                pane2.getChildren().add(player.user);
            });
            loadButton.setVisible(false);
            readyButton.setVisible(true);
        });
    }

    private void startGame(){
        if (th == null){
            th = new Thread(
                    () -> {
                        run = true;
                        play = true;
                        //shoot = false;
                        javafx.application.Platform.runLater(
                                () -> {
                                    target1.setLayoutY((line1.getLayoutY()+line1.getEndY())/2);
                                    target2.setLayoutY((line2.getLayoutY()+line2.getEndY())/2);
                                    //score.setText("0");
                                    //shoots.setText("0");
                                });
                        while (run){
                            javafx.application.Platform.runLater(this::next);
                            time++;
                            try {
                                if (!play) {
                                    synchronized (this) {
                                        this.wait();
                                    }
                                    play = true;
                                }
                                Thread.sleep(5);
                            } catch (InterruptedException e) {
                                run = false;
                                th = null;
                                time = 0;
                                javafx.application.Platform.runLater( ()-> {
                                    players.forEach((n, p) -> {
                                        p.allToBegin();
                                    });
                                });
                            }
                        }
                        th.interrupt();
                    }
            );
            th.start();
        }
    }

    private void next() {
        double y1 = target1.getLayoutY();
        double y2 = target2.getLayoutY();
        players.forEach((n, p) -> {
            int res = p.next(bound.getBoundsInParent(), target1.getBoundsInParent(), target2.getBoundsInParent());
            if (res > 0) {
                System.out.println(res);
                ActionMsg act =new ActionMsg(ActionType.Hit, n, res);
                System.out.println(act);
                sendMessage(act);
            }
            if (p.isWin()){
                sendMessage(new ActionMsg(ActionType.End, n));
                //run = false;
            }
        });
        if (time % 4 == 0) {
            y1 += 2;
            if (y1 >= pane1.getHeight()) {
                y1 = 0;
            }
            target1.setLayoutY(y1);
        }
        if (time % 2 == 0) {
            y2 += 2;
            if (y2 >= pane1.getHeight()) {
                y2 = 0;
            }
            target2.setLayoutY(y2);
        }
    }

    private void stopGame() {
        if (th != null) {
            if (play) {
                javafx.application.Platform.runLater(() -> {play_button.setText("Продолжить");});
                play = false;
            } else {
                javafx.application.Platform.runLater(() -> {play_button.setText("Пауза");});
                synchronized (this) {
                    this.notifyAll();
                }
            }
        }
    }

    public void ready() {
        javafx.application.Platform.runLater(() -> {
            readyButton.setVisible(false);
        });
        sendMessage(new ActionMsg(ActionType.Ready, clientName));
    }

    public void pause(ActionEvent actionEvent) {
        sendMessage(new ActionMsg(ActionType.Stop, clientName));
    }

    public void shot(ActionEvent actionEvent) {
        sendMessage(new ActionMsg(ActionType.Shoot, clientName));
    }

    public void again(ActionEvent actionEvent) {
        javafx.application.Platform.runLater(() -> {
            againButton.setVisible(false);
        });
        sendMessage(new ActionMsg(ActionType.Again, clientName));
    }

    public void load(ActionEvent actionEvent) {
        sendMessage(new ActionMsg(ActionType.Ready, clientName));
    }

    private void showListOfWinners() {
        javafx.application.Platform.runLater(() -> {
            table.setItems(listOfWinners);
            table.setVisible(true);
        });
    }

    public void viewTable(ActionEvent actionEvent) {
        if (isTableOpened){
            javafx.application.Platform.runLater(() -> {
                table.setVisible(false);
            });
            isTableOpened = false;
        } else {
            sendMessage(new ActionMsg(ActionType.ViewDatabase, clientName));
        }
    }
}
//Прописала виды сообщений теперь вводим view и дописываем все, что связано с графикой
// добавить ожидание подключения всех, добавить рестарт после завершения
