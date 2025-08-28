package com.nit.controller;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nit.dto.CreatePaymentDto;
import com.nit.dto.StripePaymentDto;
import com.nit.pojo.CreatePaymentReq;
import com.nit.pojo.StripePaymentRes;
import com.nit.service.interfaces.PaymentService;

import lombok.extern.slf4j.Slf4j;

@RequestMapping("/vi/payment")
@RestController
@Slf4j
public class PaymentController 
{
	private PaymentService paymentService;


	private ModelMapper modelMapper;



	public PaymentController(PaymentService paymentService, ModelMapper modelMapper) {
		super();
		this.paymentService = paymentService;
		this.modelMapper=modelMapper;
	}


	@PostMapping
	public ResponseEntity<StripePaymentRes> createPayment(@RequestBody CreatePaymentReq createPaymentReq) 
	{
		log.info("COntroller class create  payment Invoked"+createPaymentReq);
		CreatePaymentDto paymentDto= modelMapper.map(createPaymentReq, CreatePaymentDto.class);
		log.info("convert pojo to Dto"+paymentDto);
		StripePaymentDto response=paymentService.createPayment(paymentDto);

		StripePaymentRes stripepaymentRes= modelMapper.map(response, StripePaymentRes.class);
		log.info("stripePaymentResonse converted"+stripepaymentRes);

		return new ResponseEntity<>(stripepaymentRes,HttpStatus.CREATED);
	}   

	@GetMapping("/{id}")
	public ResponseEntity<StripePaymentRes> getPayment(@PathVariable String id)
	{  
		log.info("invoked getPayment | id"+id);

		StripePaymentDto response=paymentService.getPayment(id);
		StripePaymentRes stripepaymentRes= modelMapper.map(response, StripePaymentRes.class);
		log.info("stripePaymentResonse converted"+stripepaymentRes);

		return new ResponseEntity<>(stripepaymentRes ,HttpStatus.OK);
	}
	
	@PostMapping("/{id}/expire")
	public ResponseEntity<StripePaymentRes> expirePayment(@PathVariable String id)
	{  
		log.info("invoked Expired | id"+id);

		StripePaymentDto response=paymentService.expirePayment(id);
		StripePaymentRes stripepaymentRes= modelMapper.map(response, StripePaymentRes.class);
		log.info("stripePaymentResonse converted"+stripepaymentRes);

		return new ResponseEntity<>(stripepaymentRes ,HttpStatus.OK);
	}
}
