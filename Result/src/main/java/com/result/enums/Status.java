package com.result.enums;

import lombok.Getter;

@Getter
public enum Status {
	O("O"), R("R"), P("P");

	private String status;

	private Status(String status) {
		this.status = status;
	}
}
