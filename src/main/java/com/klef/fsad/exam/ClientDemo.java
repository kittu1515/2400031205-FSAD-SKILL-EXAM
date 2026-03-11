package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.Calendar;
import java.util.Date;

/**
 * Client class that demonstrates Hibernate HQL operations on the Movie entity.
 * - Configures SessionFactory from hibernate.cfg.xml
 * - Inserts a Movie record using a persistent object
 * - Updates Movie name and status using HQL with positional parameters
 */
public class ClientDemo {

    public static void main(String[] args) {
        SessionFactory sessionFactory = null;
        Session session = null;
        Transaction transaction = null;

        try {
            // Configure Hibernate SessionFactory from hibernate.cfg.xml
            Configuration configuration = new Configuration().configure("hibernate.cfg.xml");
            sessionFactory = configuration.buildSessionFactory();
            System.out.println("SUCCESS: Hibernate SessionFactory configured and built.");

            // Open a session
            session = sessionFactory.openSession();
            System.out.println("SUCCESS: Hibernate session opened.");

            transaction = session.beginTransaction();

            // 1. Insert a Movie record using a persistent object
            Movie movie = new Movie();
            movie.setName("Inception");
            movie.setDate(getDate(2010, Calendar.JULY, 16));
            movie.setStatus("Released");
            session.save(movie);
            System.out.println("SUCCESS: Movie record inserted - " + movie);

            transaction.commit();
            int insertedId = movie.getId();
            System.out.println("SUCCESS: Transaction committed. Inserted Movie ID: " + insertedId);

            // 2. HQL Update using positional parameters (?1, ?2, ?3)
            transaction = session.beginTransaction();
            String hqlUpdate = "UPDATE Movie m SET m.name = ?1, m.status = ?2 WHERE m.id = ?3";
            int updated = session.createQuery(hqlUpdate)
                    .setParameter(1, "Inception (Updated)")
                    .setParameter(2, "Blockbuster")
                    .setParameter(3, insertedId)
                    .executeUpdate();
            transaction.commit();

            if (updated > 0) {
                System.out.println("SUCCESS: HQL update executed. Rows updated: " + updated);
            } else {
                System.out.println("INFO: HQL update executed. No rows updated (id may not exist).");
            }

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
                System.out.println("SUCCESS: Session closed.");
            }
            if (sessionFactory != null) {
                sessionFactory.close();
                System.out.println("SUCCESS: SessionFactory closed.");
            }
        }
    }

    private static Date getDate(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, month);
        cal.set(Calendar.DAY_OF_MONTH, day);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}
