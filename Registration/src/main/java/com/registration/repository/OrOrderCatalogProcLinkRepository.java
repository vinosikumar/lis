package com.registration.repository;

import com.registration.model.OrOrderCatalogProcLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrOrderCatalogProcLinkRepository extends JpaRepository<OrOrderCatalogProcLink, String> {
    List<OrOrderCatalogProcLink> findByOrderCatalogCodeAndDefaultYnNot(String orderCatalogCode, String defaultYn);
}
