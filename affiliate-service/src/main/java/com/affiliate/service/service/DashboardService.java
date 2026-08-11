package com.affiliate.service.service;

import com.affiliate.service.dto.response.DashboardResponse;
import com.affiliate.service.dto.response.DashboardSummaryResponse;

public interface DashboardService {

    DashboardResponse getDashboardStats();

    DashboardSummaryResponse getSummary();
}
