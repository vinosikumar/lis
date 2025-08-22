package com.order.service;

import com.order.dto.OrderRequestDto;
import java.io.IOException;

public interface PreInsertHeaderService {

    void rlBuildOrQuestText(OrderRequestDto orderRequestDto) throws IOException, InterruptedException;
}
