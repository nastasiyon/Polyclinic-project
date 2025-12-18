package com.example.dao;

import org.hibernate.Session;
import org.hibernate.query.Query;
import com.example.model.MedicalRecord;
import com.example.model.Patient;

import java.util.List;

public class MedicalRecordDAO {

    public void save(MedicalRecord record) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            var tx = session.beginTransaction();
            session.save(record);
            tx.commit();
        }
    }

    public void update(MedicalRecord record) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            var tx = session.beginTransaction();
            session.update(record);
            tx.commit();
        }
    }

    public void delete(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            var tx = session.beginTransaction();
            MedicalRecord record = session.get(MedicalRecord.class, id);
            if (record != null) session.delete(record);
            tx.commit();
        }
    }

    public List<MedicalRecord> findByPatient(Patient patient) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<MedicalRecord> query = session.createQuery(
                    "FROM MedicalRecord WHERE patient = :patient ORDER BY recordDate DESC",
                    MedicalRecord.class);
            query.setParameter("patient", patient);
            return query.list();
        }
    }

    // === НОВЫЙ МЕТОД: для просмотра всех записей (нужен ADMIN и DOCTOR) ===
    public List<MedicalRecord> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM MedicalRecord ORDER BY recordDate DESC", MedicalRecord.class).list();
        }
    }
}