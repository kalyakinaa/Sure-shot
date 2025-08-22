package com.example.Game;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class example {
    public static void main(String[] args){
        Session session = HibernateSessionFactoryUtil.getSessionFactory().openSession();
        Transaction tr1 = session.beginTransaction();;
        MyEntity item = new MyEntity("linda", 3);
        session.update(item);
        //session.save(item);
        tr1.commit();
        session.close();

        System.out.println("\nПринимаю\n");

//        List<MyEntity> items = (List<MyEntity>)HibernateSessionFactoryUtil.getSessionFactory().openSession()
//                .createQuery("From MyEntity", MyEntity.class).list();
        List<MyEntity> items = (List<MyEntity>)HibernateSessionFactoryUtil.getSessionFactory().openSession()
                .createNativeQuery("SELECT * FROM MyEntity", MyEntity.class).list();
        for(MyEntity i : items){
            System.out.println(i.toString());
        }
    }
}
