package com.result.dto;

import java.io.IOException;

/**
 * Data Transfer Object for test review flags.
 * Used to transfer test review flag data from the repository layer.
 */
public class TestReviewFlagsDTO {
    
    /**
     * The test code
     */
    private String testCode;
    
    /**
     * The section code
     */
    private String sectionCode;
    
    /**
     * The facility ID
     */
    private String facilityId;
    
    /**
     * Flag indicating if review is required (Y/N)
     */
    private String reviewRequiredFlag;
    
    /**
     * Flag indicating if critical value review is required (Y/N)
     */
    private String criticalValueFlag;
    
    /**
     * Flag indicating if abnormal value review is required (Y/N)
     */
    private String abnormalValueFlag;
    
    /**
     * Flag indicating if delta check review is required (Y/N)
     */
    private String deltaCheckFlag;
    
    /**
     * Flag indicating if result verification is required (Y/N)
     */
    private String resultVerificationFlag;
    
    /**
     * Test description
     */
    private String testDescription;
    
    /**
     * Flag indicating if technical review is required (Y/N)
     */
    private String techReviewYn;
    
    /**
     * Flag indicating if comment review is required (Y/N)
     */
    private String commentReviewYn;
    
    /**
     * Flag indicating if result comment review is required (Y/N)
     */
    private String resultCommentReviewYn;
    
    /**
     * Flag indicating if delta check is required (Y/N)
     */
    private String deltaCheckYn;
    
    /**
     * Flag indicating if delta comment check is required (Y/N)
     */
    private String deltaCommCheckYn;
    
    /**
     * Flag indicating if delta organization check is required (Y/N)
     */
    private String deltaOrgCheckYn;
    
    /**
     * Flag indicating if quality review is required (Y/N)
     */
    private String qltyReviewYn;
    
    /**
     * Flag indicating if special rule review is required (Y/N)
     */
    private String specRuleReviewYn;
    
    /**
     * Flag indicating if pathologist review is required (Y/N)
     */
    private String pathReviewYn;

    /**
     * Default constructor.
     */
    public TestReviewFlagsDTO() throws InterruptedException, IOException {
    }
    
    /**
     * Constructor with test review flags fields that throws InterruptedException and IOException.
     * This constructor matches the parameters in RlTestCodeRepository.findTestReviewFlags query.
     */
    public TestReviewFlagsDTO(
            String techReviewYn,
            String commentReviewYn,
            String resultCommentReviewYn,
            String deltaCheckYn,
            String deltaCommCheckYn,
            String deltaOrgCheckYn,
            String qltyReviewYn,
            String specRuleReviewYn,
            String pathReviewYn) 
            throws InterruptedException, IOException {
        this.techReviewYn = techReviewYn;
        this.commentReviewYn = commentReviewYn;
        this.resultCommentReviewYn = resultCommentReviewYn;
        this.deltaCheckYn = deltaCheckYn;
        this.deltaCommCheckYn = deltaCommCheckYn;
        this.deltaOrgCheckYn = deltaOrgCheckYn;
        this.qltyReviewYn = qltyReviewYn;
        this.specRuleReviewYn = specRuleReviewYn;
        this.pathReviewYn = pathReviewYn;
    }
    
    // Getters and setters with throws declarations
    
    public String getTestCode() throws InterruptedException, IOException {
        return testCode;
    }
    
    public void setTestCode(String testCode) throws InterruptedException, IOException {
        this.testCode = testCode;
    }
    
    public String getSectionCode() throws InterruptedException, IOException {
        return sectionCode;
    }
    
    public void setSectionCode(String sectionCode) throws InterruptedException, IOException {
        this.sectionCode = sectionCode;
    }
    
    public String getFacilityId() throws InterruptedException, IOException {
        return facilityId;
    }
    
    public void setFacilityId(String facilityId) throws InterruptedException, IOException {
        this.facilityId = facilityId;
    }
    
    public String getReviewRequiredFlag() throws InterruptedException, IOException {
        return reviewRequiredFlag;
    }
    
    public void setReviewRequiredFlag(String reviewRequiredFlag) throws InterruptedException, IOException {
        this.reviewRequiredFlag = reviewRequiredFlag;
    }
    
    public String getCriticalValueFlag() throws InterruptedException, IOException {
        return criticalValueFlag;
    }
    
    public void setCriticalValueFlag(String criticalValueFlag) throws InterruptedException, IOException {
        this.criticalValueFlag = criticalValueFlag;
    }
    
    public String getAbnormalValueFlag() throws InterruptedException, IOException {
        return abnormalValueFlag;
    }
    
    public void setAbnormalValueFlag(String abnormalValueFlag) throws InterruptedException, IOException {
        this.abnormalValueFlag = abnormalValueFlag;
    }
    
    public String getDeltaCheckFlag() throws InterruptedException, IOException {
        return deltaCheckFlag;
    }
    
    public void setDeltaCheckFlag(String deltaCheckFlag) throws InterruptedException, IOException {
        this.deltaCheckFlag = deltaCheckFlag;
    }
    
    public String getResultVerificationFlag() throws InterruptedException, IOException {
        return resultVerificationFlag;
    }
    
    public void setResultVerificationFlag(String resultVerificationFlag) throws InterruptedException, IOException {
        this.resultVerificationFlag = resultVerificationFlag;
    }
    
    public String getTestDescription() throws InterruptedException, IOException {
        return testDescription;
    }
    
    public void setTestDescription(String testDescription) throws InterruptedException, IOException {
        this.testDescription = testDescription;
    }
    
    public String getTechReviewYn() throws InterruptedException, IOException {
        return techReviewYn;
    }
    
    public void setTechReviewYn(String techReviewYn) throws InterruptedException, IOException {
        this.techReviewYn = techReviewYn;
    }
    
    public String getCommentReviewYn() throws InterruptedException, IOException {
        return commentReviewYn;
    }
    
    public void setCommentReviewYn(String commentReviewYn) throws InterruptedException, IOException {
        this.commentReviewYn = commentReviewYn;
    }
    
    public String getResultCommentReviewYn() throws InterruptedException, IOException {
        return resultCommentReviewYn;
    }
    
    public void setResultCommentReviewYn(String resultCommentReviewYn) throws InterruptedException, IOException {
        this.resultCommentReviewYn = resultCommentReviewYn;
    }
    
    public String getDeltaCheckYn() throws InterruptedException, IOException {
        return deltaCheckYn;
    }
    
    public void setDeltaCheckYn(String deltaCheckYn) throws InterruptedException, IOException {
        this.deltaCheckYn = deltaCheckYn;
    }
    
    public String getDeltaCommCheckYn() throws InterruptedException, IOException {
        return deltaCommCheckYn;
    }
    
    public void setDeltaCommCheckYn(String deltaCommCheckYn) throws InterruptedException, IOException {
        this.deltaCommCheckYn = deltaCommCheckYn;
    }
    
    public String getDeltaOrgCheckYn() throws InterruptedException, IOException {
        return deltaOrgCheckYn;
    }
    
    public void setDeltaOrgCheckYn(String deltaOrgCheckYn) throws InterruptedException, IOException {
        this.deltaOrgCheckYn = deltaOrgCheckYn;
    }
    
    public String getQltyReviewYn() throws InterruptedException, IOException {
        return qltyReviewYn;
    }
    
    public void setQltyReviewYn(String qltyReviewYn) throws InterruptedException, IOException {
        this.qltyReviewYn = qltyReviewYn;
    }
    
    public String getSpecRuleReviewYn() throws InterruptedException, IOException {
        return specRuleReviewYn;
    }
    
    public void setSpecRuleReviewYn(String specRuleReviewYn) throws InterruptedException, IOException {
        this.specRuleReviewYn = specRuleReviewYn;
    }
    
    public String getPathReviewYn() throws InterruptedException, IOException {
        return pathReviewYn;
    }
    
    public void setPathReviewYn(String pathReviewYn) throws InterruptedException, IOException {
        this.pathReviewYn = pathReviewYn;
    }
    
    /**
     * Custom equals method with throws declarations.
     * Note: This doesn't override Object.equals due to the throws clause.
     */
    public boolean isEqual(Object obj) throws InterruptedException, IOException {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        TestReviewFlagsDTO that = (TestReviewFlagsDTO) obj;
        return java.util.Objects.equals(testCode, that.testCode) &&
               java.util.Objects.equals(sectionCode, that.sectionCode) &&
               java.util.Objects.equals(facilityId, that.facilityId) &&
               java.util.Objects.equals(reviewRequiredFlag, that.reviewRequiredFlag) &&
               java.util.Objects.equals(criticalValueFlag, that.criticalValueFlag) &&
               java.util.Objects.equals(abnormalValueFlag, that.abnormalValueFlag) &&
               java.util.Objects.equals(deltaCheckFlag, that.deltaCheckFlag) &&
               java.util.Objects.equals(resultVerificationFlag, that.resultVerificationFlag) &&
               java.util.Objects.equals(testDescription, that.testDescription) &&
               java.util.Objects.equals(techReviewYn, that.techReviewYn) &&
               java.util.Objects.equals(commentReviewYn, that.commentReviewYn) &&
               java.util.Objects.equals(resultCommentReviewYn, that.resultCommentReviewYn) &&
               java.util.Objects.equals(deltaCheckYn, that.deltaCheckYn) &&
               java.util.Objects.equals(deltaCommCheckYn, that.deltaCommCheckYn) &&
               java.util.Objects.equals(deltaOrgCheckYn, that.deltaOrgCheckYn) &&
               java.util.Objects.equals(qltyReviewYn, that.qltyReviewYn) &&
               java.util.Objects.equals(specRuleReviewYn, that.specRuleReviewYn) &&
               java.util.Objects.equals(pathReviewYn, that.pathReviewYn);
    }
    
    /**
     * Custom hashCode method with throws declarations.
     * Note: This doesn't override Object.hashCode due to the throws clause.
     */
    public int calculateHashCode() throws InterruptedException, IOException {
        return java.util.Objects.hash(
            testCode, sectionCode, facilityId, reviewRequiredFlag,
            criticalValueFlag, abnormalValueFlag, deltaCheckFlag,
            resultVerificationFlag, testDescription, techReviewYn,
            commentReviewYn, resultCommentReviewYn, deltaCheckYn,
            deltaCommCheckYn, deltaOrgCheckYn, qltyReviewYn, 
            specRuleReviewYn, pathReviewYn
        );
    }
    
    /**
     * Custom toString method with throws declarations.
     * Note: This doesn't override Object.toString due to the throws clause.
     */
    public String toFormattedString() throws InterruptedException, IOException {
        return "TestReviewFlagsDTO{" +
               "testCode='" + testCode + '\'' +
               ", sectionCode='" + sectionCode + '\'' +
               ", facilityId='" + facilityId + '\'' +
               ", reviewRequiredFlag='" + reviewRequiredFlag + '\'' +
               ", criticalValueFlag='" + criticalValueFlag + '\'' +
               ", abnormalValueFlag='" + abnormalValueFlag + '\'' +
               ", deltaCheckFlag='" + deltaCheckFlag + '\'' +
               ", resultVerificationFlag='" + resultVerificationFlag + '\'' +
               ", testDescription='" + testDescription + '\'' +
               ", techReviewYn='" + techReviewYn + '\'' +
               ", commentReviewYn='" + commentReviewYn + '\'' +
               ", resultCommentReviewYn='" + resultCommentReviewYn + '\'' +
               ", deltaCheckYn='" + deltaCheckYn + '\'' +
               ", deltaCommCheckYn='" + deltaCommCheckYn + '\'' +
               ", deltaOrgCheckYn='" + deltaOrgCheckYn + '\'' +
               ", qltyReviewYn='" + qltyReviewYn + '\'' +
               ", specRuleReviewYn='" + specRuleReviewYn + '\'' +
               ", pathReviewYn='" + pathReviewYn + '\'' +
               '}';
    }
} 