package com.nit.hhtp;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import com.nit.constant.ErrorCodeenum;
import com.nit.exception.StripeProviderException;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class HttpServiceEngine 
{
	
	private RestClient restClient;
	public HttpServiceEngine(RestClient.Builder restClientBuilder) 
	{
		this.restClient=restClientBuilder.build();
	}
	
    public ResponseEntity<String> makeHttpCall(HttpRequest httpRequest)
    {
    	log.info("invoked httpCall || httpRequest"+httpRequest);
   	try {
    		
    	
    	ResponseEntity<String>response= restClient.method(httpRequest.getMethod())
    	.uri(httpRequest.getUrl())
    	.headers(headers ->{
    		headers.addAll(httpRequest.getHeaders());
    	})
    	.body(httpRequest.getRequestBody())
    	.retrieve()
    	.toEntity(String.class);
    	
    	log.info("response"+response);
    	return response;
    	}catch(HttpClientErrorException | HttpServerErrorException e)
    	{

      	  log.error("HttpClientErrorException occured",e);
      	  
      	  if(e.getStatusCode().equals(HttpStatus.GATEWAY_TIMEOUT)||e.getStatusCode().equals(HttpStatus.SERVICE_UNAVAILABLE))
      	  {
      		  log.error("received from 5xx statuscode"+e.getStatusCode(),e);
      		 throw new StripeProviderException(
       			  ErrorCodeenum.UNABLE_TO_CONNECT_TO_STRIPEPROVIDER.getErrorCode(), 
       			  ErrorCodeenum.UNABLE_TO_CONNECT_TO_STRIPEPROVIDER.getErrorMassage(),
       			HttpStatus.valueOf(e.getStatusCode().value()));

      	  }
      	  log.info("Got getResponseBodyAsString"+e.getResponseBodyAsString());
      	  return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
      	  
    	}
    	catch(Exception e)
    	{
    	  log.error("Exception occured", e);
    	  throw new StripeProviderException(
    			  ErrorCodeenum.UNABLE_TO_CONNECT_TO_STRIPEPROVIDER.getErrorCode(), 
    			  ErrorCodeenum.UNABLE_TO_CONNECT_TO_STRIPEPROVIDER.getErrorMassage(),
    			  HttpStatus.INTERNAL_SERVER_ERROR);
    	}
    }
}
