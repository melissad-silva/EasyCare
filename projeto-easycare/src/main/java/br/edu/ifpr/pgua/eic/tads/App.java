package br.edu.ifpr.pgua.eic.tads;

import br.edu.ifpr.pgua.eic.tads.controllers.AgendaController;
import br.edu.ifpr.pgua.eic.tads.controllers.HomeController;
import br.edu.ifpr.pgua.eic.tads.controllers.PacienteController;
import br.edu.ifpr.pgua.eic.tads.models.repository.AgendaRepository;
import br.edu.ifpr.pgua.eic.tads.utils.JavalinUtils;

public class App {
    public static void main( String[] args ) {
        int port = Integer.parseInt(br.edu.ifpr.pgua.eic.tads.utils.Env.getOrDefault("APP_PORT", "7073"));
        var app = JavalinUtils.makeApp(port);

        AgendaRepository agendaRepository = new AgendaRepository();

        HomeController homeController = new HomeController();
        PacienteController pacienteController = new PacienteController(agendaRepository);
        AgendaController agendaController = new AgendaController(agendaRepository);

        app.get("/", homeController.getHome);

        app.get("/pacientes/cadastro", pacienteController.getCadastro());
        app.post("/pacientes/cadastro", pacienteController.postCadastro());
        app.get("/pacientes/login", pacienteController.getLogin());
        app.post("/pacientes/login", pacienteController.postLogin());
        app.get("/pacientes/editar", pacienteController.getEdicao());
        app.post("/pacientes/editar", pacienteController.postEdicao());

        app.get("/agenda", agendaController.getAgenda());
        app.get("/agenda/{id}/editar", agendaController.getEdicao());
        app.post("/agenda/novo", agendaController.postCriar());
        app.post("/agenda/{id}/editar", agendaController.postEditar());
        app.post("/agenda/{id}/cancelar", agendaController.postCancelar());

        app.get("/logout", homeController.logout);
        
    }
}
