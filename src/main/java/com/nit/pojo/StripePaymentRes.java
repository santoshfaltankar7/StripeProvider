package com.nit.pojo;

import lombok.Data;

@Data
public class StripePaymentRes 
{
	private String id;
	private String url;
	private String status;
	private String payment_status;
}
