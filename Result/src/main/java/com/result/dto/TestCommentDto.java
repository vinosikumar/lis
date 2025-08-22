package com.result.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestCommentDto {
	private String cd1;
	private String cm1;
	private String cd2;
	private String cm2;
	private String cd3;
	private String cm3;
	private String cd4;
	private String cm4;

	public TestCommentDto(List<Object[]> result) {
		if (result != null) {
			int c = 0;
			for (Object[] row : result) {
				if (c == 0) {
					this.cd1 = (String) row[0];
					this.cm1 = (String) row[1];
				} else if (c == 1) {
					this.cd2 = (String) row[0];
					this.cm2 = (String) row[1];
				} else if (c == 2) {
					this.cd3 = (String) row[0];
					this.cm3 = (String) row[1];
				} else if (c == 3) {
					this.cd4 = (String) row[0];
					this.cm4 = (String) row[1];
				}
				c++;
				if (c >= 4)
					break; // Only store up to 4 comments
			}
		}
	}

}
