package br.edu.ifpr.pgua.eic.tads.controllers;

import java.util.HashMap;
import java.util.Map;

import br.edu.ifpr.pgua.eic.tads.models.Paciente;
import io.javalin.http.Context;
import io.javalin.http.Handler;

public class HomeController {

    public Handler getHome = (Context ctx) -> {
        Map<String, Object> dados = new HashMap<>();
        Paciente paciente = ctx.sessionAttribute("paciente");
        dados.put("paciente", paciente);
        ctx.render("index.html", dados);
    };

    public Handler logout = (Context ctx) -> {
        ctx.req().getSession().invalidate();
        ctx.redirect("/");
    };
}
