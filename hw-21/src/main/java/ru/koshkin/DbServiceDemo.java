package ru.koshkin;

import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.koshkin.Core.repository.DataTemplateHibernate;
import ru.koshkin.Core.repository.HibernateUtils;
import ru.koshkin.Core.sessionmanager.TransactionManagerHibernate;
import ru.koshkin.DBMigrations.MigrationsExecutorFlyway;
import ru.koshkin.Entity.Address;
import ru.koshkin.Entity.Client;
import ru.koshkin.Entity.Phone;
import ru.koshkin.Service.DbServiceClientImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class DbServiceDemo {

    private static final Logger log = LoggerFactory.getLogger(DbServiceDemo.class);

    public static final String HIBERNATE_CFG_FILE = "hibernate.cfg.xml";

    public static void main(String[] args) {
//        oldCode();
        var configuration = new Configuration().configure(HIBERNATE_CFG_FILE);

        var dbUrl = configuration.getProperty("hibernate.connection.url");
        var dbUserName = configuration.getProperty("hibernate.connection.username");
        var dbPassword = configuration.getProperty("hibernate.connection.password");

        new MigrationsExecutorFlyway(dbUrl, dbUserName, dbPassword).executeMigrations();

        var sessionFactory = HibernateUtils.buildSessionFactory(configuration, Client.class, Address.class, Phone.class);

        var transactionManager = new TransactionManagerHibernate(sessionFactory);
        ///
        var clientTemplate = new DataTemplateHibernate<>(Client.class);
        ///
        var dbServiceClient = new DbServiceClientImpl(transactionManager, clientTemplate);

        // cache is disabled by default

        final Scanner sc=new Scanner(System.in);

        log.info("Start saving 1000 clients");
        long tStart = System.currentTimeMillis();
        for (int i = 0; i < 1000; i++) {
            dbServiceClient.saveClient(new Client(String.format("Client № %d", i)));
        }
        log.info("Finished saving 1000 clients, it took {} ms", System.currentTimeMillis() - tStart); // 4205 ms
        sc.nextLine(); // hit enter!

        log.info("Start getting ALL client ids list...");
        tStart = System.currentTimeMillis();
        List<Long> allClientIds = dbServiceClient.findAll().stream().map(Client::getId).toList();
        log.info("Finished getting ALL client ids list, it took {} ms", System.currentTimeMillis() - tStart); // 1349 ms
        sc.nextLine(); // hit enter!

        log.info("Start getting EVERY client entity of prev list...");
        tStart = System.currentTimeMillis();
        allClientIds.forEach(dbServiceClient::getClient);
        log.info("Finished getting EVERY client entity of prev list, it took {} ms", System.currentTimeMillis() - tStart); // 2149 ms
        sc.nextLine(); // hit enter!

        // enabling the power of cache!
        dbServiceClient.enableCache();
        sc.nextLine(); // hit enter!

        log.info("Start getting ALL client ids list...");
        tStart = System.currentTimeMillis();
        // nothing changes here, but all clients are in cache now
        allClientIds = new ArrayList<>(dbServiceClient.findAll().stream().map(Client::getId).toList()); // just to make it mutable
        log.info("Finished getting ALL client ids list, it took {} ms", System.currentTimeMillis() - tStart); // 865 ms (DB cache affects here)
        sc.nextLine(); // hit enter!

        log.info("Start getting EVERY client entity of prev list...");
        tStart = System.currentTimeMillis();
        allClientIds.forEach(dbServiceClient::getClient);
        log.info("Finished getting EVERY client entity of prev list, it took {} ms", System.currentTimeMillis() - tStart); // 7 ms
        sc.nextLine(); // hit enter!

        log.info("Start saving another 1000 clients, and adding every ID to list of all client IDs");
        tStart = System.currentTimeMillis();
        for (int i = 1000; i < 2000; i++) {
            final var client = dbServiceClient.saveClient(new Client(String.format("Client № %d", i)));
            allClientIds.add(client.getId());
        }
        log.info("Finished saving another 1000 clients, it took {} ms", System.currentTimeMillis() - tStart); // 3530 ms
        sc.nextLine(); // hit enter!

        log.info("Start getting EVERY client entity of prev list...");
        tStart = System.currentTimeMillis();
        // dbServiceClient.cache.map.size() = 680, so GC already performed cleaning
        allClientIds.forEach(dbServiceClient::getClient);
        log.info("Finished getting EVERY 2000 client entity of prev list, it took {} ms", System.currentTimeMillis() - tStart); // 1765 ms - mix of cache and DB requests
        sc.nextLine(); // hit enter!
        // dbServiceClient.cache.map.size() = 2000
        System.gc();
        try {
            Thread.sleep(5000L);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        // dbServiceClient.cache.map.size() = 127
        // off cache
        dbServiceClient.disableCache();
        sc.nextLine(); // hit enter!

        log.info("Start getting EVERY client entity of prev list...");
        tStart = System.currentTimeMillis();
        allClientIds.forEach(dbServiceClient::getClient);
        log.info("Finished getting EVERY client entity of prev list, it took {} ms", System.currentTimeMillis() - tStart); // 3729 ms
        sc.nextLine(); // hit enter!
        sc.close();
    }

    private static void oldCode() {
        var configuration = new Configuration().configure(HIBERNATE_CFG_FILE);

        var dbUrl = configuration.getProperty("hibernate.connection.url");
        var dbUserName = configuration.getProperty("hibernate.connection.username");
        var dbPassword = configuration.getProperty("hibernate.connection.password");

        new MigrationsExecutorFlyway(dbUrl, dbUserName, dbPassword).executeMigrations();

        var sessionFactory = HibernateUtils.buildSessionFactory(configuration, Client.class, Address.class, Phone.class);

        var transactionManager = new TransactionManagerHibernate(sessionFactory);
        ///
        var clientTemplate = new DataTemplateHibernate<>(Client.class);
        ///
        var dbServiceClient = new DbServiceClientImpl(transactionManager, clientTemplate);
        dbServiceClient.saveClient(new Client("dbServiceFirst"));

        var clientSecond = dbServiceClient.saveClient(new Client("dbServiceSecond"));
        var clientSecondSelected = dbServiceClient
                .getClient(clientSecond.getId())
                .orElseThrow(() -> new RuntimeException("Client not found, id:" + clientSecond.getId()));
        log.info("clientSecondSelected:{}", clientSecondSelected);
        ///
        dbServiceClient.saveClient(new Client(clientSecondSelected.getId(), "dbServiceSecondUpdated"));
        var clientUpdated = dbServiceClient
                .getClient(clientSecondSelected.getId())
                .orElseThrow(() -> new RuntimeException("Client not found, id:" + clientSecondSelected.getId()));
        log.info("clientUpdated:{}", clientUpdated);

        log.info("All clients");
        dbServiceClient.findAll().forEach(client -> log.info("client:{}", client));
    }
}
