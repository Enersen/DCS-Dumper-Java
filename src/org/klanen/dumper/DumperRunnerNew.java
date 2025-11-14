package org.klanen.dumper;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Properties;

public class DumperRunnerNew {
	public ArrayList<DumperContentObject> dco = new ArrayList<>();
	public DumperDbHandler db = null;
	public Properties mp = null;
	public Properties sp = null;
	public Statement dbStatement = null;

	public int Go() {
		loadEzContentObjectsRaw();
		// loadEzContentObjectsDetailsComplete();
		cleanData();
		if (Integer.parseInt(mp.getProperty("general.debug")) >= 1) {
			printEzContentObjects();
		}
		return 1;
	}
	
	public void cleanData() {		
	    for (int i = 0; i < dco.size(); i++) {
	        DumperContentObject obj = dco.get(i);
	        // Handle ingress and body
	        String ingress = obj.getIngress();
	        // ingress = ingress.replace("<section xmlns:image=\"http://ez.no/namespaces/ezpublish3/image/\" xmlns:xhtml=\"http://ez.no/namespaces/ezpublish3/xhtml/\" xmlns:custom=\"http://ez.no/namespaces/ezpublish3/custom/\">", "<ingress>\n");
	        // ingress = ingress.replace("<section xmlns[^>]*?>", "<ingress>\n");
	        ingress = ingress.replace("<section xmlns=\"http://docbook.org/ns/docbook\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" xmlns:ezxhtml=\"http://ez.no/xmlns/ezpublish/docbook/xhtml\" xmlns:ezcustom=\"http://ez.no/xmlns/ezpublish/docbook/custom\" version=\"5.0-variant ezpublish-1.0\">", "<ingress>");
	        ingress = ingress.replace("</section>\n", "</ingress>");
        	ingress = ingress.replaceAll("<section>", "<p>");
        	ingress = ingress.replaceAll("</section>", "</p>");
        	ingress = ingress.replaceAll("<header>", "<h1>");
        	ingress = ingress.replaceAll("</header>", "</h1>");
        	ingress = ingress.replaceAll("<emphasize>", "<b>");
        	ingress = ingress.replaceAll("</emphasize>", "</b>");
        	ingress = ingress.replaceAll("<strong>", "");
        	ingress = ingress.replaceAll("</strong>", "");
        	ingress = ingress.replaceAll("<para>", "<p>");
        	ingress = ingress.replace("<paragraph xmlns:tmp=\"http://ez.no/namespaces/ezpublish3/temporary/\">", "<p>");
        	ingress = ingress.replaceAll("</para>", "</p>\n");
        	ingress = ingress.replace("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n", "");
        	ingress = ingress.replaceAll("<embed[^>]*?/>", "Bilde ikke i arkiv.");
        	ingress = ingress.replaceAll("<link[^>]*?>", "");
        	ingress = ingress.replaceAll("</link>", "");
        	ingress = ingress.replaceAll("<line[^>]*?>", "");
        	ingress = ingress.replaceAll("</line>", "");
            for (int ii = 0; ii < ingress.length(); ii++) {
            }
            obj.setIngress(ingress);
        	System.out.println(obj.getIngress());
	        System.out.println("================================================");
	        String body = obj.getBody();
	        // body = body.replace("<section xmlns:image=\"http://ez.no/namespaces/ezpublish3/image/\" xmlns:xhtml=\"http://ez.no/namespaces/ezpublish3/xhtml/\" xmlns:custom=\"http://ez.no/namespaces/ezpublish3/custom/\">", "<body>\n");
	        // body = body.replace("<section xmlns[^>]*?>", "<body>\n");
	        body = body.replace("<section xmlns=\"http://docbook.org/ns/docbook\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" xmlns:ezxhtml=\"http://ez.no/xmlns/ezpublish/docbook/xhtml\" xmlns:ezcustom=\"http://ez.no/xmlns/ezpublish/docbook/custom\" version=\"5.0-variant ezpublish-1.0\">", "<body>");
	        body = body.replace("</section>\n", "</body>");
        	body = body.replaceAll("<section>", "<p>");
        	body = body.replaceAll("</section>", "</p>");
        	body = body.replaceAll("<header>", "<h1>");
        	body = body.replaceAll("</header>", "</h1>");
        	body = body.replaceAll("<emphasize>", "<b>");
        	body = body.replaceAll("</emphasize>", "</b>");
        	body = body.replaceAll("<strong>", "");
        	body = body.replaceAll("</strong>", "");
        	body = body.replaceAll("<para>", "<p>");
        	body = body.replace("<paragraph xmlns:tmp=\"http://ez.no/namespaces/ezpublish3/temporary/\">", "<p>");
        	body = body.replaceAll("</para>", "</p>\n");
        	body = body.replace("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n", "");
        	body = body.replaceAll("<embed[^>]*?/>", "Bilde ikke i arkiv.");
        	body = body.replaceAll("<link[^>]*?>", "");
        	body = body.replaceAll("</link>", "");
        	body = body.replaceAll("<line[^>]*?>", "");
        	body = body.replaceAll("</line>", "");
            for (int ii = 0; ii < body.length(); ii++) {
            }
            obj.setBody(body);
        	System.out.println(obj.getBody());
	        System.out.println("================================================");
	    }
	}
	
	public void printEzContentObjects() {
		int counter = 0;
	    for (int i = 0; i < dco.size(); i++) {
	    	counter++;
	        DumperContentObject obj = dco.get(i);
	        System.out.println(obj.getId() + ": " + obj.getTitle() + " (" +
	        	obj.getContentClass() + " / " + obj.getVersion()+ ") av " +
	        	obj.getAuthor() + " (" + obj.getDate() + ") - " + obj.getCategory());
	        System.out.println("################################################");
	        System.out.println(obj.getIngress());
	        System.out.println("################################################");
	        System.out.println(obj.getBody());
	        System.out.println("################################################");
	    }
        System.out.println(counter + " records read.");
	}
	
	public String loadEzContentObjectPath(int cobid) {
	    StringBuilder result = new StringBuilder();
	    String sql = "SELECT * FROM ezcontentobject_tree WHERE contentobject_id = ?";	    
	    try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
	        stmt.setInt(1, cobid);
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                String mid = rs.getString("path_identification_string");
	                String[] path = mid.split("/");	                
	                for (int i = 0; i < path.length - 1; i++) {
	                    if (!path[i].isEmpty()) {
	                        if (result.length() > 0) result.append(" / ");
	                        result.append(path[i]);
	                    }
	                }
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }	    
	    return result.toString();
	}
	
	public void loadEzContentObjectsDetailsComplete() {
		int counter = 0;
	    for (int i = 0; i < dco.size(); i++) {
	    	counter++;
	        DumperContentObject obj = dco.get(i);
        	try {
				Statement stmt = db.getConnection().createStatement();
				String sql = "SELECT * FROM ezcontentobject WHERE id = " +
					obj.getId();
				ResultSet rs = stmt.executeQuery(sql);
	            while (rs.next()) {
	            	if (obj.getContentClass() == 10042) { // klanen_artikkel_enkel
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
	            			"= " + obj.getId();
	            		ResultSet rs2 = stmt2.executeQuery(sql2);
	            		while (rs2.next()) {
	            			if (rs2.getInt("contentclassattribute_id") == 328) //title
	            				obj.setTitle(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 329) // author
	            				obj.setAuthor(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 330) // intro
	            				obj.setIngress(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 331) // body
	            				obj.setBody(rs2.getString("data_text"));
	            			else { }
	            		}
	            		rs2.close();
	            		stmt2.close();
	            	} else if (obj.getContentClass() == 10049) { // klanen_overblikket	
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
	            			"= " + obj.getId() + " AND version = " + obj.getVersion();
	            		ResultSet rs2 = stmt2.executeQuery(sql2);
	            		while (rs2.next()) {
	            			if (rs2.getInt("contentclassattribute_id") == 379) //title
	            				obj.setTitle(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 381) // author
	            				obj.setAuthor(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 382) // intro
	            				obj.setIngress(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 383) // body
	            				obj.setBody(rs2.getString("data_text"));
	            			else { }
	            		}
	            		rs2.close();
	            		stmt2.close();
	            	} else if (obj.getContentClass() == 13) { // klanen_overblikket	
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
	            			"= " + obj.getId() + " AND version = " + obj.getVersion();
	            		ResultSet rs2 = stmt2.executeQuery(sql2);
	            		while (rs2.next()) {
	            			if (rs2.getInt("contentclassattribute_id") == 181) //title
	            				obj.setTitle(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 188) // real_author
	            				obj.setAuthor(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 184) // intro
	            				obj.setIngress(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 185) // body
	            				obj.setBody(rs2.getString("data_text"));
	            			else { }
	            		}
	            		rs2.close();
	            		stmt2.close();
	            	} else if (obj.getContentClass() == 10050) { // klanen_sang	
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
	            			"= " + obj.getId() + "";
	            		ResultSet rs2 = stmt2.executeQuery(sql2);
	            		while (rs2.next()) {
	            			if (rs2.getInt("contentclassattribute_id") == 387) //title
	            				obj.setTitle(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 389) // author
	            				obj.setAuthor(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 390) // intro
	            				obj.setIngress(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 391) // body
	            				obj.setBody(rs2.getString("data_text"));
	            			else { }
	            		}
	            		rs2.close();
	            		stmt2.close();
	            	} else if (obj.getContentClass() == 10058) { // klanen_artikkel_blogg	
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
		            		"= " + obj.getId();
		            	ResultSet rs2 = stmt2.executeQuery(sql2);
		            	while (rs2.next()) {
		            		if (rs2.getInt("contentclassattribute_id") == 433) //title
		            			obj.setTitle(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 435) // author
		            			obj.setAuthor(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 436) // intro
		            			obj.setIngress(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 437) // body
		            			obj.setBody(rs2.getString("data_text"));
		            		else { }
		            	}
		            	rs2.close();
		            	stmt2.close();	
	            	} else if (obj.getContentClass() == 10060) { // klanen_vidvinkel	            		Statement stmt2 = db.getConnection().createStatement();
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
		            		"= " + obj.getId();
		            	ResultSet rs2 = stmt2.executeQuery(sql2);
		            	while (rs2.next()) {
		            		if (rs2.getInt("contentclassattribute_id") == 454) //title
		            			obj.setTitle(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 456) // author
		            			obj.setAuthor(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 457) // intro
		            			obj.setIngress(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 458) // body
		            			obj.setBody(rs2.getString("data_text"));
		            		else { }
		            	}
		            	rs2.close();
		            	stmt2.close();	
	            	} else {	            		
	            	}
	            }
	            rs.close();
	            stmt.close();
			} catch (SQLException e) {
				e.printStackTrace();
				System.out.println("loadEzContentObjectsDetails: " + e.getMessage());
			}
	    }
        System.out.println(counter + " records read.");
	}
	
	public DumperContentObject loadEzContentObjectsDetails(int id, DumperContentObject obj) {
	        // DumperContentObject obj = dco.get(id);
        	try {
				Statement stmt = db.getConnection().createStatement();
				String sql = "SELECT * FROM ezcontentobject WHERE id = " +
					obj.getId();
				ResultSet rs = stmt.executeQuery(sql);
	            while (rs.next()) {
	            	if (obj.getContentClass() == 10042) { // klanen_artikkel_enkel
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
	            			"= " + obj.getId();
	            		ResultSet rs2 = stmt2.executeQuery(sql2);
	            		while (rs2.next()) {
	            			if (rs2.getInt("contentclassattribute_id") == 328) //title
	            				obj.setTitle(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 329) // author
	            				obj.setAuthor(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 330) // intro
	            				obj.setIngress(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 331) // body
	            				obj.setBody(rs2.getString("data_text"));
	            			else { }
	            		}
	            		rs2.close();
	            		stmt2.close();
	            	} else if (obj.getContentClass() == 10049) { // klanen_overblikket	
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
	            			"= " + obj.getId() + " AND version = " + obj.getVersion();
	            		ResultSet rs2 = stmt2.executeQuery(sql2);
	            		while (rs2.next()) {
	            			if (rs2.getInt("contentclassattribute_id") == 379) //title
	            				obj.setTitle(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 381) // author
	            				obj.setAuthor(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 382) // intro
	            				obj.setIngress(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 383) // body
	            				obj.setBody(rs2.getString("data_text"));
	            			else { }
	            		}
	            		rs2.close();
	            		stmt2.close();
	            	} else if (obj.getContentClass() == 13) { // klanen_artikkel_vanlig (klanen_overblikket)	
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
	            			"= " + obj.getId() + " AND version = " + obj.getVersion();
	            		ResultSet rs2 = stmt2.executeQuery(sql2);
	            		while (rs2.next()) {
	            			if (rs2.getInt("contentclassattribute_id") == 181) //title
	            				obj.setTitle(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 188) // real_author
	            				obj.setAuthor(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 184) // intro
	            				obj.setIngress(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 185) // body
	            				obj.setBody(rs2.getString("data_text"));
	            			else { }
	            		}
	            		rs2.close();
	            		stmt2.close();
	            	} else if (obj.getContentClass() == 10050) { // klanen_sang	
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
	            			"= " + obj.getId() + "";
	            		ResultSet rs2 = stmt2.executeQuery(sql2);
	            		while (rs2.next()) {
	            			if (rs2.getInt("contentclassattribute_id") == 387) //title
	            				obj.setTitle(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 389) // author
	            				obj.setAuthor(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 390) // intro
	            				obj.setIngress(rs2.getString("data_text"));
	            			else if (rs2.getInt("contentclassattribute_id") == 391) // body
	            				obj.setBody(rs2.getString("data_text"));
	            			else { }
	            		}
	            		rs2.close();
	            		stmt2.close();
	            	} else if (obj.getContentClass() == 10058) { // klanen_artikkel_blogg	
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
		            		"= " + obj.getId();
		            	ResultSet rs2 = stmt2.executeQuery(sql2);
		            	while (rs2.next()) {
		            		if (rs2.getInt("contentclassattribute_id") == 433) //title
		            			obj.setTitle(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 435) // author
		            			obj.setAuthor(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 436) // intro
		            			obj.setIngress(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 437) // body
		            			obj.setBody(rs2.getString("data_text"));
		            		else { }
		            	}
		            	rs2.close();
		            	stmt2.close();	
	            	} else if (obj.getContentClass() == 10060) { // klanen_vidvinkel	            		Statement stmt2 = db.getConnection().createStatement();
	            		Statement stmt2 = db.getConnection().createStatement();
	            		String sql2 = "SELECT * FROM ezcontentobject_attribute WHERE contentobject_id " +
		            		"= " + obj.getId();
		            	ResultSet rs2 = stmt2.executeQuery(sql2);
		            	while (rs2.next()) {
		            		if (rs2.getInt("contentclassattribute_id") == 454) //title
		            			obj.setTitle(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 456) // author
		            			obj.setAuthor(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 457) // intro
		            			obj.setIngress(rs2.getString("data_text"));
		            		else if (rs2.getInt("contentclassattribute_id") == 458) // body
		            			obj.setBody(rs2.getString("data_text"));
		            		else { }
		            	}
		            	rs2.close();
		            	stmt2.close();	
	            	} else {	            		
	            	}
	            }
	            rs.close();
	            stmt.close();
			} catch (SQLException e) {
				e.printStackTrace();
				System.out.println("loadEzContentObjectsDetails: " + e.getMessage());
			}
        	return obj;
	}
	
    public void loadEzContentObjectsRaw() {
        try {
        	Statement stmt = db.getConnection().createStatement();
            ResultSet rs =	stmt.executeQuery("SELECT * FROM ezcontentobject WHERE contentclass_id " +
                // "IN (42, 49, 50, 58, 60) AND status >= 1 ORDER BY id LIMIT 20");
            	// "IN (42, 49, 58, 60) AND status >= 1 ORDER BY id LIMIT 10");
    			"IN (13) AND status >= 1 ORDER BY id");
            while (rs.next()) {
            	DumperContentObject mid = new DumperContentObject();
            	mid.setId(rs.getInt("id"));
            	mid.setTitle(rs.getString("name"));
            	mid.setDate(rs.getLong("modified"));
            	mid.setDateReadable(convertUnixToReadable(rs.getLong("modified")));
            	mid.setVersion(rs.getInt("current_version"));
            	mid.setContentClass(rs.getInt("contentclass_id"));
            	mid.setCategory(loadEzContentObjectPath(rs.getInt("id")));
            	// Here we load the content objects attributes.
            	DumperContentObject midNew = loadEzContentObjectsDetails(rs.getInt("id"), mid);
            	dco.add(midNew);
            }
            rs.close();
            stmt.close();
        } catch (NullPointerException npe) {
        	npe.printStackTrace();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static String convertUnixToReadable(long unixTimestamp) {
        LocalDateTime localDateTime = LocalDateTime.ofEpochSecond(unixTimestamp, 0, ZoneOffset.UTC);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        return localDateTime.format(formatter);
    }

    public DumperRunnerNew(Properties _mp, Properties _sp) {
		mp = _mp;
		sp = _sp;
		db = new DumperDbHandler(mp);
		
		if (Integer.parseInt(mp.getProperty("general.debug")) >= 1) {
			System.out.println("DumperRunnerNew initialized, user " +
				mp.getProperty("database.user") + " logged in.");
		}
	}
}
