package com.nit.service.interfaces;

import com.nit.dto.CreatePaymentDto;
import com.nit.dto.StripePaymentDto;

public interface PaymentService 
{
	public StripePaymentDto createPayment(CreatePaymentDto createpaymentDto);
     
	public StripePaymentDto getPayment(String id);

	public StripePaymentDto expirePayment(String id);
	
	

}
