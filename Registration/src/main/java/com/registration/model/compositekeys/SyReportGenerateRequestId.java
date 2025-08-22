package com.registration.model.compositekeys;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class SyReportGenerateRequestId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "PGM_ID", length = 30, nullable = false)
	private String pgmId;

	@Column(name = "SESSION_ID", nullable = false)
	private Long sessionId;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		SyReportGenerateRequestId that = (SyReportGenerateRequestId) o;
		return Objects.equals(pgmId, that.pgmId) && Objects.equals(sessionId, that.sessionId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(pgmId, sessionId);
	}
}
