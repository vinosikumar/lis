package com.result.service.impl;

import com.result.constant.Variables;
import com.result.dto.SequenceTypesProjection;
import com.result.repository.BdParamDonorRepository;
import com.result.repository.BtParamSceenPatinetRepository;
import com.result.repository.RlParamRepository;
import com.result.service.FirstLevelReviewFormService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FirstLevelReviewFormServiceImpl implements FirstLevelReviewFormService {
    private final RlParamRepository rlParamRepository;
    private final BtParamSceenPatinetRepository btParamSceenPatinetRepository;
    private final BdParamDonorRepository bdParamDonorRepository;
    private static final String BACK_TICK = "~";
    
  /**
     * Procedure get_histo_seq_type
     * @return
     */
    @Override
    public SequenceTypesProjection getHistoSeqType() {
        return rlParamRepository.getHistoSequenceTypes();
    }

    /**
     * PROCEDURE GET_SCREEN_PATIENT_ID
     * @param operationModules
     * @return
     */
    public Map<String,Object> getScreenPatientId(String operationModules) {
        String btYn = Variables.N;
        String screenPatientId = BACK_TICK;
        if(!operationModules.contains("BT|")) {
            return  Map.of("btYn",btYn,"screenPatientId", screenPatientId);
        }
        try {
            Object[] screenPatient = btParamSceenPatinetRepository.getScreenPatientId();
            if(screenPatient != null && !ObjectUtils.isEmpty(screenPatient)) {
                return Map.of("confBloodTypeReqYn", screenPatient[0], "screenPatientId", screenPatient[1]);
            }
            return getDefaultScreenPatientStatus();
        } catch (Exception e) {
            log.error("Exception occurred while getting get_histo_seq_type so set status to default value, bt_yn : {} p_screen_patient_id: {}", btYn, screenPatientId);
            return getDefaultScreenPatientStatus();
        }
    }
  
      /**
     * Gets the screen donor ID based on the operational modules parameter.
     * If 'BD|' is present in the operational modules, retrieves the screen donor ID from BD_PARAM.
     * Otherwise, returns '~'.
     *
     * @param operationalModules the operational modules string
     * @return the screen donor ID
     */
    @Override
    public String getScreenDonorId(String operationalModules) {

        if (operationalModules != null && operationalModules.contains("BD|")) {

            return Optional.ofNullable(bdParamDonorRepository.getScreenDonorId())
                    .orElse("~");
        }

        return "~";
    }

    private Map<String,Object> getDefaultScreenPatientStatus() {
        return  Map.of("confBloodTypeReqYn", Variables.N,"screenPatientId", BACK_TICK);
    }
}
