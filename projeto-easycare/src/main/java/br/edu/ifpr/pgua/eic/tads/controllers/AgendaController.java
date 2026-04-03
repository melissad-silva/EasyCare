package br.edu.ifpr.pgua.eic.tads.controllers;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

import br.edu.ifpr.pgua.eic.tads.models.Agendamento;
import br.edu.ifpr.pgua.eic.tads.models.Medico;
import br.edu.ifpr.pgua.eic.tads.models.Paciente;
import br.edu.ifpr.pgua.eic.tads.models.repository.AgendaRepository;
import io.javalin.http.Context;
import io.javalin.http.Handler;

public class AgendaController {

    private final AgendaRepository agendaRepository;

    public AgendaController(AgendaRepository agendaRepository) {
        this.agendaRepository = agendaRepository;
    }

    public Handler getAgenda() {
        return ctx -> {
            Paciente paciente = obterPacienteLogado(ctx);
            if (paciente == null) {
                ctx.sessionAttribute("erro", "Faca login para consultar sua agenda.");
                ctx.redirect("/pacientes/login");
                return;
            }

            Map<String, Object> dados = new HashMap<>();
            dados.put("paciente", paciente);
            dados.put("medicos", agendaRepository.listarMedicos());
            dados.put("agendamentos", agendaRepository.listarPorPaciente(paciente.getIdPaciente()));
            dados.put("agendamentoEditando", null);
            dados.put("sucesso", consumirMensagem(ctx, "sucesso"));
            dados.put("erro", consumirMensagem(ctx, "erro"));

            ctx.render("agenda.html", dados);
        };
    }

    public Handler getEdicao() {
        return ctx -> {
            Paciente paciente = obterPacienteLogado(ctx);
            if (paciente == null) {
                ctx.sessionAttribute("erro", "Faca login para consultar sua agenda.");
                ctx.redirect("/pacientes/login");
                return;
            }

            int idAgendamento;
            try {
                idAgendamento = Integer.parseInt(ctx.pathParam("id"));
            } catch (NumberFormatException e) {
                ctx.sessionAttribute("erro", "Agendamento invalido.");
                ctx.redirect("/agenda");
                return;
            }

            Agendamento agendamentoEditando = agendaRepository.buscarAgendamentoPorId(
                    idAgendamento, paciente.getIdPaciente());

            if (agendamentoEditando == null || agendamentoEditando.isCancelado()) {
                ctx.sessionAttribute("erro", "Agendamento nao encontrado para edicao.");
                ctx.redirect("/agenda");
                return;
            }

            Map<String, Object> dados = new HashMap<>();
            dados.put("paciente", paciente);
            dados.put("medicos", agendaRepository.listarMedicos());
            dados.put("agendamentos", agendaRepository.listarPorPaciente(paciente.getIdPaciente()));
            dados.put("agendamentoEditando", agendamentoEditando);
            dados.put("sucesso", consumirMensagem(ctx, "sucesso"));
            dados.put("erro", consumirMensagem(ctx, "erro"));

            ctx.render("agenda.html", dados);
        };
    }

    public Handler postCriar() {
        return ctx -> {
            Paciente paciente = obterPacienteLogado(ctx);
            if (paciente == null) {
                ctx.sessionAttribute("erro", "Faca login para consultar sua agenda.");
                ctx.redirect("/pacientes/login");
                return;
            }

            String medicoParam = valorSeguro(ctx.formParam("idMedico"));
            String horarioParam = valorSeguro(ctx.formParam("horario"));
            String observacao = valorSeguro(ctx.formParam("observacao"));

            int idMedico;
            try {
                idMedico = Integer.parseInt(medicoParam);
            } catch (NumberFormatException e) {
                ctx.sessionAttribute("erro", "Selecione um medico valido.");
                ctx.redirect("/agenda");
                return;
            }

            Medico medico = agendaRepository.buscarMedicoPorId(idMedico);
            if (medico == null) {
                ctx.sessionAttribute("erro", "Medico nao encontrado.");
                ctx.redirect("/agenda");
                return;
            }

            LocalDateTime horario;
            try {
                horario = LocalDateTime.parse(horarioParam);
            } catch (DateTimeParseException e) {
                ctx.sessionAttribute("erro", "Informe um horario valido.");
                ctx.redirect("/agenda");
                return;
            }

            if (horario.isBefore(LocalDateTime.now())) {
                ctx.sessionAttribute("erro", "Nao e possivel agendar horario no passado.");
                ctx.redirect("/agenda");
                return;
            }

            agendaRepository.criarAgendamento(paciente, medico, horario, observacao);
            ctx.sessionAttribute("sucesso", "Consulta agendada com sucesso.");
            ctx.redirect("/agenda");
        };
    }

    public Handler postCancelar() {
        return ctx -> {
            Paciente paciente = obterPacienteLogado(ctx);
            if (paciente == null) {
                ctx.sessionAttribute("erro", "Faca login para consultar sua agenda.");
                ctx.redirect("/pacientes/login");
                return;
            }

            int idAgendamento;
            try {
                idAgendamento = Integer.parseInt(ctx.pathParam("id"));
            } catch (NumberFormatException e) {
                ctx.sessionAttribute("erro", "Agendamento invalido.");
                ctx.redirect("/agenda");
                return;
            }

            boolean cancelado = agendaRepository.cancelarAgendamento(idAgendamento, paciente.getIdPaciente());
            if (cancelado) {
                ctx.sessionAttribute("sucesso", "Agendamento cancelado com sucesso.");
            } else {
                ctx.sessionAttribute("erro", "Nao foi possivel cancelar este agendamento.");
            }

            ctx.redirect("/agenda");
        };
    }

    public Handler postEditar() {
        return ctx -> {
            Paciente paciente = obterPacienteLogado(ctx);
            if (paciente == null) {
                ctx.sessionAttribute("erro", "Faca login para consultar sua agenda.");
                ctx.redirect("/pacientes/login");
                return;
            }

            int idAgendamento;
            try {
                idAgendamento = Integer.parseInt(ctx.pathParam("id"));
            } catch (NumberFormatException e) {
                ctx.sessionAttribute("erro", "Agendamento invalido.");
                ctx.redirect("/agenda");
                return;
            }

            String medicoParam = valorSeguro(ctx.formParam("idMedico"));
            String horarioParam = valorSeguro(ctx.formParam("horario"));
            String observacao = valorSeguro(ctx.formParam("observacao"));

            int idMedico;
            try {
                idMedico = Integer.parseInt(medicoParam);
            } catch (NumberFormatException e) {
                ctx.sessionAttribute("erro", "Selecione um medico valido.");
                ctx.redirect("/agenda/" + idAgendamento + "/editar");
                return;
            }

            Medico medico = agendaRepository.buscarMedicoPorId(idMedico);
            if (medico == null) {
                ctx.sessionAttribute("erro", "Medico nao encontrado.");
                ctx.redirect("/agenda/" + idAgendamento + "/editar");
                return;
            }

            LocalDateTime horario;
            try {
                horario = LocalDateTime.parse(horarioParam);
            } catch (DateTimeParseException e) {
                ctx.sessionAttribute("erro", "Informe um horario valido.");
                ctx.redirect("/agenda/" + idAgendamento + "/editar");
                return;
            }

            if (horario.isBefore(LocalDateTime.now())) {
                ctx.sessionAttribute("erro", "Nao e possivel agendar horario no passado.");
                ctx.redirect("/agenda/" + idAgendamento + "/editar");
                return;
            }

            boolean atualizado = agendaRepository.atualizarAgendamento(
                    idAgendamento, paciente.getIdPaciente(), idMedico, horario, observacao);

            if (atualizado) {
                ctx.sessionAttribute("sucesso", "Agendamento atualizado com sucesso.");
                ctx.redirect("/agenda");
            } else {
                ctx.sessionAttribute("erro", "Nao foi possivel atualizar este agendamento.");
                ctx.redirect("/agenda/" + idAgendamento + "/editar");
            }
        };
    }

    private Paciente obterPacienteLogado(Context ctx) {
        return ctx.sessionAttribute("paciente");
    }

    private String consumirMensagem(Context ctx, String chave) {
        String mensagem = ctx.sessionAttribute(chave);
        ctx.sessionAttribute(chave, (String) null);
        return mensagem;
    }

    private String valorSeguro(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
