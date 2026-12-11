package com.example.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

	public static Connection connect() throws SQLException {
		return DriverManager.getConnection("jdbc:sqlite:banco.db");		
	}
	
	public static void createTable() throws SQLException {
		Connection conn = connect();
		Statement stmt = conn.createStatement();
		stmt.execute(""" 
				CREATE TABLE IF NOT EXISTS videos(
					id INTEGER PRIMARY KEY AUTOINCREMENT,
					URL TEXT,
					Titulo TEXT, 
					Descricao TEXT
				)
		""");
	}
	public static void createTableChannel() throws SQLException {
		Connection conn = connect();
		Statement stmt = conn.createStatement();
		stmt.execute(""" 
				CREATE TABLE IF NOT EXISTS channel(
					id INTEGER PRIMARY KEY AUTOINCREMENT,
					User TEXT,
					Descricao TEXT, 
				    Fotodeperfil TEXT,
				    banner TEXT
				)
		""");
	}
	public static Connection connect_videos() throws SQLException {
		return DriverManager.getConnection("jdbc:sqlite:videos.db");		
	}
	public static String ver_table_channel(Integer id) throws SQLException {

	    try (
	        Connection conn = like_ver_conn();
	        PreparedStatement ps = conn.prepareStatement(
	            "SELECT titulo FROM canal WHERE id_user = ?"
	        )
	    ) {

	        ps.setInt(1, id);

	        try (ResultSet rs = ps.executeQuery()) {

	            if (rs.next()) {
	                return rs.getString("titulo");
	            }

	            return null;
	        }
	    }
	}
	public static Connection connect_channel() throws SQLException {
	    Connection conn = DriverManager.getConnection("jdbc:sqlite:banco.db");

	    try (Statement stmt = conn.createStatement()) {
	        stmt.execute("PRAGMA busy_timeout = 10000");
	    }

	    return conn;
	}
	public static void createTableVideo() throws SQLException {
		Connection conn = connect_videos();
		Statement stmt = conn.createStatement();
		stmt.execute(""" 
				CREATE TABLE IF NOT EXISTS videos(
					id INTEGER PRIMARY KEY AUTOINCREMENT,
					URL TEXT,
					Titulo TEXT, 
					Descricao TEXT
				)
		""");
	}
	public static void updateVideosTable() throws SQLException {
	    Connection conn = connect_videos();
	    Statement stmt = conn.createStatement();

	    stmt.execute("ALTER TABLE videos ADD COLUMN id_user INTEGER");
	    stmt.execute("ALTER TABLE videos ADD COLUMN username TEXT");

	    stmt.close();
	    conn.close();
	}
	public static Connection like_ver_conn() throws SQLException {
		return DriverManager.getConnection("jdbc:sqlite:canal.db");		
	}
	public static void prov() throws SQLException {
		Connection conn = like_ver_conn();
		Statement stmt = conn.createStatement();
		stmt.execute("""
				CREATE TABLE IF NOT EXISTS canal(
					id INTEGER PRIMARY KEY AUTOINCREMENT,
					id_user INTEGER,
					banner TEXT,
					imagem_perfil TEXT,
					titulo TEXT, 
					descricao TEXT
				)
		""");
	}
	//criar site de cadastro de canal
	//criar canal com id do usuario
	//no lugar do canal criado mostrar canal
	//mostrar imagem do canal, banner titulo e descricao
	//fazer videos pegarem o id do canal quando criados
	//fazer videos com botão do canal nas info dos videos
}
