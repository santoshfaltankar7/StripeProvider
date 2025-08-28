package com.nit.dto;

import lombok.Data;

@Data
public class StripePaymentDto 
{
	private String id;
	private String url;
	private String status;
	private String payment_status;
	
	private String errorCode;
	private String errorMassage;

}
