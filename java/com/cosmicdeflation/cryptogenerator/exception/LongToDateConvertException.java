package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.text.ParseException;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class LongToDateConvertException extends ParseException {

	private static final long serialVersionUID = 1L;
	
	public LongToDateConvertException(String s, int errorOffset) {
		super(s, errorOffset);
	}
}
