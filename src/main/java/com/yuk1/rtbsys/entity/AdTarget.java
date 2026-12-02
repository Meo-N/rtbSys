package com.yuk1.rtbsys.entity;

import lombok.Data;

@Data
public class AdTarget{
    private Long id;
    private Long adId;
    private String dimType;
    private String dimValue;
}
