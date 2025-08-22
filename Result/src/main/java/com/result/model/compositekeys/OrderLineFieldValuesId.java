package com.result.model.compositekeys;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Id;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class OrderLineFieldValuesId implements Serializable {

	@Column(name = "ORDER_ID")
	private String orderId;

	@Column(name = "ORDER_LINE_NUM")
	private Integer orderLineNum;

	@Column(name = "ORDER_LINE_SEQ_NUM")
	private Integer orderLineSeqNum;

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass())
			return false;
		OrderLineFieldValuesId that = (OrderLineFieldValuesId) o;
		return Objects.equals(orderId, that.orderId) && Objects.equals(orderLineNum, that.orderLineNum)
				&& Objects.equals(orderLineSeqNum, that.orderLineSeqNum);
	}

	@Override
	public int hashCode() {
		return Objects.hash(orderId, orderLineNum, orderLineSeqNum);
	}
}
