package ru.koshkin.Servlets;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.eclipse.jetty.http.HttpStatus;
import ru.koshkin.Entity.Client;
import ru.koshkin.Service.DBServiceClient;

import java.io.IOException;

@RequiredArgsConstructor
public class ClientAPIServlet extends HttpServlet {

    private final DBServiceClient dbServiceClient;

    protected final Gson gson = new GsonBuilder().serializeNulls().setPrettyPrinting().create();


    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var allClients = dbServiceClient.findAll();
        response.setStatus(HttpStatus.OK_200);
        response.getWriter().println(gson.toJson(allClients));
    }


    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var name = request.getParameter("name");
        var client = new Client(name);
        var savedClient = dbServiceClient.saveClient(client);
        response.setStatus(HttpStatus.CREATED_201);
        response.getWriter().println(gson.toJson(savedClient));
    }

}
