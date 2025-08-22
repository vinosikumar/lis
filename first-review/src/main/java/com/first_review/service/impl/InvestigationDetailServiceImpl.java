package com.first_review.service.impl;
import com.emlis.common.dto.BloodTestDTO;
import com.emlis.common.dto.TurnAroundTimeDTO;
import com.emlis.common.repository.AllowableCommentCodeRepository;
import com.emlis.common.repository.OrderCatalogRepository;
import com.emlis.common.repository.RlRequestHeaderRepository;
import com.emlis.common.repository.RlTestResultRepository;
import com.first_review.constant.FirstReviewVariables;
import com.first_review.dto.DetailBlockDTO;
import com.first_review.dto.PreUpdateDTO;
import com.first_review.enums.YesOrNoValue;
import com.first_review.exception.BusinessException;

import com.first_review.repository.*;
import com.first_review.service.InvestigationDetailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BinaryOperator;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvestigationDetailServiceImpl implements InvestigationDetailService {

    private final RlParamRepository rlParamRepository;

    private final BTCheckForBloodGroupRepository bloodGroupRepository;
    private final RbcPhenotypeRepository rbcPhenotypeRepository;
    private final AllowableCommentCodeRepository allowableCommentCodeRepository;
    private final RlRefferedSpecimensRepository rlRefferedSpecimensRepository;
    private final FirstReviewRepository firstReviewRepository;
    private final BtCheckForRehsusRepository btCheckForRehsusRepository;
    private final RlTestResultRepository rlTestResultRepository;
    private final OrderCatalogRepository orderCatalogRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    /**
     * Procedure : CHECK_NUM_RESULT_CHANGED_YN
     * Determines whether the numeric result in the provided {@link DetailBlockDTO} has changed.
     * This method analyzes the numeric result contained within the {@code detailBlk} object and
     * compares it against a reference or previous value (implementation-dependent) to assess
     * whether a change has occurred.
     *
     * @param detailBlk The {@code DetailBlockDTO} object containing the numeric result to be checked.
     * @throws NullPointerException
     * @return A {@code String} indicating whether the result has changed ("Y" for Yes, "N" for No).
     */

    @Override
    public String checkNumResultChangedYn(DetailBlockDTO detailBlk, String vNumResultChangedYn)throws NullPointerException {
        BinaryOperator<String> nvl = (value, defaultValue) -> value == null ? defaultValue : value;
        if (!nvl.apply(detailBlk.getNumericPrefix(), "+").equals(nvl.apply(detailBlk.getNumericPrefix0(), "+")) ||
                !nvl.apply(detailBlk.getNumericResult(), "!!!!!").equals(nvl.apply(detailBlk.getNumericResult0(), "!!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentCode1(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentCode10(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentCode2(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentCode20(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentCode3(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentCode30(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentCode4(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentCode40(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentDesc1(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentDesc10(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentDesc2(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentDesc20(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentDesc3(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentDesc30(), "!!!!")) ||
                !nvl.apply(detailBlk.getResultCommentDesc4(), "!!!!").equals(nvl.apply(detailBlk.getResultCommentDesc40(), "!!!!"))) {
            vNumResultChangedYn = YesOrNoValue.YES.getValue();
        } else {
            vNumResultChangedYn = YesOrNoValue.NO.getValue();
        }
        log.info("Numeric result changed flag: {}", vNumResultChangedYn);
        return vNumResultChangedYn;
    }




    /**
     * procedure : insert_blood_rhesus
     * Processes blood test results for a given test code and sets flags/values
     * depending on validation logic for blood group, rhesus, antibodies, phenotypes, etc.
     *
     * @param preUpdateDTO Data Transfer Object containing the test code and result comments.
     * @throws DataAccessException
     */
    public void insertBloodRhesus(PreUpdateDTO preUpdateDTO) throws DataAccessException{
        validateNotNull(preUpdateDTO, "preUpdateDTO");
        validateNotNull(preUpdateDTO.getTestCode(), "testCode");
        String testCode = preUpdateDTO.getTestCode();
        BloodTestDTO allBloodTestParams = rlParamRepository.findAllBloodTestParams();
        if (allBloodTestParams == null) {
            log.error("Blood test parameters not found");
            throw new BusinessException(HttpStatus.BAD_REQUEST.value()+ "","Blood test parameters could not be loaded");
        }
        String vStat = "";
        String ndBloodGroupValue = "";
        String ndBloodGroupYn = "";
        String ndRhesusYn = "";
        String ndRhesusValue = "";
        String ndAntibodyYn = "";
        String ndAntibodyValue = "";
        String ndRhPhenoTypeTestValue = "";
        String ndRhPhenoTypeTestYn = "";
        String ndAntibodyScrnTestYn = "";
        String ndRbcPhenoTypeYn = "";
        String ndRbcPhenoValue = "";
        if (testCode.equals(allBloodTestParams.getBloodGroupTest())) {
            vStat = checkForBloodGroup(preUpdateDTO.getResultCommentCode1());
            if (FirstReviewVariables.YES_FLAG.equals(Optional.ofNullable(vStat).orElse(FirstReviewVariables.NO_FLAG))) {
                ndBloodGroupValue = preUpdateDTO.getResultCommentCode1();
                ndBloodGroupYn = FirstReviewVariables.YES_FLAG;
            } else {
                ndBloodGroupYn = FirstReviewVariables.NO_FLAG;
                ndBloodGroupValue = null;
            }
        } else if (testCode.equals(allBloodTestParams.getRhesusTest())) {
            vStat = chechForRehsus(preUpdateDTO.getResultCommentCode1());

            if (FirstReviewVariables.YES_FLAG.equals(Optional.ofNullable(vStat).orElse(FirstReviewVariables.NO_FLAG))) {
                ndRhesusYn = FirstReviewVariables.YES_FLAG;
                ndRhesusValue = preUpdateDTO.getResultCommentCode1();
            } else {
                ndRhesusYn = FirstReviewVariables.NO_FLAG;
                ndRhesusValue = null;
            }

        } else if (testCode.equals(allBloodTestParams.getAntibodyTest())) {
            vStat = checkForAntibody(preUpdateDTO.getResultCommentCode1());
            if (FirstReviewVariables.YES_FLAG.equals(Optional.ofNullable(vStat).orElse(FirstReviewVariables.NO_FLAG))) {
                ndAntibodyYn = FirstReviewVariables.YES_FLAG;
                ndAntibodyValue = preUpdateDTO.getResultCommentCode1();
            } else {
                ndAntibodyYn = FirstReviewVariables.NO_FLAG;
                ndAntibodyValue = null;
            }

        } else if (preUpdateDTO.getTestCode().equals(allBloodTestParams.getRhPhenoTypeTest())) {
            ndRhPhenoTypeTestValue = preUpdateDTO.getResultCommentCode1();
            ndRhPhenoTypeTestYn = FirstReviewVariables.YES_FLAG;

        } else if (preUpdateDTO.getTestCode().equals(allBloodTestParams.getAntibodyScrnTest())) {
            boolean isPositive = allBloodTestParams.getAntibodyPosResult().equals(preUpdateDTO.getResultCommentCode1());
            if (isPositive) {
                ndAntibodyScrnTestYn = FirstReviewVariables.YES_FLAG;
            } else {
                ndAntibodyScrnTestYn = FirstReviewVariables.NO_FLAG;
            }
        } else if (preUpdateDTO.getTestCode().equals(allBloodTestParams.getRbcPhenoTypeTest())) {

            vStat = checkForRbcPhenoTypeTest(preUpdateDTO.getResultCommentCode1());
            if (FirstReviewVariables.YES_FLAG.equals(Optional.ofNullable(vStat).orElse(FirstReviewVariables.NO_FLAG))) {
                ndRbcPhenoTypeYn = FirstReviewVariables.YES_FLAG;
                ndRbcPhenoValue = preUpdateDTO.getResultCommentCode1();
            } else {
                ndRbcPhenoTypeYn = FirstReviewVariables.NO_FLAG;
                ndRbcPhenoValue = null;
            }
        }
    }


    /**
     * Procedure : RESULT_COMMENT_CRITICAL_CHECK
     * Determines whether a result comment code for a given test is considered critical.
     * <p>
     * This method queries the {@code allowableCommentCodeRepository} to check if the provided
     * result comment code is marked as requiring notification (i.e., critical). Based on the
     * {@code notifyYn} value retrieved, it returns a corresponding indicator string.
     * </p>
     *
     * @param testCode           The code of the test for which the result comment is being checked.
     * @param pResultCommentCode The result comment code to evaluate.
     * @return {@code "CRITICAL_RANGE_YN_VA"} if the comment is marked for notification (i.e., critical),
     * otherwise {@code "NORMAL_VA"}.
     */
    public String resultCommentCriticalCheck(String testCode, String pResultCommentCode) throws DataAccessException {
        String notifyYn = allowableCommentCodeRepository.findNotifyYnOrDefault(testCode, pResultCommentCode);
        return FirstReviewVariables.YES_FLAG.equals(notifyYn) ? FirstReviewVariables.CRITICAL_RANGE_YN_VA : FirstReviewVariables.NORMAL_VA;
    }

    /**
     * Procedure : SET_REFERREL_ATTR
     * Sets a referral attribute based on the count of referred specimens for a specific test.
     * <p>
     * This method checks whether any referred specimens exist for the provided parameters (specimen number,
     * operating facility ID, patient ID, and test code) by querying the {@code rlReferredSpecimensRepository}.
     * If the count of referred specimens is greater than zero, it returns a string indicating the specimen is referred;
     * otherwise, it returns {@code null}.
     * </p>
     *
     * @param specimenNo          The specimen number associated with the test.
     * @param operatingFacilityId The ID of the operating facility.
     * @param patientId           The patient ID associated with the test.
     * @param testCode            The test code for which the referral attribute is being set.
     * @return {@code "REFERREDOUT_VA"} if referred specimens are found; otherwise, {@code null}.
     */
    public String setReferrelAttr(String specimenNo, String operatingFacilityId, String patientId, String testCode) throws DataAccessException {
        int vCount = rlRefferedSpecimensRepository.countReferredSpecimensWhenDateIsNotNull(operatingFacilityId, specimenNo, patientId, testCode);
        return vCount > 0 ? FirstReviewVariables.REFERREDOUT_VA : null;
    }


    /**
     * Conversion of PL/SQL procedure CHECK_FOR_RBC_PHENO_TYPE_TEST
     *
     * @param resultCommentCode1 incoming VARCHAR2
     * @return 'Y' if a row exists in BT_RBC_PHENOTYPE_CODE for that code, otherwise
     *         'N'
     */

    public String checkForRbcPhenoTypeTest(String resultCommentCode1) throws DataAccessException{
        long count = rbcPhenotypeRepository.countByRbcPhenotypeCode(resultCommentCode1);

        return (count == 0) ? FirstReviewVariables.NO_FLAG : FirstReviewVariables.YES_FLAG;

    }

    /**
     * Check if the given antibody code exists.
     * CHECK_FOR_ANTIBODY
     * @param resultCommentCode the antibody code to check
     * @return 'Y' if exists, 'N' otherwise
     */
    public String checkForAntibody(String resultCommentCode) throws DataAccessException{
        long count = firstReviewRepository.countByAntibodyCode(resultCommentCode);

        if (count == 0) {
            return "N";
        } else {
            return "Y";
        }
    }

    private static void validateNotNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
    }

    /**
     * procedure: check_for_blood_group
     *
     * @param vResultCommentCode
     * @return a string
     */
    private String checkForBloodGroup(String vResultCommentCode) throws DataAccessException{
        long count = bloodGroupRepository.countByBloodGroup(vResultCommentCode);
        return count == 0 ? FirstReviewVariables.NO_FLAG : FirstReviewVariables.YES_FLAG;
    }


    /**
     * procedure: check_for_rhesus
     *
     * @param vResultCommentCode
     * @return a string
     */
    private String chechForRehsus(String vResultCommentCode) throws DataAccessException {
        log.debug("Checking Rhesus status for result comment code: {}", vResultCommentCode);

        long count = btCheckForRehsusRepository.countByRhesusCode(vResultCommentCode);
        log.debug("Rhesus check completed. Count: {}", count);
        return count == 0 ? FirstReviewVariables.NO_FLAG : FirstReviewVariables.YES_FLAG;

    }


    /**
     * Procedure : GET_PROITITY_STAT_TIME
     * Retrieves the priority status time for a given specimen and related parameters.
     * <p>
     * This method fetches the priority status time based on the provided specimen number,
     * facility ID, patient ID, section code, and urgent indicator. The logic for determining
     * the priority status time is not detailed here, but it's assumed to be implemented within
     * the method's body or external service.
     * </p>
     *
     * @param specimenNo      The specimen number associated with the test.
     * @param facilityId      The ID of the facility where the test is being performed.
     * @param patientId       The unique ID of the patient.
     * @param sectionCode     The code representing the section or category of the test.
     * @param urgentIndicator The indicator that marks the test as urgent, if applicable.
     */
    @Override
    public void getProitityStatTime(String specimenNo, String facilityId, String patientId, String sectionCode, String urgentIndicator) throws DataAccessException {
        log.info("Entering getProitityStatTime method with specimenNo: {}, facilityId: {}, patientId: {}, sectionCode: {}, urgentIndicator: {}",
                specimenNo, facilityId, patientId, sectionCode, urgentIndicator);
        int vStatWtaTime = 0;
        int vUrgeWtaTime = 0;
        int vRoutWtaTime = 0;
        int vStatTaTime = 0;
        int vUrgeTaTime = 0;
        int vRoutTaTime = 0;
        Integer vStatWtaTime1;
        String vStatWtaType1;
        int vUrgeWtaTime1 = 0;
        String vUrgeWtaType1;
        Integer vRoutWtaTime1;
        String vRoutWtaType1;
        Integer vStatTaTime1;
        String vStatTaType1;
        Integer vUrgeTaTime1;
        String vUrgeTaType1;
        Integer vRoutTaTime1;
        String vRoutTaType1;
        int vTatPinkFlag = 0;
        int vTatYellowFlag = 0;
        List<String> testCodes = rlTestResultRepository.findTestCodes(specimenNo, facilityId, patientId, sectionCode);
        for (String value : testCodes) {
            TurnAroundTimeDTO turnAroundTimesByTestCode = orderCatalogRepository.findTurnAroundTimesByTestCode(value);
            vStatWtaTime1 = turnAroundTimesByTestCode.getStatWarnTurnAroundTime();
            vStatWtaType1 = turnAroundTimesByTestCode.getStatWarnTurnAroundType();
            vUrgeWtaTime1 = turnAroundTimesByTestCode.getUrgeWarnTurnAroundTime();
            vUrgeWtaType1 = turnAroundTimesByTestCode.getUrgeWarnTurnAroundType();
            vRoutWtaTime1 = turnAroundTimesByTestCode.getRoutWarnTurnAroundTime();
            vRoutWtaType1 = turnAroundTimesByTestCode.getRoutWarnTurnAroundType();
            vStatTaTime1 = turnAroundTimesByTestCode.getStatTurnAroundTime();
            vStatTaType1 = turnAroundTimesByTestCode.getStatTurnAroundType();
            vUrgeTaTime1 = turnAroundTimesByTestCode.getUrgentTurnAroundTime();
            vUrgeTaType1 = turnAroundTimesByTestCode.getUrgentTurnAroundType();
            vRoutTaTime1 = turnAroundTimesByTestCode.getRoutineTurnAroundTime();
            vRoutTaType1 = turnAroundTimesByTestCode.getRoutineTurnAroundType();
            log.debug("Turnaround times for test code {}: StatWtaTime1: {}, UrgeWtaTime1: {}, RoutWtaTime1: {}, StatTaTime1: {}, UrgeTaTime1: {}, RoutTaTime1: {}",
                    value, vStatWtaTime1, vUrgeWtaTime1, vRoutWtaTime1, vStatTaTime1, vUrgeTaTime1, vRoutTaTime1);
            if (FirstReviewVariables.S.equals(urgentIndicator) && vStatWtaTime1 > 0) {
                vStatWtaTime = calculateStatWtaTime(vStatWtaTime, vStatWtaTime1, vStatWtaType1);
                log.debug("Updated vStatWtaTime: {}", vStatWtaTime);
            } else if (FirstReviewVariables.R.equals(urgentIndicator) && vRoutWtaTime1 > 0) {
                vRoutWtaTime = calculateRoutWtaTime(vRoutWtaTime, vRoutWtaTime1, vRoutWtaType1, vStatWtaTime1);
                log.debug("Updated vRoutWtaTime: {}", vRoutWtaTime);
            } else if (FirstReviewVariables.U.equals(urgentIndicator) && vUrgeWtaTime1 > 0) {
                vUrgeWtaTime = calculateUrgeWtaTime(vUrgeWtaTime, vUrgeWtaTime1, vUrgeWtaType1);
                log.debug("Updated vUrgeWtaTime: {}", vUrgeWtaTime);
            }
            if (FirstReviewVariables.S.equals(urgentIndicator) && vStatTaTime1 > 0) {
                vStatTaTime = calculateStatTime(vStatTaTime, vStatTaTime1, vStatTaType1, vStatWtaTime1);
                log.debug("Updated vStatTaTime: {}", vStatTaTime);
            } else if (FirstReviewVariables.R.equals(urgentIndicator) && vRoutTaTime1 > 0) {
                vRoutTaTime = calculateRoutTime(vRoutTaTime, vRoutTaTime1, vRoutTaType1, vStatTaTime1);
                log.debug("Updated vRoutTaTime: {}", vRoutTaTime);
            } else if (FirstReviewVariables.U.equals(urgentIndicator) && vUrgeWtaTime1 > 0) {
                vUrgeTaTime = calculateUrgentTime(vUrgeTaTime, vUrgeTaTime1, vUrgeTaType1);
                log.debug("Updated vUrgeTaTime: {}", vUrgeTaTime);
            }
        }
        processTatPinkFlagAndTatYellowFlag(specimenNo, facilityId, patientId, sectionCode, urgentIndicator, vUrgeTaTime, vTatPinkFlag, vTatYellowFlag, vUrgeWtaTime, vRoutTaTime, vRoutWtaTime, vStatTaTime, vStatWtaTime);
        log.info("Exiting getProitityStatTime method.");
    }

    /**
     * Calculates the effective static wait time based on the provided type and value.
     * The method adjusts the input static wait time according to the specified time type
     * (e.g., minutes, hours, days, weeks, months). If the current static wait time is
     * zero or exceeds the recalculated value, it is updated accordingly.
     *
     * @param vStatWtaTime   the current static wait time in minutes
     * @param vStatWtaTime1  the input value to be converted based on the time type
     * @param vStatWtaType1  the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months)
     * @return               the updated static wait time in minutes
     */
    private int calculateStatWtaTime(int vStatWtaTime, int vStatWtaTime1, String vStatWtaType1) {
        int calculatedTime = switch (vStatWtaType1) {
            case FirstReviewVariables.M -> vStatWtaTime1;
            case FirstReviewVariables.H -> vStatWtaTime1 * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.D -> vStatWtaTime1 * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.W -> vStatWtaTime1 * FirstReviewVariables.DAYS_IN_WEEK * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.L, FirstReviewVariables.YES_FLAG -> calculateMonthlyTime(vStatWtaTime1);
            default -> vStatWtaTime;
        };
        log.info("Calculated time in minutes: " + calculatedTime);
        if (vStatWtaTime == 0 || vStatWtaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vStatWtaTime as final result.");
        return vStatWtaTime;
    }

    /**
     * Calculates the effective routine wait time based on the provided type and value.
     * The method adjusts the input routine wait time according to the specified time type
     * (e.g., minutes, hours, days, weeks, months). If the current routine wait time is
     * zero or exceeds the recalculated value, it is updated accordingly.
     *
     * @param vRoutWtaTime   the current routine wait time in minutes
     * @param vRoutWtaTime1  the input value to be converted based on the time type
     * @param vRoutWtaType1  the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months)
     * @param vStatWtaTime1  the static wait time used for calculations when the type is "D" or other relevant types
     * @return               the updated routine wait time in minutes
     */
    private int calculateRoutWtaTime(int vRoutWtaTime, int vRoutWtaTime1, String vRoutWtaType1, int vStatWtaTime1) {
        int calculatedTime = switch (vRoutWtaType1) {
            case FirstReviewVariables.M -> vRoutWtaTime1;
            case FirstReviewVariables.H -> vRoutWtaTime1 * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.D -> vStatWtaTime1 * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.W -> vRoutWtaTime1 * FirstReviewVariables.DAYS_IN_WEEK * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.L, FirstReviewVariables.YES_FLAG -> calculateMonthlyTime(vRoutWtaTime1);
            default -> vRoutWtaTime;
        };
        log.info("Calculated time in minutes: " + calculatedTime);
        if (vRoutWtaTime == 0 || vRoutWtaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vRoutWtaTime as final result.");
        return vRoutWtaTime;
    }


    /**
     * Calculates the effective urgent wait time based on the provided type and value.
     * The method adjusts the input urgent wait time according to the specified time type
     * (e.g., minutes, hours, days, weeks, months, years). If the current urgent wait time is
     * zero or exceeds the recalculated value, it is updated accordingly.
     *
     * @param vUrgeWtaTime   the current urgent wait time in minutes
     * @param vUrgeWtaTime1  the input value to be converted based on the time type
     * @param vUrgeWtaType1  the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months, "Y" for years)
     * @return               the updated urgent wait time in minutes
     */
    private int calculateUrgeWtaTime(int vUrgeWtaTime, int vUrgeWtaTime1, String vUrgeWtaType1) {
        int calculatedTime = switch (vUrgeWtaType1) {
            case FirstReviewVariables.M -> vUrgeWtaTime1;
            case FirstReviewVariables.D -> vUrgeWtaTime1 * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.W -> vUrgeWtaTime1 * FirstReviewVariables.DAYS_IN_WEEK * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.L -> calculateMonthlyTime(vUrgeWtaTime1);
            case FirstReviewVariables.YES_FLAG -> calculateMonthlyTime(vUrgeWtaTime1 * 12);
            default -> vUrgeWtaTime;
        };
        log.info("Calculated time in minutes: " + calculatedTime);
        if (vUrgeWtaTime == 0 || vUrgeWtaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vUrgeWtaTime as final result.");
        return vUrgeWtaTime;
    }

    /**
     * Calculates the effective static turnaround time based on the provided type and value.
     * The method adjusts the input static turnaround time according to the specified time type
     * (e.g., minutes, hours, days, weeks, months). If the current static turnaround time is zero
     * or exceeds the recalculated value, it is updated accordingly.
     *
     * @param vStatTaTime    the current static turnaround time in minutes
     * @param vStatTaTime1   the input value to be converted based on the time type
     * @param vStatTaType1   the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months)
     * @param vStatWtaTime1  the static wait time used for calculations when the type is "D" or other relevant types
     * @return               the updated static turnaround time in minutes
     */
    private int calculateStatTime(int vStatTaTime, int vStatTaTime1, String vStatTaType1, int vStatWtaTime1) {
        int calculatedTime = switch (vStatTaType1) {
            case FirstReviewVariables.M -> vStatTaTime1;
            case FirstReviewVariables.H -> vStatTaTime1 * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.D -> vStatTaTime1 * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.W -> vStatTaTime1 * FirstReviewVariables.DAYS_IN_WEEK * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.L, FirstReviewVariables.YES_FLAG -> calculateMonthlyTime(vStatTaTime1);
            default -> vStatTaTime;
        };
        if (FirstReviewVariables.YES_FLAG.equals(vStatTaType1) && (vStatTaTime == 0 || vStatTaTime > calculatedTime)) {
            log.info("Time type is Year and condition met: returning vStatWtaTime1 = " + vStatWtaTime1);
            return vStatWtaTime1;
        }
        if (vStatTaTime == 0 || vStatTaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vStatTaTime as final result.");
        return vStatTaTime;
    }

    /**
     * Calculates the effective routine turnaround time based on the provided type and value.
     * The method adjusts the input turnaround time based on the time unit type (e.g., minutes, hours, days, weeks, months).
     * If the current routine turnaround time is zero or exceeds the recalculated value, it is updated.
     *
     * @param vRoutTaTime   the current routine turnaround time in minutes
     * @param vRoutTaTime1  the input value to be converted based on the time type
     * @param vRoutTaType1  the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L" for months)
     * @param vStatTaTime1  the static turnaround time used for calculations when the type is "D" or other relevant types
     * @return              the updated routine turnaround time in minutes
     */
    private int calculateRoutTime(int vRoutTaTime, int vRoutTaTime1, String vRoutTaType1, int vStatTaTime1) {
        int calculatedTime = switch (vRoutTaType1) {
            case FirstReviewVariables.M -> vRoutTaTime1;
            case FirstReviewVariables.H -> vRoutTaTime1 * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.D -> vStatTaTime1 * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.W -> vRoutTaTime1 * FirstReviewVariables.DAYS_IN_WEEK * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            case FirstReviewVariables.L, FirstReviewVariables.YES_FLAG -> calculateMonthlyTime(vRoutTaTime1);
            default -> vRoutTaTime;
        };
        log.info("Calculated time in minutes: " + calculatedTime);
        if (vRoutTaTime == 0 || vRoutTaTime > calculatedTime) {
            log.info("Returning calculated time as final result.");
            return calculatedTime;
        }
        log.info("Returning original vRoutTaTime as final result.");
        return vRoutTaTime;
    }

    /**
     * Calculates the total time in minutes for a given number of months.
     * The method determines the number of days between the current date and the last day of the current month,
     * and then calculates the corresponding time in minutes for the specified number of months to add.
     *
     * @param monthsToAdd the number of months to add for the calculation
     * @return            the total time in minutes for the specified number of months
     */
    private int calculateMonthlyTime(int monthsToAdd) {
        LocalDate now = LocalDate.now();
        log.info("Current date: " + now);
        LocalDate startOfRange = now.with(TemporalAdjusters.lastDayOfMonth());
        log.info("Start of range (end of current month): " + startOfRange);
        LocalDate endDate = startOfRange.plusMonths(monthsToAdd);
        log.info("End of range (end of future month): " + endDate);
        long daysBetween = ChronoUnit.DAYS.between(startOfRange, endDate);
        log.info("Days between: " + daysBetween);
        int minutes = (int) Math.round(daysBetween * 1440.0);
        log.info("Calculated minutes: " + minutes);
        return minutes;
    }

    /**
     * Calculates the effective urgent turnaround time based on the provided type and value.
     * The calculation adjusts the input time value according to its unit type (e.g., minutes, days, weeks, months, years).
     * If the current urgent turnaround time is zero or exceeds the recalculated value, it is updated.
     *
     * @param vUrgeTaTime     the current urgent turnaround time in minutes
     * @param vUrgeTaTime1    the input value to be converted based on the time type
     * @param vUrgeTaType1    the unit of time (e.g., "M" for minutes, "H" for hours, "D" for days, "W" for weeks, "L"/"Y" for months/years)
     * @return                the updated urgent turnaround time in minutes
     */
    private int calculateUrgentTime(int vUrgeTaTime, int vUrgeTaTime1, String vUrgeTaType1) {
        log.info("Calculating urgent time. Input: vUrgeTaTime = {}, vUrgeTaTime1 = {}, vUrgeTaType1 = {}", vUrgeTaTime, vUrgeTaTime1, vUrgeTaType1);
        if (FirstReviewVariables.M.equals(vUrgeTaType1)) {
            log.debug("Urgent type is MINUTES");
            if (vUrgeTaTime == 0 || vUrgeTaTime > vUrgeTaTime1) {
                log.debug("Updating vUrgeTaTime from {} to {}", vUrgeTaTime, vUrgeTaTime1);
                vUrgeTaTime = vUrgeTaTime1;
            }
        } else if (FirstReviewVariables.W.equals(vUrgeTaType1)) {
            log.debug("Urgent type is WEEKS");
            int convertedTime = vUrgeTaTime1 * FirstReviewVariables.DAYS_IN_WEEK * FirstReviewVariables.HOURS_IN_DAY * FirstReviewVariables.MINUTES_IN_HOUR;
            log.debug("Converted weeks to minutes: {}", convertedTime);
            if (vUrgeTaTime == 0 || vUrgeTaTime > convertedTime) {
                log.debug("Updating vUrgeTaTime from {} to {}", vUrgeTaTime, convertedTime);
                vUrgeTaTime = convertedTime;
            }
        } else if (FirstReviewVariables.YES_FLAG.equals(vUrgeTaType1)) {
            log.debug("Urgent type is YEARS");
            LocalDate lastDay = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
            int convertedTime = (int) Math.round(
                    ChronoUnit.DAYS.between(
                            lastDay,
                            lastDay.plusMonths(vUrgeTaTime1 * 12L)
                    ) * 1440.0
            );
            log.debug("Converted years to minutes: {}", convertedTime);
            if (vUrgeTaTime == 0 || vUrgeTaTime > convertedTime) {
                log.debug("Updating vUrgeTaTime from {} to {}", vUrgeTaTime, convertedTime);
                vUrgeTaTime = convertedTime;
            }
        }
        return vUrgeTaTime;
    }

    /**
     * Processes and determines the setting of pink and yellow TAT (Turnaround Time) flags
     * for a given specimen based on urgency level and various timing thresholds.
     * This method evaluates the turnaround and wait times for urgent, routine, and static processing,
     * and applies pink or yellow flags accordingly for the specimen.
     *
     * @param specimenNo      the unique identifier of the specimen
     * @param facilityId      the identifier of the facility handling the specimen
     * @param patientId       the patient’s identifier
     * @param sectionCode     the section or department code
     * @param urgentIndicator the indicator specifying the urgency level (e.g., U, R, S)
     * @param vUrgeTaTime     turnaround time for urgent cases (in minutes)
     * @param vTatPinkFlag    pink flag threshold (in minutes)
     * @param vTatYellowFlag  yellow flag threshold (in minutes)
     * @param vUrgeWtaTime    wait time threshold for urgent cases (in minutes)
     * @param vRoutTaTime     turnaround time for routine cases (in minutes)
     * @param vRoutWtaTime    wait time threshold for routine cases (in minutes)
     * @param vStatTaTime     turnaround time for static cases (in minutes)
     * @param vStatWtaTime    wait time threshold for static cases (in minutes)
     */
    private void processTatPinkFlagAndTatYellowFlag(String specimenNo, String facilityId, String patientId, String sectionCode, String urgentIndicator, int vUrgeTaTime, int vTatPinkFlag, int vTatYellowFlag, int vUrgeWtaTime, int vRoutTaTime, int vRoutWtaTime, int vStatTaTime, int vStatWtaTime) throws DataAccessException {
        log.info("Processing TAT flags for SpecimenNo: {}, FacilityId: {}, PatientId: {}, SectionCode: {}, UrgentIndicator: {}",
                specimenNo, facilityId, patientId, sectionCode, urgentIndicator);
        Integer vSpecRegDateMinutes;
        Object[] specimenTat = rlRequestHeaderRepository.findSpecimenTat(specimenNo, facilityId, patientId, sectionCode);
        Object[] specDate = specimenTat != null ? (Object[]) specimenTat[0] : null;
        log.debug("Specimen TAT result: {}", Arrays.toString(specimenTat));
        vSpecRegDateMinutes = (specDate != null && specDate[0] != null) ? Integer.parseInt(specDate[0].toString()) : null;
        if (FirstReviewVariables.U.equals(urgentIndicator)) {
            log.info("Urgent indicator is 'U' - processing urgent flags");
            processFlagForUrgentIndicatorU(vUrgeTaTime, vTatPinkFlag, vTatYellowFlag, vUrgeWtaTime, vSpecRegDateMinutes);
        } else if (FirstReviewVariables.R.equals(urgentIndicator)) {
            log.info("Urgent indicator is 'R' - processing routine flags");
            processFlagForUrgentIndicatorR(vTatPinkFlag, vTatYellowFlag, vRoutTaTime, vRoutWtaTime, vSpecRegDateMinutes);
        } else if (FirstReviewVariables.S.equals(urgentIndicator)) {
            log.info("Urgent indicator is 'S' - processing stat flags");
            processFlagForUrgentIndicatorS(vTatPinkFlag, vTatYellowFlag, vStatTaTime, vStatWtaTime, vSpecRegDateMinutes);
        }
    }

    /**
     * Processes static urgency flags based on turnaround and wait time thresholds.
     * This method likely evaluates static or standard task urgency and applies corresponding flags
     * (such as pink or yellow) depending on provided time limits and thresholds.
     *
     * @param vTatPinkFlag          the pink flag threshold for static urgency
     * @param vTatYellowFlag        the yellow flag threshold for static urgency
     * @param vStatTaTime           the actual static turnaround time in minutes
     * @param vStatWtaTime          the allowed wait time for static cases in minutes
     * @param vSpecRegDateMinutes   optional special registration date offset in minutes (nullable)
     */
    private void processFlagForUrgentIndicatorS(int vTatPinkFlag, int vTatYellowFlag, int vStatTaTime, int vStatWtaTime, Integer vSpecRegDateMinutes) {
        if (vStatTaTime > 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vStatTaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_PINK_ATTR' );
            vTatPinkFlag = 1;
        }
        if (vStatWtaTime > 0 && vTatPinkFlag == 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vStatWtaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_YELLOW_ATTR' );
            vTatYellowFlag = 1;
        }
    }

    /**
     * Processes routine urgency flags based on turnaround and wait time thresholds.
     * This method likely evaluates routine task urgency and sets corresponding flags
     * (such as pink or yellow) based on provided thresholds and timing information.
     *
     * @param vTatPinkFlag          the pink flag threshold for routine urgency
     * @param vTatYellowFlag        the yellow flag threshold for routine urgency
     * @param vRoutTaTime           the actual routine turnaround time in minutes
     * @param vRoutWtaTime          the allowed wait time for routine cases in minutes
     * @param vSpecRegDateMinutes   optional special registration date offset in minutes (can be null)
     */
    private void processFlagForUrgentIndicatorR(int vTatPinkFlag, int vTatYellowFlag, int vRoutTaTime, int vRoutWtaTime, Integer vSpecRegDateMinutes) {
        if (vRoutTaTime > 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vRoutTaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_PINK_ATTR' );
            vTatPinkFlag = 1;
        }
        if (vRoutWtaTime > 0 && vTatPinkFlag == 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vRoutWtaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_YELLOW_ATTR' );
            vTatYellowFlag = 1;
        }
    }

    /**
     * Processes urgency flags based on the provided turnaround and wait times.
     * This method likely determines whether specific urgency indicators (e.g., pink or yellow flags)
     * should be triggered based on time thresholds for a task or request.
     *
     * @param vUrgeTaTime           the actual turnaround time in minutes
     * @param vTatPinkFlag          the pink urgency flag value or threshold
     * @param vTatYellowFlag        the yellow urgency flag value or threshold
     * @param vUrgeWtaTime          the wait time allowed for an urgent case in minutes
     * @param vSpecRegDateMinutes   optional special registration date offset in minutes (may be null)
     */
    private void processFlagForUrgentIndicatorU(int vUrgeTaTime, int vTatPinkFlag, int vTatYellowFlag, int vUrgeWtaTime, Integer vSpecRegDateMinutes) {
        if (vUrgeTaTime > 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vUrgeTaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_PINK_ATTR' );
            vTatPinkFlag = 1;
        }
        if (vUrgeWtaTime > 0 && vTatPinkFlag == 0 && vSpecRegDateMinutes != null && vSpecRegDateMinutes > vUrgeWtaTime) {
            //TODO :  SET_ITEM_INSTANCE_PROPERTY ('detailblk.nd_tat_date', current_record, visual_attribute, 'TAT_YELLOW_ATTR' );
            vTatYellowFlag = 1;
        }
    }

    public void preUpdate(PreUpdateDTO preUpdateDTO, String ndSectionCode, String facilityId, String userId, String modifySeqNo,String ndTestUnits,String testCode) throws IOException, InterruptedException {
        validateNotNull(preUpdateDTO, "preUpdateDTO");
        validateNotNull(ndSectionCode, "ndSectionCode");
        validateNotNull(facilityId, "facilityId");
        validateNotNull(userId, "userId");
        validateNotNull(modifySeqNo, "modifySeqNo");
        validateNotNull(ndTestUnits,"ndTestUnits");
        validateNotNull(testCode,"testCode");
        Map<String, Object> getTestCodeDetails = firstReviewRepository.findTestCodeDetails(testCode);
        String testUnits = null;
        if (getTestCodeDetails != null) {
            testUnits = getTestCodeDetails.get("testUnits").toString();
        }
        if (testUnits == null && ndTestUnits != null) {
            testUnits = ndTestUnits;
        }
        String recordCommittedYn = "N";

        Map<String, Object> bloodRhesusAntibody = validationAndReflexTests.getBloodRhesusAntibody();
        String ndBtSection = bloodRhesusAntibody.get("btSectionCode").toString();
        if (ndBtSection.equals(ndSectionCode)) {
            insertBloodRhesus(preUpdateDTO);
        }
    }




    }
