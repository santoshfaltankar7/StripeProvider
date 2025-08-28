package com.nit.constant;

import lombok.Getter;

@Getter
public enum ErrorCodeenum 
{
	GENERIC_ERROR("30000","unable to process request please try laatter"),
	STRIPE_PSP_ERROR("30001","stripe error occured"),
	UNABLE_TO_CONNECT_TO_STRIPEPROVIDER("30002", "Unable to connect to stripeprovider");
	
	private  String errorCode;
	private String errorMassage;
	private ErrorCodeenum(String errorCode, String errorMassage) {
		this.errorCode = errorCode;
		this.errorMassage = errorMassage;
	}
	
	

}
