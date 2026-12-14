package com.example.entrelibros.config;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "Nkj2404170917.";
    private static final String SERVICIO = "y9hd53reb7x418r9_low";
    private static final String WALLET = "C:/Users/josem/OneDrive/Documentos/oppea/ET_DSY1102/Wallet_Y9HD53REB7X418R9";

    public static Connection conn() throws SQLException {
        System.setProperty("oracle.net.tns_admin", WALLET);
        String url = "jdbc:oracle:thin:@" + SERVICIO;
        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }
}
