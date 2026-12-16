package com.wscholars.scholarship.dto.api;

/**
 * JSON payload for admin approve/reject remarks.
 */
public class ReviewRemarksDto {
    private String remarks;

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
