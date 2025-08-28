package com.nit.dto.stripe;

import lombok.Data;

@Data
public class stripeError 
{
	private String type;
	private String message;
	private String code;
	private String param;

}
