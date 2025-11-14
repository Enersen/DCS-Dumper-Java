package org.klanen.dumper;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Dumper {
	private static Properties mainProps, stringProps = null;
	private static long timeStart, timeEnd = 0;
	
	public static void main(String[] args) {
		timeStart = System.currentTimeMillis();
		System.out.println("Dumper v1.00 starting...");
		if (args.length < 1) {
			System.out.println("");
			System.out.println("Usage: Dumper.class <path to config file>");
			System.exit(0);
		}
		
		mainProps = new Properties();
		stringProps = new Properties();
		try {
			FileInputStream fisMain = new FileInputStream(args[0] + "/Dumper.properties");
		    mainProps.load(fisMain);
		    FileInputStream fisStrings = new FileInputStream(args[0] + "/DumperStrings.properties");
		    stringProps.load(fisStrings);
		    // String value = props.getProperty("some.key");
		} catch (IOException e) {
		    e.printStackTrace();
		    System.out.println(e.getMessage());
		}

		if (Integer.parseInt(mainProps.getProperty("general.debug")) >= 1) {
			System.out.println("Using database " + mainProps.getProperty("database.database") +
				" at " + mainProps.getProperty("database.host") + " port " +
				mainProps.getProperty("database.port"));
		}
		
		DumperRunner r = new DumperRunner(mainProps, stringProps);
		r.Go();

		timeEnd = System.currentTimeMillis() - timeStart;
		System.out.println("Dumper ended after " + timeEnd + " milliseconds.");
	}

	public Dumper() {
		super();
	}

}