package com.user.repository;

import com.user.model.MenuOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for `MenuOption`.
 */
@Repository
public interface MenuOptionRepository extends JpaRepository<MenuOption, String> {
    /**
     * Retrieves menu details for a given MENU_ID.
     *
     * @param menuId the menu ID
     * @return the menu details
     */
    @Query(value = "SELECT * FROM SM_MENU_DTl WHERE MENU_ID = :menuId", nativeQuery = true)
    Optional<MenuOption> findMenuDetailsByMenuId(@Param("menuId") String menuId);

    /**
     * Retrieves the submenu details for a given menu ID.
     *
     * @param menuId the ID of the menu whose submenu details are to be retrieved
     * @return a list of object arrays containing submenu details for the specified menu ID
     */
    @Query(value = "SELECT * FROM SM_MENU_DTl WHERE MENU_ID = :menuId",nativeQuery = true)
    List<Object[]> findSubMenuDetailsByMenuId(@Param("menuId") String menuId);

}

