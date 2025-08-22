package com.order.constant;

public enum SourceType {
	N("W"), R("E");

	private final String mappedValue;

	SourceType(String mappedValue) {
		this.mappedValue = mappedValue;
	}

	public String getMappedValue() {
		return mappedValue;
	}

	public static String fromValue(String value) {
		for (SourceType type : values()) {
			if (type.name().equalsIgnoreCase(value)) {
				return type.getMappedValue();
			}
		}
		return value;
	}
}
