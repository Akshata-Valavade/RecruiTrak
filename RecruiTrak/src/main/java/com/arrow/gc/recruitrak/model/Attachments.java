package com.arrow.gc.recruitrak.model;

import java.io.ByteArrayInputStream;

import lombok.Data;



public class Attachments {

    private String fileName;
    private ByteArrayInputStream fileContent;
    private String mimeType;
    
    

	public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public ByteArrayInputStream getFileContent() {
        return fileContent;
    }

    public void setFileContent(ByteArrayInputStream fileContent) {
        this.fileContent = fileContent;
    }
    
    public String getMimeType() {
		return mimeType;
	}

	public void setMimeType(String mimeType) {
		this.mimeType = mimeType;
	}
}

