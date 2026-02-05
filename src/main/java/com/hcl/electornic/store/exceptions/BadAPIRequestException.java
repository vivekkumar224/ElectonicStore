package com.hcl.electornic.store.exceptions;

public class BadAPIRequestException extends RuntimeException{
	
	
	
	public BadAPIRequestException()
	{
		super("Bad request");
	}
	
	public BadAPIRequestException(String  message)
	{
		super(message);
	}

}
