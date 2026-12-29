package ru.koshkin.WebServers;

import org.eclipse.jetty.ee10.servlet.FilterHolder;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Handler;
import ru.koshkin.Security.AuthorizationFilter;
import ru.koshkin.Service.DBServiceClient;
import ru.koshkin.Servlets.LoginServlet;
import ru.koshkin.TemplateProcessor.TemplateProcessor;
import ru.koshkin.WebServices.AuthService;

import java.util.Arrays;

public class SecureWebServer extends WebServerImpl {

    private final AuthService authService;

    public SecureWebServer(int port, TemplateProcessor templateProcessor, DBServiceClient dbServiceClient, AuthService authService) {
        super(port, templateProcessor, dbServiceClient);
        this.authService = authService;
    }

    @Override
    protected Handler applySecurity(ServletContextHandler servletContextHandler, String... paths) {
        servletContextHandler.addServlet(new ServletHolder(new LoginServlet(authService)), "/login");
        AuthorizationFilter authorizationFilter = new AuthorizationFilter();
        Arrays.stream(paths)
                .forEachOrdered(
                        path -> servletContextHandler.addFilter(new FilterHolder(authorizationFilter), path, null));
        return servletContextHandler;
    }

}
