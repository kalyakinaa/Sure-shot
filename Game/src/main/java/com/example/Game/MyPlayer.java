package com.example.Game;

import javafx.geometry.Bounds;

public class MyPlayer extends Player{
    MyPlayer(String user_name, double cursor_y, double label_y) {
        super(user_name, cursor_y, label_y);
    }

    @Override
    public int next(Bounds bound, Bounds target1, Bounds target2){
        int result = 0;
        if(isShooting){
            double x = arrow.getLayoutX();
            x += 5;
            arrow.setLayoutX(x);
            if (arrow.getBoundsInParent().intersects(bound)) {
                isShooting = false;
                arrow.setLayoutX(11.0);
                arrow.setVisible(false);
            } else if (arrow.getBoundsInParent().intersects(target2)){
                result = 2;
                isShooting = false;
                user_score +=2;
                arrow.setLayoutX(11.0);
                arrow.setVisible(false);
                user.setText(toString());
            } else if (arrow.getBoundsInParent().intersects(target1)){
                result = 1;
                isShooting = false;
                user_score++;
                arrow.setLayoutX(11.0);
                arrow.setVisible(false);
                user.setText(toString());
            }
        }
        return result;
    }
}
