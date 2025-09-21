package com.cine.dao;

import com.cine.model.Cartelera;
import com.cine.model.Genero;
import com.cine.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase DAO para operaciones CRUD en la tabla Cartelera
 */
public class CarteleraDAO {

    // Consultas SQL
    private static final String INSERT_SQL = "INSERT INTO Cartelera (titulo, director, anio, duracion, genero) VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_SQL = "SELECT * FROM Cartelera ORDER BY titulo";

    private static final String COUNT_BY_ID_SQL = "SELECT COUNT(*) FROM Cartelera WHERE id = ?";


    public Integer insertar(Cartelera cartelera) throws SQLException {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet generatedKeys = null;

        try {
            connection = DatabaseConnection.getConnection();
            statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);

            statement.setString(1, cartelera.getTitulo());
            statement.setString(2, cartelera.getDirector());
            statement.setInt(3, cartelera.getAnio());
            statement.setInt(4, cartelera.getDuracion());
            statement.setString(5, cartelera.getGenero().getNombre());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Error al insertar la película, no se afectaron filas");
            }

            generatedKeys = statement.getGeneratedKeys();
            if (generatedKeys.next()) {
                Integer id = generatedKeys.getInt(1);
                cartelera.setId(id);
                DatabaseConnection.commit(connection);
                return id;
            } else {
                throw new SQLException("Error al insertar la película, no se obtuvo el ID");
            }

        } catch (SQLException e) {
            DatabaseConnection.rollback(connection);
            throw e;
        } finally {
            if (generatedKeys != null)
                generatedKeys.close();
            if (statement != null)
                statement.close();
            DatabaseConnection.closeConnection(connection);
        }
    }

    public List<Cartelera> obtenerTodas() throws SQLException {
        List<Cartelera> peliculas = new ArrayList<>();
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseConnection.getConnection();
            statement = connection.prepareStatement(SELECT_ALL_SQL);
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                peliculas.add(mapearResultSet(resultSet));
            }

            DatabaseConnection.commit(connection);

        } catch (SQLException e) {
            DatabaseConnection.rollback(connection);
            throw e;
        } finally {
            if (resultSet != null)
                resultSet.close();
            if (statement != null)
                statement.close();
            DatabaseConnection.closeConnection(connection);
        }

        return peliculas;
    }

    /**
     * Verifica si existe una película con el ID especificado
     * 
     * @param id el ID a verificar
     * @return true si existe, false en caso contrario
     * @throws SQLException si ocurre un error en la base de datos
     */
    public boolean existeId(Integer id) throws SQLException {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DatabaseConnection.getConnection();
            statement = connection.prepareStatement(COUNT_BY_ID_SQL);
            statement.setInt(1, id);
            resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }

            return false;

        } finally {
            if (resultSet != null)
                resultSet.close();
            if (statement != null)
                statement.close();
            DatabaseConnection.closeConnection(connection);
        }
    }

    private Cartelera mapearResultSet(ResultSet resultSet) throws SQLException {
        Cartelera cartelera = new Cartelera();
        cartelera.setId(resultSet.getInt("id"));
        cartelera.setTitulo(resultSet.getString("titulo"));
        cartelera.setDirector(resultSet.getString("director"));
        cartelera.setAnio(resultSet.getInt("anio"));
        cartelera.setDuracion(resultSet.getInt("duracion"));
        cartelera.setGenero(Genero.fromString(resultSet.getString("genero")));
        cartelera.setFechaRegistro(resultSet.getTimestamp("fecha_registro"));
        cartelera.setFechaActualizacion(resultSet.getTimestamp("fecha_actualizacion"));
        return cartelera;
    }
}