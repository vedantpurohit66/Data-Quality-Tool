package com.example.dataquality.controller;

import com.example.dataquality.dto.ValidationRequest;
import com.example.dataquality.dto.ValidationResponse;
import com.example.dataquality.service.DataValidationService;
import com.example.dataquality.service.DataQualityMetricsService;
import io.micrometer.core.instrument.Timer;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/validation")
@CrossOrigin(origins = "*")
public class DataValidationController {

    private final SparkSession sparkSession;
    private final DataValidationService validationService;
    private final DataQualityMetricsService metricsService;

    @Autowired
    public DataValidationController(SparkSession sparkSession,
                                    DataValidationService validationService,
                                    DataQualityMetricsService metricsService) {
        this.sparkSession = sparkSession;
        this.validationService = validationService;
        this.metricsService = metricsService;
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validate(@Valid @RequestBody ValidationRequest request) {
        Timer.Sample sample = metricsService.startValidationTimer();

        try {
            metricsService.incrementValidationRequests();

            Dataset<Row> df = sparkSession.read()
                    .format("csv")
                    .option("header", "true")
                    .option("inferSchema", "true")
                    .load(request.getFilePath());

            ValidationResponse response = validationService.validate(df, request.getRules());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error processing validation request");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());

            return ResponseEntity.internalServerError().body(errorResponse);
        } finally {
            metricsService.recordValidationTime(sample);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "data-validation-api");
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }
}
