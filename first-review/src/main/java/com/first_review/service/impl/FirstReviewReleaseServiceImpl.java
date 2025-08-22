package com.first_review.service.impl;

import com.emlis.common.dto.RecordRow;
import com.first_review.constant.FirstReviewVariables;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class FirstReviewReleaseServiceImpl {
    private final GroupServiceimpl groupServiceimpl;

    private static final Map<String, Object> billingPanelMap = new HashMap<>();

    public String fetchRecGroup(String key) {
        return billingPanelMap.containsKey(key) ? (String) billingPanelMap.get(key) : FirstReviewVariables.NO_FLAG;
    }

    public static boolean recGroupExist(String key) {
        return billingPanelMap.containsKey(key);
    }

    public void addRowRecGroup(String groupName, String testCode, String panelStr) {
        RecordRow row = new RecordRow();
        row.setColumnValue("TestCode", testCode);
        row.setColumnValue("PanelStr", panelStr);
        groupServiceimpl.addRowToRecordGroup(groupName, row);
    }

    public void updateRecGroupForBillYn(String groupName, String testCode, String chargedYn) {
        if (groupServiceimpl.recordGroupExists(groupName)) {
            int rowCount = groupServiceimpl.getTotalRowCount(groupName);

            for (int i = 0; i < rowCount; i++) {
                RecordRow row = groupServiceimpl.fetchRecordRow(groupName, i);

                if (row != null && testCode.equals(row.getColumnValue("TestCode"))) {
                    row.setColumnValue("ChargedYN", chargedYn);
                    break;
                }
            }
        }
    }
    public void updateRecGroup(String groupName, String testCode, String panelStr) {
        if (groupServiceimpl.recordGroupExists(groupName)) {
            int rowCount = groupServiceimpl.getTotalRowCount(groupName);

            for (int i = 0; i < rowCount; i++) {
                RecordRow row = groupServiceimpl.fetchRecordRow(groupName, i);

                if (row != null && testCode.equals(row.getColumnValue("TestCode"))) {
                    row.setColumnValue("PanelStr", panelStr);
                    break; // match PL/SQL EXIT behavior
                }
            }
        }
    }
    public String fetchRecGroupForBillYn(String groupName, String testCode) {
        if (groupServiceimpl.recordGroupExists(groupName)) {
            int rowCount = groupServiceimpl.getTotalRowCount(groupName);

            for (int i = 0; i < rowCount; i++) {
                RecordRow row = groupServiceimpl.fetchRecordRow(groupName, i);

                if (row != null && testCode.equals(row.getColumnValue("TestCode"))) {
                    return row.getColumnValue("ChargedYN").toString(); // returns immediately on match
                }
            }
        }
        return null; // return null if no match is found
    }
    public void deleteRecGroup(String groupName) {
        if (groupServiceimpl.recordGroupExists(groupName)) {
            groupServiceimpl.deleteGroup(groupName);
        }
    }




}
