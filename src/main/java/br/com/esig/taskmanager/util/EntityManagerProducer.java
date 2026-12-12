package br.com.esig.taskmanager.util;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.Startup;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

@ApplicationScoped
public class EntityManagerProducer {

    private static EntityManagerFactory factory;

    static {
        // Se falhar, o sistema inteiro para e o erro vai pro log do Tomcat (em vez de dar NullPointer)
        factory = Persistence.createEntityManagerFactory("taskmanagerPU");
        System.out.println(">>>> HIBERNATE INICIALIZADO E TABELAS VERIFICADAS/CRIADAS COM SUCESSO! <<<<");
    }

    public void onStartup(@Observes Startup event) {
        System.out.println(">>>> CDI STARTUP EVENT RECEBIDO - FORÇANDO INICIALIZAÇÃO DO JPA <<<<");
    }

    @Produces
    @RequestScoped
    public EntityManager createEntityManager() {
        return factory.createEntityManager();
    }

    public void closeEntityManager(@Disposes EntityManager manager) {
        if (manager.isOpen()) {
            manager.close();
        }
    }
}