package org.klanen.dumper;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.util.Properties;

import com.mysql.cj.exceptions.CJCommunicationsException;

public class DumperDbHandler {
	public Properties props = null;
	private Connection dbConn = null;
	private boolean _dbReady = false;
	private int _dbError = 0;
	private String _dbErrorMessage = null;

	public DumperDbHandler(Properties p) {
		super();
		props = p;
		
		System.out.print("DumperDBHandler initializing with driver " +
			props.getProperty("database.driver") +"...");
    	try {
    		Class.forName(props.getProperty("database.driver"));
    		_dbReady = true;
    	} catch (Exception ex) {
			_dbErrorMessage = "Unable to load driver " + props.getProperty("database.driver");
    		_dbError = 1;
    	}
    	if (_dbReady) {
    		try {
    			String _port;
    			if (props.getProperty("database.port") != null) {
    				_port = ":" + props.getProperty("database.port");
    			} else {
    				_port = "";
    			}
    			dbConn = DriverManager.getConnection("jdbc:mysql://" +
    				props.getProperty("database.host") +
    				_port + "/" +
    				props.getProperty("database.database") + "?user=" +
    				props.getProperty("database.user") + "&password=" +
    				props.getProperty("database.password") + "&autoReconnect=true&useSSL=false");
        		System.out.println("...done.");
    		} catch (SQLException ex) {
            	ex.printStackTrace();
    			_dbReady = false;
    			if (ex.getSQLState().equalsIgnoreCase("28000")) {
    				_dbError = 2;
    				_dbErrorMessage = "Wrong username and/or password";
    			} else if (ex.getSQLState().equalsIgnoreCase("42000")) {
    				_dbError = 3;
    				_dbErrorMessage = "No such database: " + props.getProperty("database.database");
    			} else if (ex.getSQLState().equalsIgnoreCase("08S01")) {
    				_dbError = 4;
    				_dbErrorMessage = "Wrong host and/or port";
       			}
    			System.out.println(ex.getMessage());
        		System.out.println("...exception!");    			
    		}
    	}
	}

	public String getErrorMesage() {
		return _dbErrorMessage;
	}
	
	public boolean isReady() {
		return _dbReady;
	}
	
	public int getErrorCode() {
		return _dbError;
	}
	
	public Connection getConnection() {
		return dbConn;
	}
	
	public void close() {
		dbConn = null;
	}

}
