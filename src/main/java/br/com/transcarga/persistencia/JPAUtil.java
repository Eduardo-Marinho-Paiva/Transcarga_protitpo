package br.com.transcarga.persistencia;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public class JPAUtil {

    private static final EntityManagerFactory emf = buildEntityManagerFactory();

    private static EntityManagerFactory buildEntityManagerFactory() {
        try {
            Map<String, String> propriedades = new HashMap<>();

            // Centraliza a leitura da variável de ambiente
            String senhaBanco = System.getenv("DB_PASSWORD");

            if (senhaBanco != null) {
                propriedades.put("jakarta.persistence.jdbc.password", senhaBanco);
            }

            return Persistence.createEntityManagerFactory("TransCargaPU", propriedades);
        } catch (Throwable ex) {
            System.err.println("Falha na criação do EntityManagerFactory: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
}