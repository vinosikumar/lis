package com.registration.dto;

import com.registration.constant.ColumnType;

import java.util.HashMap;
import java.util.Map;

public class RecordRow {

    private final Map<String, Object> columnValues = new HashMap<>();

    public void setColumnValue(String columnName, Object value) {
        columnValues.put(columnName, value);
    }

    public Object getColumnValue(String columnName) {
        return columnValues.get(columnName);
    }

    public Map<String, Object> getAllColumns() {
        return new HashMap<>(columnValues);
    }

    public void addColumn(String columnName, ColumnType type, int size) {
        // Initialize column with a default value based on its type
        switch (type) {
            case NUMBER:
                columnValues.put(columnName, 0);
                break;
            case CHAR:
                columnValues.put(columnName, "");
                break;
        }
    }
}
