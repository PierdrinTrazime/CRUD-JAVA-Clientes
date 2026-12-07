package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {

        Main app = new Main();

        for (int i = 1; i <= 100; i++) {

            System.out.println("Por favor elija acción a ejecutar");
            System.out.println("menu: 1 Crear, 2 Editar, 3 Leer, 4 Borrar");
            Scanner sc = new Scanner(System.in);
            String opcion = sc.nextLine();

            switch (opcion) {
                case "1" -> app.crear();
                case "2" -> app.editar();
                case "3" -> app.leer();
                case "4" -> app.borrar();
                default -> System.out.println("Opción no válida. Intente nuevamente.");
            }

        }
    }

    public void crear() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Ingrese el nombre del llavero (máx. 50 caracteres): ");
        String nombre = sc.nextLine().trim();

        System.out.print("Ingrese el estado (ej. Nuevo, Usado): ");
        String estado = sc.nextLine().trim();

        String meGusta;
        do {
            System.out.print("¿Te gusta? (SI/NO): ");
            meGusta = sc.nextLine().trim().toUpperCase();
        } while (!meGusta.equals("SI") && !meGusta.equals("NO"));

        String sql = "INSERT INTO llaveros (nombre, estado, me_gusta) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, estado);
            ps.setString(3, meGusta);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("Llavero registrado correctamente.");
            }

        } catch (SQLException e) {
            System.err.println("Error al insertar el llavero: " + e.getMessage());
        }
    }

    public void editar() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Ingrese el ID del llavero a editar: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.err.println("ID inválido. Debe ingresar un número entero.");
            return;
        }

        System.out.print("Ingrese el nuevo nombre (máx. 50 caracteres): ");
        String nombre = sc.nextLine().trim();

        System.out.print("Ingrese el nuevo estado (ej. Nuevo, Usado): ");
        String estado = sc.nextLine().trim();

        String meGusta;
        do {
            System.out.print("¿Te gusta? (SI/NO): ");
            meGusta = sc.nextLine().trim().toUpperCase();
        } while (!meGusta.equals("SI") && !meGusta.equals("NO"));

        String sql = "UPDATE llaveros SET nombre = ?, estado = ?, me_gusta = ? WHERE id = ?";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, estado);
            ps.setString(3, meGusta);
            ps.setInt(4, id);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("Llavero actualizado correctamente.");
            } else {
                System.out.println("No se encontró ningún llavero con el ID " + id + ".");
            }

        } catch (SQLException e) {
            System.err.println("Error al editar el llavero: " + e.getMessage());
        }
    }

    public void borrar() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Ingrese el ID del llavero a borrar: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.err.println("ID inválido. Debe ingresar un número entero.");
            return;
        }

        String sql = "DELETE FROM llaveros WHERE id = ?";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("Llavero eliminado correctamente.");
            } else {
                System.out.println("No se encontró ningún llavero con el ID " + id + ".");
            }

        } catch (SQLException e) {
            System.err.println("Error al borrar el llavero: " + e.getMessage());
        }
    }

    public void leer() {
        String sql = "SELECT id, nombre, estado, fecha, me_gusta FROM llaveros ORDER BY id ASC";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- LISTA DE LLAVEROS ---");
            System.out.printf("%-4s | %-25s | %-15s | %-20s | %-8s%n",
                    "ID", "NOMBRE", "ESTADO", "FECHA", "ME GUSTA");
            System.out.println("--------------------------------------------------------------------------------");

            boolean hayRegistros = false;
            while (rs.next()) {
                hayRegistros = true;
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String estado = rs.getString("estado");
                String fecha = rs.getTimestamp("fecha").toString();
                String meGusta = rs.getString("me_gusta");

                System.out.printf("%-4d | %-25s | %-15s | %-20s | %-8s%n",
                        id, nombre, estado, fecha, meGusta);
            }

            if (!hayRegistros) {
                System.out.println("No hay llaveros registrados.");
            }
            System.out.println();

        } catch (SQLException e) {
            System.err.println("Error al leer los llaveros: " + e.getMessage());
        }
    }
    public static void probarConexion() {
        try (Connection conn = ConexionDB.conectar()) {
            System.out.println("Conexión exitosa a PostgreSQL.");
        } catch (SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }
    }


}
