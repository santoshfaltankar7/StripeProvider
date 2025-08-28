package com.nit.dto;

import java.util.List;

import lombok.Data;
@Data
public class CreatePaymentDto 
{
	 private String successUrl;
	 private String cancelUrl;
	 private List<LineItemDto>lineItem;
}
