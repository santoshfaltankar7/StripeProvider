 package com.nit.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.google.gson.Gson;
import com.nit.constant.Constance;
import com.nit.constant.ErrorCodeenum;
import com.nit.dto.CreatePaymentDto;
import com.nit.dto.LineItemDto;
import com.nit.dto.StripePaymentDto;
import com.nit.dto.stripe.stripeError;
import com.nit.dto.stripe.stripeErrorWrapper;
import com.nit.exception.StripeProviderException;
import com.nit.hhtp.HttpRequest;
import com.nit.hhtp.HttpServiceEngine;
import com.nit.service.interfaces.PaymentService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService{

	

	private static final String SESSION_ID = "{id}";

	private HttpServiceEngine httpServiceEngine;
	
	private Gson gson;
	
	@Value("${stripe.api.key}")
	private String api_key;
	
	@Value("${stripe.provider.createSession.url}")
	private String createSessionurl;
	
	@Value("${stripe.provider.getSession.url}")
	private String getSessionurl;
     
	@Value("${stripe.provider.expiredSession.url}")
	private String expiredSessionurl;
	
	public PaymentServiceImpl(HttpServiceEngine httpServiceEngine, Gson gson) 
	{
		this.httpServiceEngine=httpServiceEngine;
		this.gson=gson;
	}
	
	@Override
	public StripePaymentDto createPayment(CreatePaymentDto createpaymentDto) 
	{
		
		log.info("Invoked Payment service impl"+createpaymentDto);
		
		

    	HttpHeaders httpHeaders=new HttpHeaders();
    	
		httpHeaders.setBasicAuth(api_key, Constance.EMPTY_STRING);
    	
    	httpHeaders.add(HttpHeaders.CONTENT_TYPE
    			, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
    	
    	
    	MultiValueMap<String, String> requestBody=new LinkedMultiValueMap<>();
    	requestBody.add(Constance.MODE, Constance.MODE_PAYMENT);
    	requestBody.add(Constance.SUCCESS_URL, createpaymentDto.getSuccessUrl());
    	requestBody.add(Constance.CANCEL_URL, createpaymentDto.getCancelUrl());
        
    	for(int i = 0; i < createpaymentDto.getLineItem().size(); i++)
    	{
    		List<LineItemDto> lineItem = createpaymentDto.getLineItem();
    		
			
    		requestBody.add(String.format(Constance.LINE_ITEMS_QUANTITY, i),
    				String.valueOf(lineItem.get(i).getQuantity()));
    		
    		requestBody.add(String.format(Constance.LINE_ITEMS_CURRENCY, i), 
    				String.valueOf(lineItem.get(i).getCurrency()));
    		
    		requestBody.add(String.format(Constance.LINE_ITEMS_PRODUCT_NAME, i),
    				String.valueOf(lineItem.get(i).getProductName()));
    		
    		requestBody.add(String.format(Constance.LINE_ITEMS_UNIT_AMOUNT, i),
    				String.valueOf(lineItem.get(i).getUnitAmount()));
    		
    	}
    	

    	
		HttpRequest httpRequest = HttpRequest.builder()
    			.method(HttpMethod.POST)
    			.url(createSessionurl)
    			.headers(httpHeaders)
    			.requestBody(requestBody)
    			.build();
		
		ResponseEntity<String> response=httpServiceEngine.makeHttpCall(httpRequest);
		log.info("Response from httpserviceEngine"+response);
		
		StripePaymentDto stripePaymentDto=processResponse(response);
		
        log.info("returning stripePaymentDto |"+stripePaymentDto);
        
		return stripePaymentDto;
	}

	private StripePaymentDto processResponse(ResponseEntity<String> response) 
	{
				if(response.getStatusCode().is2xxSuccessful())
		{
			log.info("Success response recived"+response);
	        StripePaymentDto stripePaymentDto = gson.fromJson(response.getBody(), StripePaymentDto.class);
           
	        if(stripePaymentDto !=null & stripePaymentDto.getUrl() !=null)
	        {
	        	log.info("Got success url from stripe returing"+stripePaymentDto);
	        	return stripePaymentDto;
	        }
	        log.error("Got2xx but not url in response");
		}
		
		stripeErrorWrapper errorObj = gson.fromJson
        		(response.getBody(), stripeErrorWrapper.class);
         
		log.error("error response recieve errorObj"+errorObj);
		
		if(errorObj != null && errorObj.getError() != null)
		{
			log.error("error response recieve errorObj"+errorObj);
			
			throw new StripeProviderException(
					ErrorCodeenum.STRIPE_PSP_ERROR.getErrorCode(), 
					prepareErrorMessage(errorObj.getError()), 
					HttpStatus.valueOf(response.getStatusCode().value()));
		}
		
		log.error("generic error unable to get valid error obj structure");
		throw new StripeProviderException(
  			  ErrorCodeenum.GENERIC_ERROR.getErrorCode(), 
  			  ErrorCodeenum.GENERIC_ERROR.getErrorMassage(),
  			  HttpStatus.INTERNAL_SERVER_ERROR);
	}

	private String prepareErrorMessage(stripeError stripeError) {
		// TODO Auto-generated method stub
		return stripeError.getType()
				+":"+stripeError.getCode()
				+":"+stripeError.getParam()
				+":"+stripeError.getMessage();
	}

	@Override
	public StripePaymentDto getPayment(String id) {
		// TODO Auto-generated method stub
		log.info("invoked getpayment"+id);
		
HttpHeaders httpHeaders=new HttpHeaders();
    	
		httpHeaders.setBasicAuth(api_key, Constance.EMPTY_STRING);
    	
    	httpHeaders.add(HttpHeaders.CONTENT_TYPE
    			, MediaType.APPLICATION_JSON_VALUE);
    	
		HttpRequest httpRequest = HttpRequest.builder()
    			.method(HttpMethod.GET)
   			    .url(getSessionurl.replace(Constance.SESSION_ID, id))
    			.headers(httpHeaders)
    			.requestBody(Constance.EMPTY_STRING)
    			.build();
		
		ResponseEntity<String> response=httpServiceEngine.makeHttpCall(httpRequest);
		log.info("Response from httpserviceEngine"+response);
		
        StripePaymentDto stripePaymentDto = gson.fromJson(response.getBody(), StripePaymentDto.class);
        log.info("Convert to stripePaymentDto |"+stripePaymentDto);
        
		return stripePaymentDto;
	}

	@Override
	public StripePaymentDto expirePayment(String id) {
		log.info("invoked expirePayment"+id);
		
		HttpHeaders httpHeaders=new HttpHeaders();
		    	
				httpHeaders.setBasicAuth(api_key, Constance.EMPTY_STRING);
		    	
		    	httpHeaders.add(HttpHeaders.CONTENT_TYPE
		    			, MediaType.APPLICATION_JSON_VALUE);
		    	
				HttpRequest httpRequest = HttpRequest.builder()
		    			.method(HttpMethod.POST)
		    			.url(expiredSessionurl.replace(Constance.SESSION_ID, id))
		    			.headers(httpHeaders)
		    			.requestBody(Constance.EMPTY_STRING)
		    			.build();
				
				ResponseEntity<String> response=httpServiceEngine.makeHttpCall(httpRequest);
				log.info("Response from httpserviceEngine"+response);
				
		        StripePaymentDto stripePaymentDto = gson.fromJson(response.getBody(), StripePaymentDto.class);
		        log.info("Convert to stripePaymentDto |"+stripePaymentDto);
		        
				return stripePaymentDto;
			}
}
