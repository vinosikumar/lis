package com.user.service;

import com.user.exception.ResourceNotFoundException;
import com.user.model.MenuOption;
import com.user.repository.MenuOptionRepository;
import com.user.repository.ResponsibilityRepository;
import com.user.service.impl.ResponsibilityServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ResponsibilityServiceImplTest {

    @Mock private ResponsibilityRepository responsibilityRepository;
    @Mock private MenuOptionRepository menuOptionRepository;

    @InjectMocks
    private ResponsibilityServiceImpl ResponsibilityServiceImpl;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getMenuDetailsByResponsibilityIdSuccess(){
        String responsibilityId = "responsibilityId";
        when(responsibilityRepository.findMenuIdByResponsibilityId(responsibilityId)).thenReturn("menuId");
        MenuOption menuOption = new MenuOption();
        when(menuOptionRepository.findMenuDetailsByMenuId(any())).thenReturn(Optional.of(menuOption));
        assertNotNull(ResponsibilityServiceImpl.getMenuDetailsByResponsibilityId(responsibilityId));
    }

    @Test
    void getMenuDetailsByResponsibilityIdFailure(){
        String responsibilityId = "responsibilityId";
        when(responsibilityRepository.findMenuIdByResponsibilityId(responsibilityId)).thenReturn(null);
        MenuOption menuOption = new MenuOption();
        when(menuOptionRepository.findMenuDetailsByMenuId(any())).thenReturn(Optional.of(menuOption));
        assertThrows(ResourceNotFoundException.class, () -> ResponsibilityServiceImpl.getMenuDetailsByResponsibilityId(responsibilityId));
    }

    @Test
    void getMenuDetailsByResponsibilityIdFailureWhenMenuOptionIsNull(){
        String responsibilityId = "responsibilityId";
        when(responsibilityRepository.findMenuIdByResponsibilityId(responsibilityId)).thenReturn("menuId");
        when(menuOptionRepository.findMenuDetailsByMenuId(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ResponsibilityServiceImpl.getMenuDetailsByResponsibilityId(responsibilityId));
    }

}
