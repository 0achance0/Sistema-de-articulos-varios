package com.tecnm.envios.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


public final class DBConnection {

    private static String server;
    private static String database;
    private static String user;
    private static String password;

    private DBConnection() {
    }

    // Método que pasa los valores de la vista de Login a la conexión de la base de datos para autenticar y autorizar
    public static void configure(String server, String database, String user, String password) {
        DBConnection.server = server;
        DBConnection.database = database;
        DBConnection.user = user;
        DBConnection.password = password;
    }

    // Este método es el que genera una conexión cuando es llamado
    public static Connection open() throws SQLException {
        if (server == null) {
            throw new SQLException("The connection has not been configured yet.");
        }
        String url = "jdbc:sqlserver://" + server + ";databaseName=" + database
                + ";encrypt=true;trustServerCertificate=true";
        return DriverManager.getConnection(url, user, password);
    }

    // Es para checar si la conexión se va a hacer de forma correcta usando un método auxiliar 'checkPermissions'
    // también valida que el servidor, la base, el usuario y la contraseña sean correctos
    public static void testConnection() throws SQLException {
        try (Connection con = open()) {
            checkPermissions(con);
        }
    }

    // Este es el método auxiliar que verifica los permisos que hay en las tablas y los procedimientos almacenados que tiene la db
    private static void checkPermissions(Connection con) throws SQLException {
        String sql = "SELECT "
                + "HAS_PERMS_BY_NAME('dbo.articulos', 'OBJECT', 'SELECT'), "
                + "HAS_PERMS_BY_NAME('dbo.articulos', 'OBJECT', 'DELETE'), "
                + "HAS_PERMS_BY_NAME('dbo.familias', 'OBJECT', 'SELECT'), "
                + "HAS_PERMS_BY_NAME('dbo.Sp_Mttoarticulos', 'OBJECT', 'EXECUTE')";
        String[] needed = { "SELECT on articulos", "DELETE on articulos",
                "SELECT on familias", "EXECUTE on Sp_Mttoarticulos" };

        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            StringBuilder missing = new StringBuilder();
            for (int i = 0; i < needed.length; i++) {
                if (rs.getInt(i + 1) != 1) { // 0 quiere decir que no tiene los permisos y el null también entra ahí
                    missing.append("- ").append(needed[i]).append("\n");
                }
            }
            if (missing.length() > 0) {
                throw new SQLException("Missing permissions (or the objects do not exist):\n" + missing);
            }
        }
    }

    // Cierra la conexión generada sin importar si hubo error o no
    public static void close(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
            }
        }
    }
}