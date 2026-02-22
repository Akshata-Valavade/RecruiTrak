package com.arrow.gc.recruitrak.model;

import java.util.List;

public class ScheduleInterview {

    private String title;
    private String description;
    private String date;
    private String time;
    private String roundType;
    private List<String> panelMembers; 


    // Getters and Setters

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getRoundType() {
		return roundType;
	}

	public void setRoundType(String roundType) {
		this.roundType = roundType;
	}

	public List<String> getPanelMembers() {
        return panelMembers;
    }

    public void setPanelMembers(List<String> panelMembers) {
        this.panelMembers = panelMembers;
    }
}
