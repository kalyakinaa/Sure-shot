package com.example.Game;

import javax.persistence.*;

@Entity
        //@Table(name = "table")

public class MyEntity {

        @Id
        @Column(name = "name")
        private String name;

        @Column(name = "value")
        private int value;

        // Конструкторы, геттеры и сеттеры
        public MyEntity() {}

        public MyEntity(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public String toString(){
            return "{name: " + name + ", value: " + value + "}";
        }

}
