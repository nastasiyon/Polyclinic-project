package com.example.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import com.example.model.Patient;

import java.util.List;

public class PatientDAO {

    public void save(Patient patient) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> countQuery = session.createQuery(
                    "SELECT COUNT(*) FROM Patient WHERE insurancePolicy = :policy", Long.class);
            countQuery.setParameter("policy", patient.getInsurancePolicy());
            if (countQuery.uniqueResult() > 0) {
                throw new IllegalArgumentException("Пациент с таким полисом уже существует.");
            }

            Transaction tx = session.beginTransaction();
            session.save(patient);
            tx.commit();
        }
    }

    public void update(Patient patient) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> countQuery = session.createQuery(
                    "SELECT COUNT(*) FROM Patient WHERE insurancePolicy = :policy AND id != :id", Long.class);
            countQuery.setParameter("policy", patient.getInsurancePolicy());
            countQuery.setParameter("id", patient.getId());
            if (countQuery.uniqueResult() > 0) {
                throw new IllegalArgumentException("Пациент с таким полисом уже существует.");
            }

            Transaction tx = session.beginTransaction();
            session.update(patient);
            tx.commit();
        }
    }

    public void delete(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            Patient patient = session.get(Patient.class, id);
            if (patient != null) session.delete(patient);
            tx.commit();
        }
    }

    public List<Patient> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Patient", Patient.class).list();
        }
    }

    public Patient findByUser(com.example.model.User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Patient> query = session.createQuery("FROM Patient WHERE user = :user", Patient.class);
            query.setParameter("user", user);
            return query.uniqueResult();
        }
    }
}