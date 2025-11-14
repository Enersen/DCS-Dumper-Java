package org.klanen.dumper;

public class DumperContentObject {
	private int id = 0;
	private String title = "";
	private String author = "";
	private long date = 0;
	private String dateReadable = "";
	private String ingress = "";
	private String body = "";
	private String category = "";
	private int version = 0;
	private int contentClass = 0;
	
	public int getId() {
		return id;
	}
	
	public String getTitle() {
		return title;
	}

	public String getAuthor() {
		return author;
	}

	public long getDate() {
		return date;
	}
	
	public String getDateReadable() {
		return dateReadable;
	}
	
	public String getIngress() {
		return ingress;
	}

	public String getBody() {
		return body;
	}

	public String getCategory() {
		return category;
	}

	public int getVersion() {
		return version;
	}
	
	public int getContentClass() {
		return contentClass;
	}
	
	public void setId(int i) {
		id = i;
	}
	
	public void setTitle(String t) {
		title = t;
	}
	
	public void setAuthor(String a) {
		author = a;
	}
	
	public void setDate(long d) {
		date = d;
	}
	
	public void setDateReadable(String d) {
		dateReadable = d;
	}
	
	public void setIngress(String i) {
		ingress = i;
	}
	
	public void setBody(String b) {
		body = b;
	}
	
	public void setCategory(String c) {
		category = c;
	}
	
	public void setVersion(int v) {
		version = v;
	}
	
	public void setContentClass(int cc) {
		contentClass = cc;
	}
	
	public DumperContentObject() {
	}
}
