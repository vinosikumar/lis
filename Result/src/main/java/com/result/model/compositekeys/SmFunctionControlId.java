package com.result.model.compositekeys;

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
public class SmFunctionControlId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "SITE_ID", length = 255, nullable = false)
	private String siteId;

	@Column(name = "MODULE_ID", length = 255)
	private String moduleId;

	@Column(name = "FUNCTIONALITY_ID", length = 255)
	private String functionalityId;

	// It's essential to override equals and hashCode for composite keys

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass())
			return false;
		SmFunctionControlId that = (SmFunctionControlId) o;
		return Objects.equals(siteId, that.siteId) && Objects.equals(moduleId, that.moduleId)
				&& Objects.equals(functionalityId, that.functionalityId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(siteId, moduleId, functionalityId);
	}
}
