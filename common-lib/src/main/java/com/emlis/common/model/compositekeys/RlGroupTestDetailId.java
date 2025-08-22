package com.emlis.common.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class RlGroupTestDetailId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "GROUP_TEST_CODE", length = 255, nullable = false)
	private String groupTestCode;

	@Column(name = "TEST_CODE", length = 255, nullable = false)
	private String testCode;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		RlGroupTestDetailId that = (RlGroupTestDetailId) o;
		return Objects.equals(groupTestCode, that.groupTestCode) && Objects.equals(testCode, that.testCode);
	}

	@Override
	public int hashCode() {
		return Objects.hash(groupTestCode, testCode);
	}
}
