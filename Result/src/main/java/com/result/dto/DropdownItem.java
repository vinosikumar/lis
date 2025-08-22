package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Represents an item in a dropdown list used in the UI or other selection mechanisms.
 * Contains a serial number, a display label, and a value for the dropdown option.
 * 
 * <p>This class is commonly used to standardize dropdown elements across various modules.</p>
 * 
 * <p>Example usage:</p>
 * <pre>
 *     DropdownItem item = new DropdownItem("1", "Male", "M");
 * </pre>
 * <pre>
 *     DropdownItem item = new DropdownItem("R", "U", "S");
 * </pre>
 * 
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DropdownItem {
    private Integer serialNo;
    private String label;
    private String value;
}
