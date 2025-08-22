package com.result.model;

import com.result.model.compositekeys.SyProgParamId;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "SY_PROG_PARAM", schema = "IBAEHIS")
public class SyProgParam {

	@EmbeddedId
	private SyProgParamId id;

	@Column(name = "PGM_DATE", length = 30)
	private String pgmDate;

	@Column(name = "PARAM1", length = 30)
	private String param1;

	@Column(name = "PARAM2", length = 30)
	private String param2;

	@Column(name = "PARAM3", length = 30)
	private String param3;

	@Column(name = "PARAM4", length = 30)
	private String param4;

	@Column(name = "PARAM5", length = 30)
	private String param5;

	@Column(name = "PARAM6", length = 30)
	private String param6;

	@Column(name = "PARAM7", length = 30)
	private String param7;

	@Column(name = "PARAM8", length = 30)
	private String param8;

	@Column(name = "PARAM9", length = 30)
	private String param9;

	@Column(name = "PARAM10", length = 30)
	private String param10;

	@Column(name = "PARAM11", length = 30)
	private String param11;

	@Column(name = "PARAM12", length = 30)
	private String param12;

	@Column(name = "PARAM13", length = 30)
	private String param13;

	@Column(name = "PARAM14", length = 30)
	private String param14;

	@Column(name = "PARAM15", length = 30)
	private String param15;

	@Column(name = "PARAM16", length = 100)
	private String param16;

	@Column(name = "PARAM17", length = 30)
	private String param17;

	@Column(name = "PARAM18", length = 30)
	private String param18;

	@Column(name = "PARAM19", length = 30)
	private String param19;

	@Column(name = "PARAM20", length = 30)
	private String param20;

	@Column(name = "PARAM21", length = 30)
	private String param21;

	@Column(name = "PARAM22", length = 30)
	private String param22;

	@Column(name = "PARAM23", length = 30)
	private String param23;

	@Column(name = "PARAM24", length = 30)
	private String param24;

	@Column(name = "PARAM25", length = 30)
	private String param25;

	@Column(name = "PARAM26", length = 30)
	private String param26;

	@Column(name = "PARAM27", length = 30)
	private String param27;

	@Column(name = "PARAM28", length = 30)
	private String param28;

	@Column(name = "PARAM29", length = 30)
	private String param29;

	@Column(name = "PARAM30", length = 30)
	private String param30;
}
