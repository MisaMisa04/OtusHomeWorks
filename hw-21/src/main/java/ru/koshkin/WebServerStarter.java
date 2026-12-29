package ru.koshkin;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.SneakyThrows;
import org.hibernate.cfg.Configuration;
import ru.koshkin.Core.repository.DataTemplateHibernate;
import ru.koshkin.Core.repository.HibernateUtils;
import ru.koshkin.Core.sessionmanager.TransactionManagerHibernate;
import ru.koshkin.DBMigrations.MigrationsExecutorFlyway;
import ru.koshkin.Entity.Address;
import ru.koshkin.Entity.Client;
import ru.koshkin.Entity.Phone;
import ru.koshkin.Service.DBServiceClient;
import ru.koshkin.Service.DbServiceClientImpl;
import ru.koshkin.TemplateProcessor.TemplateProcessorImpl;
import ru.koshkin.WebServers.SecureWebServer;
import ru.koshkin.WebServices.AuthService;
import ru.koshkin.WebServices.AuthServiceImpl;


public class WebServerStarter {

    private static final int WEB_SERVER_PORT = 8080;
    private static final String TEMPLATES_DIR = "/static/";
    public static final String HIBERNATE_CFG_FILE = "hibernate.cfg.xml";


    @SneakyThrows
    public static void main(String[] args) {
        var templateProcessor = new TemplateProcessorImpl(TEMPLATES_DIR);
        AuthService authService = new AuthServiceImpl();
        var dbServiceClient=initDBServiceClient();
        var server = new SecureWebServer(WEB_SERVER_PORT, templateProcessor, dbServiceClient, authService);
        server.start();
        server.join();
    }

    public static DBServiceClient initDBServiceClient() {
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
        return new DbServiceClientImpl(transactionManager, clientTemplate);
    }
}
