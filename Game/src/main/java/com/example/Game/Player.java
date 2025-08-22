package com.example.Game;

import javafx.geometry.Bounds;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;

public class Player {
    //@FXML
    public Polygon triangle;
    //@FXML
    public Line arrow;
    //@FXML
    public Label user;
    public String user_name;
    //@FXML
    public int user_score;
    //@FXML
    public int user_num_shots;
    //public AnchorPane pane;
    public boolean isShooting;
    public boolean isReady;

    Player(String user_name, double cursor_y, double label_y){
        triangle = new Polygon();
        triangle.getPoints().addAll(new Double[]{-250.8000030517578, 1.4999847412109375,
                -229.8000030517578, -20.707107543945312,
                -250.8000030517578, -43.70710754394531});
        triangle.setLayoutX(290.0);
        triangle.setLayoutY(cursor_y);
        triangle.setFill(Color.valueOf("BLACK"));
        triangle.setVisible(true);
        triangle.setScaleZ(100);

        arrow = new Line(23.0, -1.52587890625E-5, 89.0, -1.52587890625E-5);
        arrow.setLayoutX(11.0);
        arrow.setLayoutY(cursor_y - 20.70710);
        arrow.setVisible(false);

        this.user_name = user_name;
        user_score = 0;
        user_num_shots = 0;
        user = new Label(toString());
        user.setLayoutX(10.0);
        user.setLayoutY(label_y);
        user.setText(toString());
        user.setVisible(true);

        isShooting = false;
        isReady = false;
    }

    public void setY(double cursor_y){
        triangle.setLayoutY(cursor_y);
        arrow.setLayoutY(cursor_y - 20.70710);
    }
    public int next(Bounds bound, Bounds target1, Bounds target2){
        if(isShooting){
            double x = arrow.getLayoutX();
            x += 5;
            arrow.setLayoutX(x);
            if (arrow.getBoundsInParent().intersects(bound)) {
                isShooting = false;
                arrow.setLayoutX(11.0);
                arrow.setVisible(false);
            } else if (arrow.getBoundsInParent().intersects(target2)){
                isShooting = false;
                arrow.setLayoutX(11.0);
                arrow.setVisible(false);
                user.setText(toString());
            } else if (arrow.getBoundsInParent().intersects(target1)){
                isShooting = false;
                arrow.setLayoutX(11.0);
                arrow.setVisible(false);
                user.setText(toString());
            }
        }
        return 0;
    }

    public void shot(){
        if(!isShooting) {
            isShooting = true;
            arrow.setVisible(true);
            user_num_shots++;
            user.setText(toString());
        }
    }

    public void allToBegin(){
        arrow.setLayoutX(11.0);arrow.setLayoutX(11.0);
        arrow.setVisible(false);arrow.setVisible(false);
        user_score = 0;
        user_num_shots = 0;
        user.setText(toString());
        isReady = false;
    }

    public String toString(){
        return "Игрок:"+"\n"+user_name+"\n"+"Счет игрока:"+"\n"+user_score+"\n"+"Выстрелов:"+"\n"+user_num_shots+"\n";
    }

    public void setReady(boolean isReady){
        this.isReady = isReady;
    }

    public boolean getReady()
    {
        return isReady;
    }

    public void addToScore(int num){
        user_score += num;
        user.setText(toString());
    }

    public boolean isWin(){
        return user_score >= 6;
    }

    public void setLabelColor(String color){
        user.setTextFill(Color.valueOf(color));
    }
}

