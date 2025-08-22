package com.result.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class ResultTestRecordGroupDTO {

	static List<TestRecord> testRecords;

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class TestRecord {
		private String grouptTestCode;
		private String testCode;
		private String status;

	}

	public static void add(String groupName, TestRecord testCode) {
		TestRecord newRecord = new TestRecord(testCode.getGrouptTestCode(), testCode.getTestCode(),
				testCode.getStatus());
		if (testRecords == null) {
		    testRecords = new ArrayList<>();
		}
		ResultTestRecordGroupDTO.testRecords.add(newRecord);

	}

	public static Map<Integer,TestRecord> fetchRecGroup(String groupName, int cnt) {
		int fetchedCount = 0;
		Map<Integer,TestRecord> mp=new HashMap<>();
		for (TestRecord records : testRecords) {
			if (fetchedCount < cnt) {
				mp.put(fetchedCount, records);
				fetchedCount++;
			}
		}
		return mp;
	}
	public static int totalRowCounts()
	{
		return testRecords.size();
	}

}
