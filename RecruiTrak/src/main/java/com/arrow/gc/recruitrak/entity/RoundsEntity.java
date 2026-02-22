package com.arrow.gc.recruitrak.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity

@Table(name = "ROUNDS")
public class RoundsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ROUND_ID")
    private Long roundId;

    @Column(name = "ROUND_TYPE")
    private String roundType;

    @Column(name = "REQUEST_ID")
    private Long requestId;

    // Getters and Setters
    
    public Long getRoundId() {
		return roundId;
	}



	public void setRoundId(Long roundId) {
		this.roundId = roundId;
	}



	public String getRoundType() {
		return roundType;
	}



	public void setRoundType(String roundType) {
		this.roundType = roundType;
	}
    

    public Long getRequestId() {
		return requestId;
	}



	public void setRequestId(Long requestId) {
		this.requestId = requestId;
	}

	// equals() and hashCode() based on roundId

	@Override

    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        RoundsEntity other = (RoundsEntity) obj;
        return roundId != null && roundId.equals(other.roundId);
    }

	@Override

    public int hashCode() {
        return roundId != null ? roundId.hashCode() : 0;
    }

}