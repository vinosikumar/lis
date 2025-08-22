package com.registration.service;

import com.registration.dto.SubmitRegistrationRequestDTO;

import java.io.IOException;

public interface PostInsertHeaderBlkService {

    void handlePostInsert(SubmitRegistrationRequestDTO registrationRequestDTO) throws IOException, InterruptedException;
}
