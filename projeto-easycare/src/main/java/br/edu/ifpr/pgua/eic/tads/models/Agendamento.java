package br.edu.ifpr.pgua.eic.tads.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Agendamento {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter INPUT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private int idAgendamento;
    private Paciente paciente;
    private LocalDateTime horario;
    private Medico medico;
    private String observacao;
    private boolean cancelado;

    public Agendamento() {
    }

    public Agendamento(int idAgendamento, Paciente paciente, LocalDateTime horario, Medico medico,
            String observacao, boolean cancelado) {
        this.idAgendamento = idAgendamento;
        this.paciente = paciente;
        this.horario = horario;
        this.medico = medico;
        this.observacao = observacao;
        this.cancelado = cancelado;
    }

    public int getIdAgendamento() {
        return idAgendamento;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public LocalDateTime getHorario() {
        return horario;
    }

    public String getHorarioFormatado() {
        return horario == null ? "" : horario.format(FORMATTER);
    }

    public String getHorarioInputFormatado() {
        return horario == null ? "" : horario.format(INPUT_FORMATTER);
    }

    public Medico getMedico() {
        return medico;
    }

    public String getObservacao() {
        return observacao;
    }

    public boolean isCancelado() {
        return cancelado;
    }

    public void setIdAgendamento(int idAgendamento) {
        this.idAgendamento = idAgendamento;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public void setHorario(LocalDateTime horario) {
        this.horario = horario;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public void setCancelado(boolean cancelado) {
        this.cancelado = cancelado;
    }

}
