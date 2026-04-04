package br.edu.ifpr.pgua.eic.tads.models.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.edu.ifpr.pgua.eic.tads.models.Agendamento;
import br.edu.ifpr.pgua.eic.tads.models.FabricaConexoes;
import br.edu.ifpr.pgua.eic.tads.models.Medico;
import br.edu.ifpr.pgua.eic.tads.models.Paciente;

public class AgendaRepository {

    private final FabricaConexoes fabricaConexoes;

    public AgendaRepository() {
        this(FabricaConexoes.getInstance());
    }

    public AgendaRepository(FabricaConexoes fabricaConexoes) {
        this.fabricaConexoes = fabricaConexoes;
    }

    public Paciente cadastrarPaciente(String nome, String telefone, String email, String endereco, String senhaHash) {
        String sql = """
                INSERT INTO pacientes (nome, telefone, email, senha_hash, endereco)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, nome);
            statement.setString(2, telefone);
            statement.setString(3, email);
            statement.setString(4, senhaHash);
            statement.setString(5, endereco);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Paciente(keys.getInt(1), nome, telefone, email, endereco);
                }
            }

            throw new IllegalStateException("Nao foi possivel obter o ID do paciente cadastrado.");
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao cadastrar paciente no banco de dados.", e);
        }
    }

    public Paciente buscarPacientePorEmail(String email) {
        String sql = """
                SELECT id_paciente, nome, telefone, email, endereco
                FROM pacientes
                WHERE LOWER(email) = LOWER(?)
                """;

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapPaciente(resultSet);
                }
            }

            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar paciente por email no banco de dados.", e);
        }
    }

    public Paciente autenticarPaciente(String email, String senhaHash) {
        String sql = """
                SELECT id_paciente, nome, telefone, email, endereco
                FROM pacientes
                WHERE LOWER(email) = LOWER(?) AND senha_hash = ?
                """;

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);
            statement.setString(2, senhaHash);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapPaciente(resultSet);
                }
            }

            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao autenticar paciente no banco de dados.", e);
        }
    }

    public Paciente atualizarPaciente(int idPaciente, String nome, String telefone, String email,
                                      String endereco, String senhaHash) {
        String sqlSemSenha = """
                UPDATE pacientes
                SET nome = ?, telefone = ?, email = ?, endereco = ?
                WHERE id_paciente = ?
                """;
        String sqlComSenha = """
                UPDATE pacientes
                SET nome = ?, telefone = ?, email = ?, endereco = ?, senha_hash = ?
                WHERE id_paciente = ?
                """;

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     senhaHash == null ? sqlSemSenha : sqlComSenha)) {

            statement.setString(1, nome);
            statement.setString(2, telefone);
            statement.setString(3, email);
            statement.setString(4, endereco);
            if (senhaHash == null) {
                statement.setInt(5, idPaciente);
            } else {
                statement.setString(5, senhaHash);
                statement.setInt(6, idPaciente);
            }

            if (statement.executeUpdate() == 0) {
                return null;
            }

            return new Paciente(idPaciente, nome, telefone, email, endereco);
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao atualizar paciente no banco de dados.", e);
        }
    }

    public List<Medico> listarMedicos() {
        String sql = """
                SELECT id_medico, nome, especialidade
                FROM medicos
                ORDER BY nome
                """;

        List<Medico> medicos = new ArrayList<>();

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                medicos.add(mapMedico(resultSet));
            }

            return medicos;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar medicos no banco de dados.", e);
        }
    }

    public Medico buscarMedicoPorId(int idMedico) {
        String sql = """
                SELECT id_medico, nome, especialidade
                FROM medicos
                WHERE id_medico = ?
                """;

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idMedico);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapMedico(resultSet);
                }
            }

            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar medico no banco de dados.", e);
        }
    }

    public Agendamento criarAgendamento(Paciente paciente, Medico medico, LocalDateTime horario, String observacao) {
        String sql = """
                INSERT INTO agendamentos (id_paciente, id_medico, horario, observacao, cancelado)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, paciente.getIdPaciente());
            statement.setInt(2, medico.getId());
            statement.setTimestamp(3, Timestamp.valueOf(horario));
            statement.setString(4, observacao);
            statement.setBoolean(5, false);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Agendamento(keys.getInt(1), paciente, horario, medico, observacao, false);
                }
            }

            throw new IllegalStateException("Nao foi possivel obter o ID do agendamento criado.");
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao criar agendamento no banco de dados.", e);
        }
    }

    public Agendamento buscarAgendamentoPorId(int idAgendamento, int idPaciente) {
        String sql = """
                SELECT a.id_agendamento,
                       a.horario,
                       a.observacao,
                       a.cancelado,
                       p.id_paciente,
                       p.nome AS paciente_nome,
                       p.telefone,
                       p.email,
                       p.endereco,
                       m.id_medico,
                       m.nome AS medico_nome,
                       m.especialidade
                FROM agendamentos a
                JOIN pacientes p ON p.id_paciente = a.id_paciente
                JOIN medicos m ON m.id_medico = a.id_medico
                WHERE a.id_agendamento = ? AND a.id_paciente = ?
                """;

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idAgendamento);
            statement.setInt(2, idPaciente);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapAgendamento(resultSet);
                }
            }

            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar agendamento no banco de dados.", e);
        }
    }

    public boolean atualizarAgendamento(int idAgendamento, int idPaciente, int idMedico,
                                        LocalDateTime horario, String observacao) {
        String sql = """
                UPDATE agendamentos
                SET id_medico = ?, horario = ?, observacao = ?
                WHERE id_agendamento = ? AND id_paciente = ? AND cancelado = ?
                """;

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idMedico);
            statement.setTimestamp(2, Timestamp.valueOf(horario));
            statement.setString(3, observacao);
            statement.setInt(4, idAgendamento);
            statement.setInt(5, idPaciente);
            statement.setBoolean(6, false);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao atualizar agendamento no banco de dados.", e);
        }
    }

    public boolean cancelarAgendamento(int idAgendamento, int idPaciente) {
        String sql = """
                UPDATE agendamentos
                SET cancelado = ?
                WHERE id_agendamento = ? AND id_paciente = ?
                """;

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBoolean(1, true);
            statement.setInt(2, idAgendamento);
            statement.setInt(3, idPaciente);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao cancelar agendamento no banco de dados.", e);
        }
    }

    public List<Agendamento> listarPorPaciente(int idPaciente) {
        String sql = """
                SELECT a.id_agendamento,
                       a.horario,
                       a.observacao,
                       a.cancelado,
                       p.id_paciente,
                       p.nome AS paciente_nome,
                       p.telefone,
                       p.email,
                       p.endereco,
                       m.id_medico,
                       m.nome AS medico_nome,
                       m.especialidade
                FROM agendamentos a
                JOIN pacientes p ON p.id_paciente = a.id_paciente
                JOIN medicos m ON m.id_medico = a.id_medico
                WHERE a.id_paciente = ?
                ORDER BY a.horario
                """;

        List<Agendamento> lista = new ArrayList<>();

        try (Connection connection = fabricaConexoes.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idPaciente);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    lista.add(mapAgendamento(resultSet));
                }
            }

            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar agendamentos do paciente no banco de dados.", e);
        }
    }

    private Medico mapMedico(ResultSet resultSet) throws SQLException {
        return new Medico(
                resultSet.getInt("id_medico"),
                resultSet.getString("nome"),
                resultSet.getString("especialidade"));
    }

    private Paciente mapPaciente(ResultSet resultSet) throws SQLException {
        return new Paciente(
                resultSet.getInt("id_paciente"),
                resultSet.getString("nome"),
                resultSet.getString("telefone"),
                resultSet.getString("email"),
                resultSet.getString("endereco"));
    }

    private Agendamento mapAgendamento(ResultSet resultSet) throws SQLException {
        Paciente paciente = new Paciente(
                resultSet.getInt("id_paciente"),
                resultSet.getString("paciente_nome"),
                resultSet.getString("telefone"),
                resultSet.getString("email"),
                resultSet.getString("endereco"));

        Medico medico = new Medico(
                resultSet.getInt("id_medico"),
                resultSet.getString("medico_nome"),
                resultSet.getString("especialidade"));

        return new Agendamento(
                resultSet.getInt("id_agendamento"),
                paciente,
                resultSet.getTimestamp("horario").toLocalDateTime(),
                medico,
                resultSet.getString("observacao"),
                resultSet.getBoolean("cancelado"));
    }
}
