package com.football.dto;

import java.math.BigDecimal;

public class ListingUpdateRequest {
    private BigDecimal recommendedFee;
    private String remark;

    public BigDecimal getRecommendedFee() {
        return recommendedFee;
    }

    public void setRecommendedFee(BigDecimal recommendedFee) {
        this.recommendedFee = recommendedFee;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
