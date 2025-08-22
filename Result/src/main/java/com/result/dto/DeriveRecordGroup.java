package com.result.dto;


import com.emlis.common.dto.RecordRow;

import java.util.ArrayList;
import java.util.List;

public class DeriveRecordGroup {
    private String groupName;
    private List<RecordRow> rows;

    public DeriveRecordGroup(String groupName) {
        this.groupName = groupName;
        this.rows = new ArrayList<>();
    }

    public void addRow(RecordRow row) {
        rows.add(row);
    }

    public void deleteRow(RecordRow row) {
        rows.remove(row);
    }

    public RecordRow getRow(int index) {
        if (index >= 0 && index < rows.size()) {
            return rows.get(index);
        }
        return null;
    }

    public int getRowCount() {
        return rows.size()-1;
    }

    public String getGroupName() {
        return groupName;
    }

    public List<RecordRow> getAllRows() {
        return new ArrayList<>(rows);
    }

    public void deleteAllRows(){
        rows.clear();
    }
}