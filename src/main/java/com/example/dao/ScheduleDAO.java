package com.example.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import com.example.model.Schedule;
import com.example.model.Doctor;

import java.util.List;

public class ScheduleDAO {

    public void save(Schedule schedule) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.save(schedule);
            tx.commit();
        }
    }

    public void update(Schedule schedule) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.update(schedule);
            tx.commit();
        }
    }

    public void delete(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Schedule schedule = session.get(Schedule.class, id);
            if (schedule != null) session.delete(schedule);
            tx.commit();
        }
    }

    public List<Schedule> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Schedule", Schedule.class).list();
        }
    }

    public List<Schedule> findByDoctor(Doctor doctor) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Schedule> query = session.createQuery("FROM Schedule WHERE doctor = :doctor", Schedule.class);
            query.setParameter("doctor", doctor);
            return query.list();
        }
    }
}