package com.example.demo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;

@Controller
public class KronosMapping {
	
	
	
	@GetMapping("/home")
	public static String main_get(HttpSession session, Model model) {
		Integer id = (Integer) session.getAttribute("idUsuario");
		try {
			if(id!= null) {
				String name = Database.ver_table_channel(id);
				model.addAttribute("name",name);
			}
		} catch (SQLException e) {
			model.addAttribute("name","Visitante");
		}
		if(id !=null) {
			try(
				Connection conn = Database.connect();
				PreparedStatement ps = conn.prepareStatement("SELECT * FROM usuario");
				ResultSet rs = ps.executeQuery();
			) {
				while(rs.next()) {
					Integer id_db = (Integer) rs.getInt("id");
					String usuario_db = rs.getString("usuario");
					if (id_db.equals(id)) {
						model.addAttribute("usuario",usuario_db);
					}
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}else {
			model.addAttribute("usuario","Visitante");
		}
		try(
			Connection conn = Database.connect_videos();
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM videos");
			ResultSet rs = ps.executeQuery();
		){
			List<Map<String,String>> videos = new ArrayList<>();
			while(rs.next()) {
				Map <String,String> video = new HashMap<>();
				video.put("id", rs.getString("id"));
				video.put("url", rs.getString("URL"));
				video.put("titulo", rs.getString("Titulo"));
				video.put("descricao", rs.getString("descricao"));
				videos.add(video);
			}
			model.addAttribute("videos",videos);
		}catch(SQLException e) {
			e.printStackTrace();
		}
		return "home";
	}
	@GetMapping("/login")
	public static String login_get() {
		
		return "login";
	}
	@PostMapping("/login")
	public static String login_post(Model model, HttpSession session, @RequestParam String usuario, @RequestParam String senha) {
		try(
			Connection conn = Database.connect();
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM usuario");
			ResultSet rs = ps.executeQuery();
		){
			while(rs.next()) {
				String usuario_db = rs.getString("usuario");
				String senha_db = rs.getString("senha");
				if(usuario_db.equals(usuario) && senha_db.equals(senha)) {
					Integer id = (Integer) rs.getInt("id");
					session.setAttribute("idUsuario", id);
					return "redirect:/home";
				}
			}
		}catch(Exception e) {
			e.printStackTrace();
		}

		return "login";
	}
	
	@GetMapping("/cadastro")
	public static String cadastro_get() {
		
		return "cadastro";
	}
	@PostMapping("/cadastro")
	public static String cadastro_post(HttpSession session,@RequestParam String nome,@RequestParam String usuario, @RequestParam String email, @RequestParam String senha) throws SQLException {
		Connection conn = Database.connect();
		PreparedStatement ps = conn.prepareStatement("INSERT INTO usuario (nome,usuario,email,senha) VALUES (?,?,?,?)");
		ps.setString(1,nome);
		ps.setString(2,usuario);
		ps.setString(3,email);
		ps.setString(4,senha);
		ps.executeUpdate();
		Integer idUsuario;
			try(
				Connection connn = Database.connect();
				PreparedStatement pss = conn.prepareStatement("SELECT * FROM usuario WHERE usuario = ?");
				
			){
				pss.setString(1, usuario);
				ResultSet rss = pss.executeQuery();
				while(rss.next()) {
					idUsuario = (Integer) session.getAttribute("idUsuario");
					conn = Database.like_ver_conn();
					ps = conn.prepareStatement("INSERT INTO canal (id_user,titulo) VALUES (?,?)");
					ps.setInt(1,idUsuario);
					ps.setString(2,usuario);
					ps.executeUpdate();
					conn.close();
					connn.close();
				}
			}catch(SQLException e) {
				e.printStackTrace();
			}
		
		return "redirect:/login";
	}
	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.setAttribute("idUsuario",null);
		return "redirect:/home";
	}
	// add videos - get - post 
	@GetMapping("/addvideos")
	public static String add_videos_get(HttpSession session) throws SQLException {

	    Integer user_id = (Integer) session.getAttribute("idUsuario");

	    if (user_id == null) {
	        return "redirect:/home";
	    }else{
	        return "add_videos";
	    }
	}
	@PostMapping("/addvideos")
	public static String add_videos_post(HttpSession session,@RequestParam String URL, @RequestParam String Titulo, @RequestParam String Descricao) throws SQLException {
		Integer user_id = (Integer) session.getAttribute("idUsuario");
		String nome = "";
		try (
			    Connection conn = Database.connect();
			    PreparedStatement ps = conn.prepareStatement(
			        "SELECT usuario FROM usuario WHERE id = ?"
			    )
			) {
			    ps.setInt(1, user_id);

			    try (ResultSet rs = ps.executeQuery()) {
			        if (rs.next()) {
			            nome = rs.getString("usuario");
			        }
			    }
			}
		
		if(user_id!=null) {
			Connection conn = Database.connect_videos();
			PreparedStatement ps = conn.prepareStatement("INSERT INTO videos (URL, Titulo,Descricao,id_user,username) VALUES (?,?,?,?,?)");
			ps.setString(1,URL);
			ps.setString(2, Titulo);
			ps.setString(3, Descricao);
			ps.setInt(4, user_id);
			ps.setString(5, nome);
			ps.executeUpdate();
			conn.close();
		}
		return "redirect:/home";
	}
	@GetMapping("/editvideos/{id}")
	public String edit_videos_get(HttpSession session,@PathVariable Integer id, Model model) {
		Integer user_id = (Integer) session.getAttribute("idUsuario");
		if(user_id != null) {
			//if(user_id == 5) {
			    try (
			        Connection conn = Database.connect_videos();
			        PreparedStatement ps = conn.prepareStatement(
			            "SELECT * FROM videos WHERE id = ?"
			        );
			    ) {
		
			        ps.setInt(1, id);
		
			        try (ResultSet rs = ps.executeQuery()) {
		
			            if (rs.next()) {
			                model.addAttribute("titulo", rs.getString("Titulo"));
			                model.addAttribute("url", rs.getString("URL"));
			                model.addAttribute("descricao", rs.getString("Descricao"));
			                model.addAttribute("id", id);
			            }
		
			        }
		
			        return "edit_videos";
		
			    } catch (SQLException e) {
			        return "redirect:/home";
			    }
			//}
		}
	    return "redirect:/home";
	}
	@PostMapping("/editvideos/{id}")
	public String edit_videos_post(HttpSession session,@PathVariable Integer id,@RequestParam String URL,@RequestParam String Titulo,@RequestParam String Descricao, Model model) throws SQLException {
		Integer user_id = (Integer) session.getAttribute("idUsuario");
		if(user_id != null) {
			//if(user_id == 5) {
				Connection conn = Database.connect_videos();
				PreparedStatement ps = conn.prepareStatement("UPDATE videos SET URL = ?, Titulo = ?,Descricao = ? WHERE id = ?");
				ps.setString(1,URL);
				ps.setString(2, Titulo);
				ps.setString(3, Descricao);
				ps.setInt(4, id);
				ps.executeUpdate();
				conn.close();
			}
		//}
		return "redirect:/home";
	}
	@GetMapping("/deletevideos/{id}")
	public String edit_videos_post(HttpSession session, @PathVariable Integer id) throws SQLException {
		Integer user_id = (Integer) session.getAttribute("idUsuario");
		if(user_id!=null) {
			if(user_id == 5) {
				Connection conn = Database.connect_videos();
				PreparedStatement ps = conn.prepareStatement("DELETE FROM videos WHERE id = ?");
				ps.setInt(1, id);
				ps.executeUpdate();
				conn.close();
			}
		}
		return "redirect:/home";
	}
	@GetMapping("/video/{id}")
	public String video_get(Model model,HttpSession session,@PathVariable Integer id) throws SQLException {
		try (
		        Connection conn = Database.connect_videos();
		        PreparedStatement update = conn.prepareStatement("""
		            UPDATE videos
		            SET views = views + 1
		            WHERE id = ?
		        """);
		    ) {
		        update.setInt(1, id);
		        update.executeUpdate();
		    }
		Integer user_id = (Integer) session.getAttribute("idUsuario");
		try(
			Connection conn = Database.connect_videos();
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM videos WHERE id =?");
		) {
			ps.setInt(1,id);
			ResultSet rs = ps.executeQuery();
			while(rs.next()) {
				Integer id_db = (Integer) rs.getInt("id");
				String url = rs.getString("URL");
				String titulo = rs.getString("Titulo");
				String descricao = rs.getString("Descricao");
				String likes = rs.getString("likes");
				String views = rs.getString("views");
				String data = rs.getString("data");
				String id_user = rs.getString("id_user");
				String username = rs.getString("username");
				if (id_db.equals(id)) {
					model.addAttribute("url",url);
					model.addAttribute("titulo",titulo);
					model.addAttribute("descricao",descricao);
					model.addAttribute("likes",likes);
					model.addAttribute("views",views);
					model.addAttribute("data",data);
					model.addAttribute("id_user",id_user);
					model.addAttribute("username",username);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return "video";
	}
	@PostMapping("/video/like/{id}")
	@ResponseBody
	public String likeVideo(HttpSession session, @PathVariable int id) throws SQLException {

	    Integer idUsuario = (Integer) session.getAttribute("idUsuario");

	    if (idUsuario == null) {
	        return "LOGIN";
	    }

	    // Verifica se o usuário já curtiu o vídeo
	    try (
	        Connection connLike = Database.like_ver_conn();
	        PreparedStatement ps = connLike.prepareStatement("""
	            SELECT 1
	            FROM like_ver
	            WHERE id_video = ? AND id_user = ?
	        """);
	    ) {

	        ps.setInt(1, id);
	        ps.setInt(2, idUsuario);

	        ResultSet rs = ps.executeQuery();

	        // Ainda não curtiu
	        if (!rs.next()) {

	            try (PreparedStatement insert = connLike.prepareStatement("""
	                    INSERT INTO like_ver (id_user, id_video)
	                    VALUES (?, ?)
	                """)) {

	                insert.setInt(1, idUsuario);
	                insert.setInt(2, id);
	                insert.executeUpdate();
	            }

	            try (
	                Connection connVideos = Database.connect_videos();
	                PreparedStatement update = connVideos.prepareStatement("""
	                    UPDATE videos
	                    SET likes = likes + 1
	                    WHERE id = ?
	                """)
	            ) {

	                update.setInt(1, id);
	                update.executeUpdate();

	                try (PreparedStatement select = connVideos.prepareStatement("""
	                        SELECT likes
	                        FROM videos
	                        WHERE id = ?
	                    """)) {

	                    select.setInt(1, id);

	                    try (ResultSet rsLikes = select.executeQuery()) {
	                        rsLikes.next();
	                        return String.valueOf(rsLikes.getInt("likes"));
	                    }
	                }
	            }

	        } else {

	            // Remove o like
	            try (PreparedStatement delete = connLike.prepareStatement("""
	                    DELETE FROM like_ver
	                    WHERE id_video = ? AND id_user = ?
	                """)) {

	                delete.setInt(1, id);
	                delete.setInt(2, idUsuario);
	                delete.executeUpdate();
	            }

	            try (
	                Connection connVideos = Database.connect_videos();
	                PreparedStatement update = connVideos.prepareStatement("""
	                    UPDATE videos
	                    SET likes = likes - 1
	                    WHERE id = ?
	                """)
	            ) {

	                update.setInt(1, id);
	                update.executeUpdate();

	                try (PreparedStatement select = connVideos.prepareStatement("""
	                        SELECT likes
	                        FROM videos
	                        WHERE id = ?
	                    """)) {

	                    select.setInt(1, id);

	                    try (ResultSet rsLikes = select.executeQuery()) {
	                        rsLikes.next();
	                        return String.valueOf(rsLikes.getInt("likes"));
	                    }
	                }
	            }
	        }
	    }
	}
	@GetMapping("/addchannel")
	public static String add_channel_get(HttpSession session) {
		Integer user_id = (Integer) session.getAttribute("idUsuario");
		if(user_id != null) {
			return "add_channel";
		}else {
			return "redirect:/home";
		}
	}
	@PostMapping("/addchannel")
	public static String add_channel_get(HttpSession session,@RequestParam String banner, @RequestParam String imagem_perfil, @RequestParam String titulo, @RequestParam String descricao) throws SQLException {
		Integer user_id = (Integer) session.getAttribute("idUsuario");
		Connection conn = Database.connect_channel();
		PreparedStatement ps = conn.prepareStatement("INSERT INTO canal (id_user,banner,imagem_perfil,titulo,descricao) VALUES (?,?,?,?,?)");
		ps.setInt(1,user_id);
		ps.setString(2,banner);
		ps.setString(3, imagem_perfil);
		ps.setString(4, titulo);
		ps.setString(5, descricao);
		ps.executeUpdate();
		conn.close();
			
		return "redirect:/home";
	}
	@GetMapping("/editchannel/{id}")
	public static String edit_channel_get(HttpSession session, @PathVariable int id, Model model) throws SQLException {
		Integer user_id = (Integer) session.getAttribute("idUsuario");
		if(user_id != null && user_id == id) {
			Connection conn = Database.connect_channel();

			PreparedStatement ps = conn.prepareStatement(
			    "SELECT * FROM canal WHERE id_user = ?"
			);

			ps.setInt(1, user_id);

			ResultSet rs = ps.executeQuery();
			if ((rs.next())) {
			    
			    model.addAttribute("banner",rs.getString("banner"));
			    model.addAttribute("imagem_perfil",rs.getString("imagem_perfil"));
			    model.addAttribute("titulo",rs.getString("titulo"));
			    model.addAttribute("descricao",rs.getString("descricao"));
			    
			    return "edit_channel";
			}else {
				return "redirect:/home";
			}
		}else {
			return "redirect:/home";
		}
	}
	@PostMapping("/editchannel/{id}")
	public static String edit_channel_post(HttpSession session,@RequestParam String banner, @RequestParam String imagem_perfil, @RequestParam String titulo, @RequestParam String descricao,@PathVariable int id) throws SQLException {
		Connection conn = Database.connect_channel();

	    PreparedStatement ps = conn.prepareStatement(
	        "UPDATE canal SET banner = ?, imagem_perfil = ?, titulo = ?, descricao = ? WHERE id_user = ?"
	    );

	    ps.setString(1, banner);
	    ps.setString(2, imagem_perfil);
	    ps.setString(3, titulo);
	    ps.setString(4, descricao);
	    ps.setInt(5, id);

	    ps.executeUpdate();

	    ps.close();
	    conn.close();

	    return "redirect:/channel/" + id;
	}
	@GetMapping("/channel")
	public String channel_own_get(Model model,HttpSession session) throws SQLException {
		Integer user_id = (Integer) session.getAttribute("idUsuario");

		Connection conn = Database.connect_channel();

		PreparedStatement ps = conn.prepareStatement(
		    "SELECT * FROM canal WHERE id_user = ?"
		);

		ps.setInt(1, user_id);

		ResultSet rs = ps.executeQuery();
		if ((rs.next()) && (user_id!=null)) {
		    
		    model.addAttribute("banner",rs.getString("banner"));
		    model.addAttribute("imagem_perfil",rs.getString("imagem_perfil"));
		    model.addAttribute("titulo",rs.getString("titulo"));
		    model.addAttribute("descricao",rs.getString("descricao"));
		    
		    return "channel";
		}else {
			return "redirect:/home";
		}
		
	}
	@GetMapping("/channel/{id}")
	public String channel_get(Model model,HttpSession session, @PathVariable int id) throws SQLException {
		Integer user_id = id;

		Connection conn = Database.connect_channel();

		PreparedStatement ps = conn.prepareStatement(
		    "SELECT * FROM canal WHERE id_user = ?"
		);

		ps.setInt(1, user_id);

		ResultSet rs = ps.executeQuery();
		if (rs.next()) {
		    
		    model.addAttribute("banner",rs.getString("banner"));
		    model.addAttribute("imagem_perfil",rs.getString("imagem_perfil"));
		    model.addAttribute("titulo",rs.getString("titulo"));
		    model.addAttribute("descricao",rs.getString("descricao"));
		    
		    return "channel";
		}else {
			return "redirect:/home";
		}
		
	}
	
	
}
