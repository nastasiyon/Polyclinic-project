package com.example.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import com.example.model.Doctor;

import java.util.List;

public class DoctorDAO {

    public void save(Doctor doctor) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> countQuery = session.createQuery(
                    "SELECT COUNT(*) FROM Doctor WHERE lower(fullName) = lower(:name)", Long.class);
            countQuery.setParameter("name", doctor.getFullName().trim());
            if (countQuery.uniqueResult() > 0) {
                throw new IllegalArgumentException("Врач с таким ФИО уже существует.");
            }

            Transaction tx = session.beginTransaction();
            session.save(doctor);
            tx.commit();
        }
    }

    public void update(Doctor doctor) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> countQuery = session.createQuery(
                    "SELECT COUNT(*) FROM Doctor WHERE lower(fullName) = lower(:name) AND id != :id", Long.class);
            countQuery.setParameter("name", doctor.getFullName().trim());
            countQuery.setParameter("id", doctor.getId());
            if (countQuery.uniqueResult() > 0) {
                throw new IllegalArgumentException("Врач с таким ФИО уже существует.");
            }

            Transaction tx = session.beginTransaction();
            session.update(doctor);
            tx.commit();
        }
    }

    public void delete(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Doctor doctor = session.get(Doctor.class, id);
            if (doctor != null) {
                session.delete(doctor);
            }
            tx.commit();
        }
    }

    public List<Doctor> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Doctor", Doctor.class).list();
        }
    }

    public double averageExperience() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Double> query = session.createQuery("SELECT AVG(experience) FROM Doctor", Double.class);
            Double result = query.uniqueResult();
            return result != null ? result : 0.0;
        }
    }
}