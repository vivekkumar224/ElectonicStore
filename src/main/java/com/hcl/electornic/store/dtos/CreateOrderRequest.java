package com.hcl.electornic.store.dtos;




import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CreateOrderRequest {
	
	private String userId;
	
	private String cartId;
	
	private String orderStatus="Pending";
	//Not-paid,Paid
	private String paymentStatus="NotPaid";
	
	private String billingAddress;
	
	private String billingPhone;
	
	private String billingName;
	
	

	

	
	

}
