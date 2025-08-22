package com.emlis.common.service;

public interface FormPropertyHandlerService {

    void setItemProperty(String formName, String blockName, String itemName, String userId, Object value);

    Object getItemProperty(String formName, String blockName, String itemName, String userId);

    void setBlockProperty(String formName, String blockName, String userId, String itemName, Object value);

    Object getBlockProperty(String formName, String blockName, String itemName, String userId);
}