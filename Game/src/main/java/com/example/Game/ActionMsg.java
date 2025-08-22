package com.example.Game;

public class ActionMsg {
    public ActionType type;
    public String my_name;
    public  int number;

    @Override

    public String toString() {

        return "ActionMsg{" +
                "type=" + type +
                ", my_name=" + my_name +
                ", number=" + number +
                '}';
    }

    public ActionMsg(ActionType type, String name){
        this.type = type;
        this.my_name = name;
        this.number = 0;
    }

    public ActionMsg(ActionType type, String name, int number){
        this.type = type;
        this.my_name = name;
        this.number = number;
    }

    public ActionType getType() {
        return type;
    }

    public void setType(ActionType type) {
        this.type = type;
    }

    public String getMy_name() {
        return my_name;
    }

    public void setMy_name(String my_name) {
        this.my_name = my_name;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }
}
