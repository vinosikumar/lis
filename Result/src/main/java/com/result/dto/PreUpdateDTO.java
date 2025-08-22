package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreUpdateDTO {
  private String numericPrefix;
  private String numericPrefix0;
  private String numericResult;
  private String numericResult0;
  private String status;
  private String modifiedFacilityId;
  private String ModifiedAtWsNo;
  private String modifyLogSeqNo ;
  private String resultCommentCode1 ;
  private String ndMdroYn1;
  private String mdroYn;
  private String patientId;
  private String testRefRangeComment;
  private String ndTestMethodCode;
  private String ndIntervalSeqNo;
  private String ageRangeLow;
  private String ageRangeHigh;
  private String highLowInd;
  private boolean ageSexRangeEnabled;
  private int incrRefRangeComment;
  private String sex;
  private String testCode;
  private String recordCommittedYn;
  private String testUnits;

  public boolean isAgeSexRangeEnabled() {
    return ageSexRangeEnabled;
  }


}
