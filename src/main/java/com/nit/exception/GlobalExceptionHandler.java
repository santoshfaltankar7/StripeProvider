 package com.nit.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.nit.constant.ErrorCodeenum;
import com.nit.pojo.ErrorRes;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler 
{
	@ExceptionHandler(StripeProviderException.class)
 public ResponseEntity<ErrorRes> handleCustomException(StripeProviderException ex)
 {
		log.error("StripeProviderException occured", ex);
		
		ErrorRes errorRes= new ErrorRes();
		errorRes.setErrorCode(ex.getErrorCode());
		errorRes.setErrorMassage(ex.getErrorMassage());
		
//	 Map<String, Object> errorResponse=new LinkedHashMap<>();
//	 errorResponse.put("errorCode", ex.getErrorCode());
//	 errorResponse.put("errorMassage", ex.getMessage());
//	 
	 log.info("Reyrn errorRes"+errorRes);
	 
	return new ResponseEntity<>(errorRes, ex.getHttpStatus());
 }
	
	@ExceptionHandler(Exception.class)
	 public ResponseEntity<ErrorRes> handleGenericException(Exception ex)
	 {
			log.error("handleGenericException occured", ex);
			
			ErrorRes errorRes= new ErrorRes();
			
			
			errorRes.setErrorCode(ErrorCodeenum.GENERIC_ERROR.getErrorCode());
			errorRes.setErrorMassage(ErrorCodeenum.GENERIC_ERROR.getErrorMassage());
			
	 log.info("Reyrn errorRes"+errorRes);
		 
		return new ResponseEntity<>(errorRes, HttpStatus.INTERNAL_SERVER_ERROR);
	 }
}
