package com.example.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import com.example.model.Appointment;
import com.example.model.Doctor;

import java.util.Date;
import java.util.List;

public class AppointmentDAO {

    public void save(Appointment appointment) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.save(appointment);
            tx.commit();
        }
    }

    public void update(Appointment appointment) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.update(appointment);
            tx.commit();
        }
    }

    public void delete(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Appointment appointment = session.get(Appointment.class, id);
            if (appointment != null) session.delete(appointment);
            tx.commit();
        }
    }

    public List<Appointment> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Appointment", Appointment.class).list();
        }
    }

    public double averageWaitingTime() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Date> times = session.createQuery("SELECT a.appointmentTime FROM Appointment a WHERE a.status = 'Запланировано'", Date.class).list();

            if (times.isEmpty()) return 0.0;

            long totalSeconds = 0;
            long nowMillis = System.currentTimeMillis();

            for (Date time : times) {
                long diffMillis = time.getTime() - nowMillis;
                if (diffMillis > 0) {
                    totalSeconds += diffMillis / 1000;
                }
            }

            double avgSeconds = (double) totalSeconds / times.size();
            return avgSeconds / 3600.0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public boolean isDoctorBusy(Doctor doctor, Date appointmentTime) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(*) FROM Appointment WHERE doctor = :doctor AND appointmentTime = :time", Long.class);
            query.setParameter("doctor", doctor);
            query.setParameter("time", appointmentTime);
            return query.uniqueResult() > 0;
        }
    }
}