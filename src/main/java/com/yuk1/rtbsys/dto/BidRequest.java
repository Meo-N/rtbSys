package com.yuk1.rtbsys.dto;

import lombok.Data;

@Data
public class BidRequest {
    private String region;
    private String ageBracket;
    private Integer gender;
    private String interests;
}
