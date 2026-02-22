package com.arrow.gc.recruitrak.response;

import java.io.Serializable;

public class Response implements Serializable {

	private static final long serialVersionUID = 1L;

	private String status;

	private String message;

	private Object data = null;
	
	
	
	public Response() {
		
		super();
	}


	public Response(String status, String message, Object data) {
		super();
		this.status = status;
		this.message = message;
		this.data = data;
	}
	
	

	public Response(String status, String message) {
		super();
		this.status = status;
		this.message = message;
	}


	public Response(Object data) {
		super();
		this.data = data;
	}


	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	
	

}
