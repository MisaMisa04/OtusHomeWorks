package ru.koshkin.Servlets;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import ru.koshkin.TemplateProcessor.TemplateProcessor;

import java.io.IOException;
import java.util.HashMap;

@RequiredArgsConstructor
public class ClientServlet extends HttpServlet {

    private final String CLIENTS_PAGE_TEMPLATE = "clients.html";

    private final TemplateProcessor templateProcessor;

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html");
        response.getWriter().println(templateProcessor.getPage(CLIENTS_PAGE_TEMPLATE, new HashMap<>()));
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) {
        throw new UnsupportedOperationException("Not implemented yet!");
    }

}
