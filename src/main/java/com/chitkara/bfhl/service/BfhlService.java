package com.chitkara.bfhl.service;

import com.chitkara.bfhl.dto.BfhlRequest;
import com.chitkara.bfhl.dto.BfhlResponse;

/**
 * Service interface defining the contract for BFHL data processing.
 * Implementations must categorize input data and compute derived fields.
 */
public interface BfhlService {

    /**
     * Processes the incoming request data and returns a structured response.
     *
     * @param request the request containing the mixed-type data array
     * @return BfhlResponse with categorized arrays and computed fields
     */
    BfhlResponse processData(BfhlRequest request);
}
