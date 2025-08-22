package com.result.model.compositekeys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class OrderLineId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "ORDER_ID")
	private String orderId;

	@Column(name = "ORDER_LINE_NUM")
	private Integer orderLineNum;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		OrderLineId that = (OrderLineId) o;
		return Objects.equals(orderId, that.orderId) && Objects.equals(orderLineNum, that.orderLineNum);
	}

	@Override
	public int hashCode() {
		return Objects.hash(orderId, orderLineNum);
	}
}
