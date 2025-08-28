package com.nit.dto;

import lombok.Data;

@Data
public class LineItemDto 
{
	private Integer quantity;
    private String currency;
    private String productName;
    private Integer unitAmount;
}
