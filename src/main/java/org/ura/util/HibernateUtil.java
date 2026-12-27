package org.ura.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class HibernateUtil {
    private static volatile SessionFactory sessionFactory;

    private static SessionFactory buildSessionFactory() {
        createDatabaseIfNotExists();
        return new Configuration().configure().buildSessionFactory();
    }

    private static void createDatabaseIfNotExists() {
        String url = "jdbc:mysql://localhost:3306/";
        String user = "root";
        String password = "light";

        try {
            // Tomcat's web-application class loader does not always register JDBC
            // drivers with DriverManager automatically. Loading it explicitly makes
            // the connector available before the initial database connection.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL Connector/J is missing from the application", e);
        }

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS ura_tax_db");
        } catch (Exception e) {
            throw new IllegalStateException("Unable to connect to MySQL. Start MySQL and verify its credentials.", e);
        }
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            synchronized (HibernateUtil.class) {
                if (sessionFactory == null) {
                    sessionFactory = buildSessionFactory();
                }
            }
        }
        return sessionFactory;
    }
}
