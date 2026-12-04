package ru.koshkin;

import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.koshkin.Entities.ManyCol;
import ru.koshkin.core.repository.executor.DbExecutorImpl;
import ru.koshkin.core.sessionmanager.TransactionRunnerJdbc;
import ru.koshkin.crm.datasource.DriverManagerDataSource;
import ru.koshkin.crm.model.Client;
import ru.koshkin.crm.model.Manager;
import ru.koshkin.crm.service.DbServiceClientImpl;
import ru.koshkin.crm.service.DbServiceManagerImpl;
import ru.koshkin.jdbc.mapper.*;
import ru.koshkin.service.DbServiceManyColImpl;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.Random;

@SuppressWarnings({"java:S125", "java:S1481"})
public class HomeWork {
    private static final String URL = "jdbc:postgresql://localhost:5430/demoDB";
    private static final String USER = "usr";
    private static final String PASSWORD = "pwd";

    private static final Logger log = LoggerFactory.getLogger(HomeWork.class);

    public static void main(String[] args) {
        // Общая часть
        var dataSource = new DriverManagerDataSource(URL, USER, PASSWORD);
        flywayMigrations(dataSource);
        var transactionRunner = new TransactionRunnerJdbc(dataSource);
        var dbExecutor = new DbExecutorImpl();

        // Работа с клиентом
        EntityClassMetaData<Client> entityClassMetaDataClient = new EntityClassMetaDataImpl<>(Client.class);
        EntitySQLMetaData entitySQLMetaDataClient = new EntitySQLMetaDataImpl(entityClassMetaDataClient);
        var dataTemplateClient = new DataTemplateJdbc<>(
                dbExecutor, entitySQLMetaDataClient, entityClassMetaDataClient); // реализация DataTemplate, универсальная

        // Код дальше должен остаться
        var dbServiceClient = new DbServiceClientImpl(transactionRunner, dataTemplateClient);
        dbServiceClient.saveClient(new Client("dbServiceFirst"));

        var clientSecond = dbServiceClient.saveClient(new Client("dbServiceSecond"));
        var clientSecondSelected = dbServiceClient
                .getClient(clientSecond.getId())
                .orElseThrow(() -> new RuntimeException("Client not found, id:" + clientSecond.getId()));
        log.info("clientSecondSelected:{}", clientSecondSelected);

        // Сделайте то же самое с классом Manager (для него надо сделать свою таблицу)

        EntityClassMetaData<Manager> entityClassMetaDataManager = new EntityClassMetaDataImpl<>(Manager.class);
        EntitySQLMetaData entitySQLMetaDataManager = new EntitySQLMetaDataImpl(entityClassMetaDataManager);
        var dataTemplateManager = new DataTemplateJdbc<Manager>(dbExecutor, entitySQLMetaDataManager, entityClassMetaDataManager);

        var dbServiceManager = new DbServiceManagerImpl(transactionRunner, dataTemplateManager);
        dbServiceManager.saveManager(new Manager("ManagerFirst"));

        var managerSecond = dbServiceManager.saveManager(new Manager("ManagerSecond"));
        var managerSecondSelected = dbServiceManager
                .getManager(managerSecond.getNo())
                .orElseThrow(() -> new RuntimeException("Manager not found, id:" + managerSecond.getNo()));
        log.info("managerSecondSelected:{}", managerSecondSelected);


        // my custom test below
        log.info("\n\n\n\n\n\n\nMANYCOL TEST STARTS NOW");
        EntityClassMetaData<ManyCol> entityClassMetaDataManyCol = new EntityClassMetaDataImpl<>(ManyCol.class);
        EntitySQLMetaData entitySQLMetaDataManyCol = new EntitySQLMetaDataImpl(entityClassMetaDataManyCol);
        var dataTemplateManyCol = new DataTemplateJdbc<>(dbExecutor, entitySQLMetaDataManyCol, entityClassMetaDataManyCol);
        var dbServiceManyCol = new DbServiceManyColImpl(transactionRunner, dataTemplateManyCol);
        final Random r = new Random();

        log.info("\n\n\n\n\n\n\nMANYCOL FILLING");
        for (int i = 0; i < 20; i++) {
            final ManyCol manyCol = ManyCol.builder()
                    .anotherInt(r.nextInt(45848))
                    .anotherStr(formRandomString(r))
                    .name(formRandomString(r))
                    .withPoint(r.nextFloat())
                    .hateThisTypeWithGuts(new Timestamp(System.currentTimeMillis()))
                    .build();
            dbServiceManyCol.saveManyCol(manyCol);
        }

        log.info("\n\n\n\n\n\n\nMANYCOL READING");
        dbServiceManyCol.findAll().forEach(manyCol -> log.info(manyCol.toString()));

        log.info("\n\n\n\n\n\n\nMANYCOL READING 15TH");
        dbServiceManyCol.getManyCol(15).ifPresent(manyCol -> log.info(manyCol.toString()));
        final ManyCol updatedManyCol = ManyCol.builder()
                .id(10L)
                .anotherInt(r.nextInt(45848))
                .anotherStr(formRandomString(r))
                .name(formRandomString(r))
                .withPoint(r.nextFloat())
                .hateThisTypeWithGuts(new Timestamp(System.currentTimeMillis()))
                .build();
        log.info("\n\n\n\n\n\n\nMANYCOL UPDATING 10TH");
        dbServiceManyCol.saveManyCol(updatedManyCol);
        log.info("\n\n\n\n\n\n\nMANYCOL READING 10TH");
        dbServiceManyCol.getManyCol(10).ifPresent(manyCol -> log.info(manyCol.toString()));
    }

    private static String formRandomString(Random random) {
        final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        int size = random.nextInt(1, 51);
        StringBuilder sb = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            int index = random.nextInt(chars.length());
            sb.append(chars.charAt(index));
        }
        return sb.toString();
    }

    private static void flywayMigrations(DataSource dataSource) {
        log.info("db migration started...");
        var flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:/db/migration")
                .load();
        flyway.migrate();
        log.info("db migration finished.");
        log.info("***");
    }
}
