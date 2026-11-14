package com.example.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VUE = "/WEB-INF/views/login.jsp";

    // GET : afficher le formulaire
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VUE).forward(req, resp);
    }

    // POST : vérifier les identifiants
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String login = req.getParameter("login");
        String password = req.getParameter("password");

        if ("admin".equals(login) && "password".equals(password)) {
            // Succès : on mémorise l'utilisateur en session, puis REDIRECT
            req.getSession().setAttribute("user", login);
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } else {
            // Échec : message + login saisi dans la requête, puis FORWARD
            req.setAttribute("erreur", "Identifiants incorrects.");
            req.setAttribute("login", login);
            req.getRequestDispatcher(VUE).forward(req, resp);
        }
    }
}