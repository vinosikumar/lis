package com.registration.enums;

import lombok.Getter;

@Getter
public enum Status {
	N("N"), Y("Y"), S("S");

	private String status;

	private Status(String status) {
		this.status = status;
	}
}
