package com.nit.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class StripeProviderException extends RuntimeException
{
	private final String errorCode;
	private final String errorMassage;
    private final HttpStatus httpStatus;
	public StripeProviderException(String errorCode, String errorMassage, HttpStatus httpStatus) 
	{
		super(errorMassage);
		this.errorCode=errorCode;
		this.errorMassage=errorMassage;
		this.httpStatus=httpStatus;
	}
}
