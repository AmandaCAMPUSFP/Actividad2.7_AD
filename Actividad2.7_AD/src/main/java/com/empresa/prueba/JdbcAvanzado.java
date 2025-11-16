package com.empresa.prueba;

import com.empresa.util.ConexionPool;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/*Actividad 2.7 – Caso integrado
 * Insertamos empleados y proyectos, llamamos a un procedimiento
 * para asignar empleados a proyectos y realizamos una transacción
 * que incrementa salario y descuenta presupuesto.
 */
public class JdbcAvanzado {

    public static void main(String[] args) {

        // Obtenemos conexión del pool
        try (Connection conn = ConexionPool.getConnection()) {

            // --------------------
            // Insertar empleados con PreparedStatement
            // --------------------
            String sqlInsertEmpleado = "INSERT INTO empleados(nombre, salario) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsertEmpleado)) {
                ps.setString(1, "Pedro");
                ps.setDouble(2, 1700.00);
                ps.executeUpdate();

                ps.setString(1, "Lucia");
                ps.setDouble(2, 1900.00);
                ps.executeUpdate();
            }

            // --------------------
            // Insertar proyectos con PreparedStatement
            // --------------------
            String sqlInsertProyecto = "INSERT INTO proyectos(nombre, presupuesto) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsertProyecto)) {
                ps.setString(1, "Proyecto C");
                ps.setDouble(2, 15000.00);
                ps.executeUpdate();
            }

            // --------------------
            // Llamar al procedimiento almacenado para asignar empleado a proyecto
            // --------------------
            try (CallableStatement cs = conn.prepareCall("{CALL asignar_empleado(?, ?)}")) {
                cs.setInt(1, 1); // id empleado Ana
                cs.setInt(2, 1); // id proyecto A
                cs.execute();
            }

            // --------------------
            // Transacción: incrementar salario y descontar presupuesto
            // --------------------
            conn.setAutoCommit(false); // desactivamos autocommit
            try {
                // Incrementar salario de empleado (id 2 -> Luis)
                try (PreparedStatement psSalario = conn.prepareStatement(
                        "UPDATE empleados SET salario = salario + ? WHERE id = ?")) {
                    psSalario.setDouble(1, 200.00);
                    psSalario.setInt(2, 2);
                    psSalario.executeUpdate();
                }

                // Descontar presupuesto del proyecto (id 1 -> Proyecto A)
                try (PreparedStatement psPresupuesto = conn.prepareStatement(
                        "UPDATE proyectos SET presupuesto = presupuesto - ? WHERE id = ?")) {
                    psPresupuesto.setDouble(1, 200.00);
                    psPresupuesto.setInt(2, 1);
                    psPresupuesto.executeUpdate();
                }

                conn.commit(); // confirmamos la transacción
                System.out.println("Transacción completada correctamente.");

            } catch (SQLException e) {
                conn.rollback(); // si hay error, deshacemos todo
                System.out.println("⚠ Error en la transacción. Rollback ejecutado.");
            } finally {
                conn.setAutoCommit(true); // volvemos a autocommit
            }

            // --------------------
            // Mostrar estado final de empleados
            // --------------------
            System.out.println("\n---- EMPLEADOS ----");
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM empleados");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getInt("id") + " - " +
                            rs.getString("nombre") + " - " +
                            rs.getDouble("salario"));
                }
            }

            // --------------------
            // Mostrar estado final de proyectos
            // --------------------
            System.out.println("\n---- PROYECTOS ----");
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM proyectos");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getInt("id") + " - " +
                            rs.getString("nombre") + " - " +
                            rs.getDouble("presupuesto"));
                }
            }

            // --------------------
            // Mostrar estado final de asignaciones
            // --------------------
            System.out.println("\n---- ASIGNACIONES ----");
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM asignaciones");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getInt("id") + " - EmpleadoID: " +
                            rs.getInt("id_empleado") + " - ProyectoID: " +
                            rs.getInt("id_proyecto") + " - Fecha: " +
                            rs.getTimestamp("fecha"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
