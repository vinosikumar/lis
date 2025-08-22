package com.order.constant;

public enum UrgencyIndicator {
	S("S"), Y("U"), N("R");

	private final String mappedValue;

	UrgencyIndicator(String mappedValue) {
		this.mappedValue = mappedValue;
	}

	public String getMappedValue() {
		return mappedValue;
	}

	public static String fromValue(String value) {
		for (UrgencyIndicator indicator : values()) {
			if (indicator.name().equalsIgnoreCase(value)) {
				return indicator.getMappedValue();
			}
		}
		return value;
	}
}
