package com.example.entrelibros.config;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "DUOCET_DSY1102";
    private static final String SERVICIO = "y9hd53reb7x418r9_low";
    private static final String WALLET = "C:\\Users\\benja\\IdeaProjects\\EntreLibros\\Wallet_Y9HD53REB7X418R9";

    public static Connection conn() throws SQLException {
        System.setProperty("oracle.net.tns_admin", WALLET);
        String url = "jdbc:oracle:thin:@" + SERVICIO;
        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }
}
