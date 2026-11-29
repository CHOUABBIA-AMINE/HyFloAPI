/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : MeasurementMetricService
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Service
 * @Module      : Modules / Foundation / Reference
 * @Package     : dz.sh.hyflo.modules.foundation.reference.application.service
 *
 * @Description : Declares the module-owned application service for MeasurementMetric.
 */

package dz.sh.hyflo.modules.foundation.reference.application.service;

import dz.sh.hyflo.modules.foundation.reference.infrastructure.persistence.repository.MeasurementMetricRepository;
import org.springframework.stereotype.Service;

@Service
public class MeasurementMetricService {

    private final MeasurementMetricRepository measurementMetricRepository;

    public MeasurementMetricService(MeasurementMetricRepository measurementMetricRepository) {
        this.measurementMetricRepository = measurementMetricRepository;
    }
}
