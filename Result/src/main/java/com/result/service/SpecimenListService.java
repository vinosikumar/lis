package com.result.service;

import com.result.dto.SpecimenListRequestDto;

import java.io.IOException;
import java.util.Map;

public interface SpecimenListService {

    void newFormInit(SpecimenListRequestDto requestDto) throws IOException, InterruptedException;

    void postQueryHeaderBlk(SpecimenListRequestDto requestDto) throws IOException, InterruptedException;

    void buildDiffQuery(SpecimenListRequestDto requestDto);

    void getSiteDetails(String performSite, String sectionCode, String facilityId, String userId, String languageId) throws IOException, InterruptedException;

    void buildResQuery(SpecimenListRequestDto requestDto);

    void buildTechReviewQuery(SpecimenListRequestDto requestDto);

    void buildAbnrReviewWhereClause(SpecimenListRequestDto requestDto);

    void buildNormReviewWhereClause(SpecimenListRequestDto requestDto);

    void buildHistoReqTaskWhereClause(SpecimenListRequestDto requestDto);

    void buildHistoSampleDetailsWhereClause(SpecimenListRequestDto requestDto);

    void buildHistoPerTaskWhereClause(SpecimenListRequestDto requestDto);

    void buildHistoGrossWhereClause(SpecimenListRequestDto requestDto);

    void buildMalariaWhereClause(SpecimenListRequestDto requestDto);

    void buildReticQuery(SpecimenListRequestDto requestDto);

    void buildProcessSheetQuery(SpecimenListRequestDto requestDto);

    String getErrorMessageByErrorCode(String errorCode, String languageId);

    Map<String, Object> populateListsInCurrFunction(String functionId, String languageId);

    void appCustomize(SpecimenListRequestDto requestDto) throws IOException, InterruptedException;
}
