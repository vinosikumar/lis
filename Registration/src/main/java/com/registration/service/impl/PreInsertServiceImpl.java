package com.registration.service.impl;

import com.registration.dto.CopyToPrintFlagsDTO;
import com.registration.enums.EpisodeType;
import com.registration.repository.OrderFormatRepository;
import com.registration.repository.RLParamRepository;
import com.registration.service.PopulateOrderTestService;
import com.registration.service.PreinsertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static com.registration.constant.Variables.VAR_AT;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreInsertServiceImpl implements PreinsertService {

    private final RLParamRepository rLParamRepository;
    private final OrderFormatRepository orderFormatRepository;
    private final PopulateOrderTestService populateOrderTestService;

    /**
     * Retrieves the copy-to-print legend based on episode type and facility.
     *
     * @param episodeType The type of episode ('I' for inpatient, 'O' for outpatient, 'H' for referral, 'R' for external)
     * @param facilityId The ID of the facility
     * @return The legend if conditions are met, null otherwise
     */
    public String getCopyToPrintYn(String episodeType, String facilityId) {
        try {
            String inpatient = "N";
            String outpatient = "N";
            String referral = "N";
            String external = "N";
            String disch = "N";
            String em = "N";
            String legend = null;

            Optional<CopyToPrintFlagsDTO> opt = getCopyToFlagsByFacility(facilityId);
            if (opt.isEmpty()) {
            	opt =  getCopyToFlagsFallback();
            }

            if (opt.isPresent()) {
                CopyToPrintFlagsDTO flags = opt.get();

                inpatient = flags.getDfltInCopyToYn() != null ? flags.getDfltInCopyToYn() : "N";
                outpatient = flags.getDfltOpCopyToYn() != null ? flags.getDfltOpCopyToYn() : "N";
                referral = flags.getDfltRfCopyToYn() != null ? flags.getDfltRfCopyToYn() : "N";
                external = flags.getDfltExCopyToYn() != null ? flags.getDfltExCopyToYn() : "N";
                disch = flags.getDfltDsCopyToYn() != null ? flags.getDfltDsCopyToYn() : "N";
                em = flags.getDfltEmCopyToYn() != null ? flags.getDfltEmCopyToYn() : "N";
                legend = flags.getDfltCopyToLegend();
            }

            if ((EpisodeType.I.equals(episodeType) && "Y".equals(inpatient)) ||
                    (EpisodeType.O.equals(episodeType) && "Y".equals(outpatient)) ||
                    (EpisodeType.H.equals(episodeType) && "Y".equals(referral)) ||
                    (EpisodeType.R.equals(episodeType) && "Y".equals(external)) ||
                    (EpisodeType.O.equals(episodeType) && "Y".equals(em))) {
                return legend;
            }
            return null;

        } catch (Exception e) {
            log.error("Error in getCopyToPrintYn for episodeType: {} and facilityId: {}",
                    episodeType, facilityId, e);
            return null;
        }
    }

    /**
     * Checks flexibility settings for a test based on order type, test code, and mode.
     *
     * @param orderTypeCode The code representing the type of order
     * @param testCode The code of the test to check
     * @param mode The mode of operation ('AT' for tissue description or other for fixative)
     * @return "Y" if flexible fields are available, "N" otherwise
     * @throws IOException If there's an error in I/O operations
     * @throws InterruptedException If the operation is interrupted
     */
    public String checkFlexForTest(String orderTypeCode, String testCode, String mode)
            throws IOException, InterruptedException {
        try {
            String status = "N";

            String field1 = "ANATOMY_SITE";
            String field2 = "TISSUE_DESC";
            String field3 = "FIXATIVE";

            if (VAR_AT.equalsIgnoreCase(mode)) {
                field3 = field2;
            }

            String orderCatalog = populateOrderTestService.getCatalogFromTests(testCode);
            if (orderCatalog == null || orderCatalog.isEmpty()) {
                log.warn("Order catalog not found for test code: {}", testCode);
                return "N";
            }

            int count = orderFormatRepository.countFlexFields(orderTypeCode, orderCatalog,
                    field1, field2, field3);

            return count > 1 ? "Y" : "N";

        } catch (IOException | InterruptedException e) {
            log.error("Error in checkFlexForTest for orderTypeCode: {}, testCode: {}",
                    orderTypeCode, testCode, e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error in checkFlexForTest for orderTypeCode: {}, testCode: {}",
                    orderTypeCode, testCode, e);
            return "N";
        }
    }
    
	public Optional<CopyToPrintFlagsDTO> getCopyToFlagsByFacility(String facilityId) {
		List<Object[]> result = rLParamRepository.findCopyToFlagsRaw(facilityId);

		if (!result.isEmpty()) {
			Object[] row = result.get(0);
			CopyToPrintFlagsDTO dto = new CopyToPrintFlagsDTO();
			dto.setDfltInCopyToYn(getString(row[0]));
			dto.setDfltOpCopyToYn(getString(row[1]));
			dto.setDfltRfCopyToYn(getString(row[2]));
			dto.setDfltExCopyToYn(getString(row[3]));
			dto.setDfltDsCopyToYn(getString(row[4]));
			dto.setDfltEmCopyToYn(getString(row[5]));
			dto.setDfltCopyToLegend(getString(row[6]));

			return Optional.of(dto);
		}

		return Optional.empty();
	}
	
	private String getString(Object obj) {
	    return obj != null ? obj.toString() : null;
	}
	
	public Optional<CopyToPrintFlagsDTO> getCopyToFlagsFallback() {
	    List<Object[]> result = rLParamRepository.findCopyToFlagsFallbackRaw();

	    if (!result.isEmpty()) {
	        Object[] row = result.get(0);
	        CopyToPrintFlagsDTO dto = new CopyToPrintFlagsDTO();
	        dto.setDfltInCopyToYn(getString(row[0]));
	        dto.setDfltOpCopyToYn(getString(row[1]));
	        dto.setDfltRfCopyToYn(getString(row[2]));
	        dto.setDfltExCopyToYn(getString(row[3]));
	        dto.setDfltDsCopyToYn(getString(row[4]));
	        dto.setDfltEmCopyToYn(getString(row[5]));
	        dto.setDfltCopyToLegend(getString(row[6]));

	        return Optional.of(dto);
	    }

	    return Optional.empty();
	}

}