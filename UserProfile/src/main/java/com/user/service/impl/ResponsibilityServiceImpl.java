package com.user.service.impl;

import com.user.dto.MenuOptionDTO;
import com.user.exception.ResourceNotFoundException;
import com.user.repository.MenuOptionRepository;
import com.user.repository.ResponsibilityRepository;
import com.user.service.ResponsibilityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;


/**
 * Implementation of `ResponsibilityService`.
 */
@Slf4j
@Service
public class ResponsibilityServiceImpl implements ResponsibilityService {

    private final ResponsibilityRepository responsibilityRepository;
    private final MenuOptionRepository menuRepository;

    public ResponsibilityServiceImpl(ResponsibilityRepository responsibilityRepository, MenuOptionRepository menuRepository) {
        this.responsibilityRepository = responsibilityRepository;
        this.menuRepository = menuRepository;
    }


    /**
     * Retrieves menu details for a given responsibility ID.
     *
     * @param responsibilityId the responsibility ID
     * @return the menu details
     */
    public MenuOptionDTO getMenuDetailsByResponsibilityId(String responsibilityId) {
        // Fetch MENU_ID based on RESP_ID
        String menuId = responsibilityRepository.findMenuIdByResponsibilityId(responsibilityId);
        if (menuId == null) {
            log.warn("No menu ID found for responsibility ID: {}", responsibilityId);
            throw new ResourceNotFoundException("No menu found for responsibility ID: " + responsibilityId);
        }

        log.info("Found menu ID: {} for responsibility ID: {}", menuId, responsibilityId);

        // Fetch menu details based on MENU_ID
        return menuRepository.findMenuDetailsByMenuId(menuId)
                .map(menu -> {
                    MenuOptionDTO menuOptionDTO = new MenuOptionDTO();
                    BeanUtils.copyProperties(menu, menuOptionDTO);
                    return menuOptionDTO;
                })
                .orElseThrow(() -> {
                    log.warn("No menu details found for menu ID: {}", menuId);
                    return new ResourceNotFoundException("No menu details found for menu ID: " + menuId);
                });
    }
}