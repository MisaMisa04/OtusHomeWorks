package ru.koshkin.WebServers;

import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.ResourceHandler;
import ru.koshkin.Helpers.FileSystemHelper;
import ru.koshkin.Service.DBServiceClient;
import ru.koshkin.Servlets.ClientAPIServlet;
import ru.koshkin.Servlets.ClientServlet;
import ru.koshkin.TemplateProcessor.TemplateProcessor;

public class WebServerImpl implements WebServer {

    private static final String START_PAGE_NAME = "index.html";
    private static final String COMMON_RESOURCES_DIR = "static";
    protected final TemplateProcessor templateProcessor;

    private final Server server;
    private final DBServiceClient dbServiceClient;


    public WebServerImpl(int port, TemplateProcessor templateProcessor, DBServiceClient dbServiceClient) {
        this.server = new Server(port);
        this.templateProcessor=templateProcessor;
        this.dbServiceClient=dbServiceClient;
    }

    @Override
    public void start() throws Exception {
        if (this.server.getHandlers().isEmpty())
            initContext();
        server.start();
    }

    @Override
    public void join() throws Exception {
        server.join();

    }

    @Override
    public void stop() throws Exception {
        server.stop();
    }

    private void initContext() {

        ResourceHandler resourceHandler = createResourceHandler();
        ServletContextHandler servletContextHandler = createServletContextHandler();

        Handler.Sequence sequence = new Handler.Sequence();
        sequence.addHandler(resourceHandler);
        sequence.addHandler(applySecurity(servletContextHandler, "/clients", "/api/v1/client"));

        server.setHandler(sequence);
    }

    protected Handler applySecurity(ServletContextHandler servletContextHandler, String... paths) {
        return servletContextHandler;
    }

    private ResourceHandler createResourceHandler() {
        ResourceHandler resourceHandler = new ResourceHandler();
        resourceHandler.setDirAllowed(false);
        resourceHandler.setWelcomeFiles(START_PAGE_NAME);
        resourceHandler.setBaseResourceAsString(
                FileSystemHelper.localFileNameOrResourceNameToFullPath(COMMON_RESOURCES_DIR));
        return resourceHandler;
    }

    private ServletContextHandler createServletContextHandler() {
        ServletContextHandler servletContextHandler = new ServletContextHandler(ServletContextHandler.SESSIONS);
        servletContextHandler.addServlet(new ServletHolder(new ClientServlet(templateProcessor)), "/clients");
        servletContextHandler.addServlet(new ServletHolder(new ClientAPIServlet(dbServiceClient)), "/api/v1/client");
        return servletContextHandler;
    }
}
