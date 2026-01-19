package com.payments.enums;

public enum PaymentStatus 
{
	PAYMENT_INITIATED("paymentInitiated", "PS001"),
	PAYMENT_PENDING("paymentPending", "PS002"),
	PAYMENT_SUCCESS("paymentSuccess", "PS003"),
	PAYMENT_FAILED("paymentFailed", "PS004");

	public final String displayText;
	public final String displayCode;
	
	private PaymentStatus(String displayText, String displayCode)
	{
		this.displayText = displayText;
		this.displayCode = displayCode;
	}

	public String getDisplayText() 
	{
		return displayText;
	}

	public String getDisplayCode() 
	{
		return displayCode;
	}
}
