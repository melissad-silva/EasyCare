package br.edu.ifpr.pgua.eic.tads.controllers;

import java.util.HashMap;
import java.util.Map;

import br.edu.ifpr.pgua.eic.tads.models.Paciente;
import br.edu.ifpr.pgua.eic.tads.models.repository.AgendaRepository;
import io.javalin.http.Context;
import io.javalin.http.Handler;

public class PacienteController {

    private final AgendaRepository agendaRepository;

    public PacienteController(AgendaRepository agendaRepository) {
        this.agendaRepository = agendaRepository;
    }

    public Handler getCadastro() {
        return ctx -> {
            Paciente pacienteLogado = ctx.sessionAttribute("paciente");
            if (pacienteLogado != null) {
                ctx.redirect("/agenda");
                return;
            }

            Map<String, Object> dados = new HashMap<>();
            dados.put("erro", consumirMensagem(ctx, "erro"));
            dados.put("sucesso", consumirMensagem(ctx, "sucesso"));
            dados.put("paciente", new Paciente());
            dados.put("modoEdicao", false);
            ctx.render("paciente_cadastro.html", dados);
        };
    }

    public Handler getLogin() {
        return ctx -> {
            Paciente pacienteLogado = ctx.sessionAttribute("paciente");
            if (pacienteLogado != null) {
                ctx.redirect("/agenda");
                return;
            }

            Map<String, Object> dados = new HashMap<>();
            dados.put("erro", consumirMensagem(ctx, "erro"));
            dados.put("sucesso", consumirMensagem(ctx, "sucesso"));
            dados.put("email", valorSeguro(ctx.sessionAttribute("emailLogin")));
            ctx.sessionAttribute("emailLogin", (String) null);
            ctx.render("paciente_login.html", dados);
        };
    }

    public Handler getEdicao() {
        return ctx -> {
            Paciente paciente = ctx.sessionAttribute("paciente");
            if (paciente == null) {
                ctx.sessionAttribute("erro", "Faca login para editar o cadastro.");
                ctx.redirect("/pacientes/login");
                return;
            }

            Map<String, Object> dados = new HashMap<>();
            dados.put("erro", consumirMensagem(ctx, "erro"));
            dados.put("sucesso", consumirMensagem(ctx, "sucesso"));
            dados.put("paciente", paciente);
            dados.put("modoEdicao", true);
            ctx.render("paciente_cadastro.html", dados);
        };
    }

    public Handler postCadastro() {
        return ctx -> {
            String nome = valorSeguro(ctx.formParam("nome"));
            String telefone = valorSeguro(ctx.formParam("telefone"));
            String email = normalizarEmail(ctx.formParam("email"));
            String endereco = valorSeguro(ctx.formParam("endereco"));

            if (nome.isEmpty() || telefone.isEmpty() || email.isEmpty()) {
                ctx.sessionAttribute("erro", "Nome, telefone e email sao obrigatorios.");
                ctx.redirect("/pacientes/cadastro");
                return;
            }

            if (agendaRepository.buscarPacientePorEmail(email) != null) {
                ctx.sessionAttribute("erro", "Ja existe um paciente cadastrado com este email. Faca login para consultar sua agenda.");
                ctx.sessionAttribute("emailLogin", email);
                ctx.redirect("/pacientes/login");
                return;
            }

            Paciente paciente = agendaRepository.cadastrarPaciente(nome, telefone, email, endereco);
            ctx.sessionAttribute("paciente", paciente);
            ctx.sessionAttribute("sucesso", "Cadastro realizado com sucesso.");
            ctx.redirect("/agenda");
        };
    }

    public Handler postLogin() {
        return ctx -> {
            String email = normalizarEmail(ctx.formParam("email"));
            String telefone = valorSeguro(ctx.formParam("telefone"));

            if (email.isEmpty() || telefone.isEmpty()) {
                ctx.sessionAttribute("erro", "Informe email e telefone para acessar sua agenda.");
                ctx.sessionAttribute("emailLogin", email);
                ctx.redirect("/pacientes/login");
                return;
            }

            Paciente paciente = agendaRepository.autenticarPaciente(email, telefone);
            if (paciente == null) {
                ctx.sessionAttribute("erro", "Paciente nao encontrado. Confira os dados ou realize o autocadastro.");
                ctx.sessionAttribute("emailLogin", email);
                ctx.redirect("/pacientes/login");
                return;
            }

            ctx.sessionAttribute("paciente", paciente);
            ctx.sessionAttribute("sucesso", "Login realizado com sucesso.");
            ctx.redirect("/agenda");
        };
    }

    public Handler postEdicao() {
        return ctx -> {
            Paciente pacienteAtual = ctx.sessionAttribute("paciente");
            if (pacienteAtual == null) {
                ctx.sessionAttribute("erro", "Faca login para editar o cadastro.");
                ctx.redirect("/pacientes/login");
                return;
            }

            String nome = valorSeguro(ctx.formParam("nome"));
            String telefone = valorSeguro(ctx.formParam("telefone"));
            String email = normalizarEmail(ctx.formParam("email"));
            String endereco = valorSeguro(ctx.formParam("endereco"));

            if (nome.isEmpty() || telefone.isEmpty() || email.isEmpty()) {
                ctx.sessionAttribute("erro", "Nome, telefone e email sao obrigatorios.");
                ctx.redirect("/pacientes/editar");
                return;
            }

            Paciente pacienteMesmoEmail = agendaRepository.buscarPacientePorEmail(email);
            if (pacienteMesmoEmail != null && pacienteMesmoEmail.getIdPaciente() != pacienteAtual.getIdPaciente()) {
                ctx.sessionAttribute("erro", "Este email ja esta em uso por outro paciente.");
                ctx.redirect("/pacientes/editar");
                return;
            }

            Paciente pacienteAtualizado = agendaRepository.atualizarPaciente(
                    pacienteAtual.getIdPaciente(), nome, telefone, email, endereco);

            if (pacienteAtualizado == null) {
                ctx.sessionAttribute("erro", "Nao foi possivel atualizar o cadastro do paciente.");
                ctx.redirect("/pacientes/editar");
                return;
            }

            ctx.sessionAttribute("paciente", pacienteAtualizado);
            ctx.sessionAttribute("sucesso", "Cadastro atualizado com sucesso.");
            ctx.redirect("/agenda");
        };
    }

    private String consumirMensagem(Context ctx, String chave) {
        String mensagem = ctx.sessionAttribute(chave);
        ctx.sessionAttribute(chave, (String) null);
        return mensagem;
    }

    private String valorSeguro(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String normalizarEmail(String email) {
        return valorSeguro(email).toLowerCase();
    }
}
