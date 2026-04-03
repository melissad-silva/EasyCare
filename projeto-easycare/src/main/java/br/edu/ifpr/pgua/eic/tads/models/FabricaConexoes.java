package br.edu.ifpr.pgua.eic.tads.models;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import br.edu.ifpr.pgua.eic.tads.utils.Env;

public final class FabricaConexoes {

    private static final FabricaConexoes instance = new FabricaConexoes();

    private final String url;
    private final String user;
    private final String password;

    private FabricaConexoes() {
        this.url = buildJdbcUrl();
        this.user = Env.get("DB_USER");
        this.password = Env.get("DB_PASSWORD");
    }

    public static FabricaConexoes getInstance() {
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private String buildJdbcUrl() {
        String baseUrl = stripTrailingSlash(Env.get("DB_URL"));
        String dbName = Env.get("DB_NAME");
        return baseUrl + "/" + dbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";
    }

    private String stripTrailingSlash(String value) {
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}
