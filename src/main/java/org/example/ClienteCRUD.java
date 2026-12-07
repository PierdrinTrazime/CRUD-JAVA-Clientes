package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class ClienteCRUD {

    public void crearCliente() {
        Scanner sc = new Scanner(System.in);

        // 1. Validar NOMBRE (2 a 100 caracteres)
        System.out.print("Ingrese el nombre del cliente (2 a 100 caracteres): ");
        String nombre = sc.nextLine().trim();
        if (nombre.isEmpty() || nombre.length() < 2 || nombre.length() > 100) {
            System.err.println("Error en el campo NOMBRE: debe tener entre 2 y 100 caracteres.");
            return;
        }

        // 2. Validar DIRECCIÓN (5 a 150 caracteres)
        System.out.print("Ingrese la dirección del cliente (5 a 150 caracteres): ");
        String direccion = sc.nextLine().trim();
        if (direccion.isEmpty() || direccion.length() < 5 || direccion.length() > 150) {
            System.err.println("Error en el campo DIRECCIÓN: debe tener entre 5 y 150 caracteres.");
            return;
        }

        // 3. Normalizar y validar TELÉFONO (quita espacios y guiones)
        System.out.print("Ingrese el teléfono del cliente (8 a 15 dígitos): ");
        String telefono = sc.nextLine().replaceAll("[\\s-]+", "");
        if (!telefono.matches("\\d{8,15}")) {
            System.err.println("Error en el campo TELÉFONO: debe contener solo números (8 a 15 dígitos).");
            return;
        }

        // 4. Guardar en PostgreSQL
        String sql = "INSERT INTO clientes (nombre, direccion, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, direccion);
            ps.setString(3, telefono);

            if (ps.executeUpdate() > 0) {
                System.out.println("Cliente registrado correctamente.");
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar el cliente: " + e.getMessage());
        }
    }

    public Integer validarYBuscarId() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Ingrese el ID del cliente: ");
        String entrada = sc.nextLine().trim();

        int id;
        try {
            id = Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            if (entrada.matches("-?\\d+")) {
                System.err.println("Error (desborde): el número es demasiado grande. Ingrese un ID entre 1 y " + Integer.MAX_VALUE + ".");
            } else {
                System.err.println("Error (formato inválido): no se permiten letras ni símbolos. Ingrese solo números enteros positivos.");
            }
            return null;
        }

        if (id <= 0) {
            System.err.println("Error (valor no permitido): el ID debe ser mayor a 0 (no se admite cero ni negativos).");
            return null;
        }

        String sql = "SELECT id, nombre, direccion, telefono FROM clientes WHERE id = ?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Cliente encontrado -> ID: " + rs.getInt("id")
                        + " | Nombre: " + rs.getString("nombre")
                        + " | Dirección: " + rs.getString("direccion")
                        + " | Teléfono: " + rs.getString("telefono"));
                return id;
            } else {
                System.out.println("No existe ningún cliente registrado con el ID " + id + ".");
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar el cliente: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        ClienteCRUD crud = new ClienteCRUD();
        crud.validarYBuscarId();
    }
}