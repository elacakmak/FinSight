package com.finsight.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import com.finsight.entity.Prediction;
import com.finsight.repository.PredictionRepository;
import com.finsight.service.CreditRiskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class CreditRiskController {

    private final CreditRiskService creditRiskService;
    private final PredictionRepository predictionRepository;

    public CreditRiskController(
            CreditRiskService creditRiskService,
            PredictionRepository predictionRepository) {
        this.creditRiskService = creditRiskService;
        this.predictionRepository = predictionRepository;
    }

    @GetMapping("/api/credit-risk/test")
    public String test() {
        return "Finsight Backend is working!";
    }

    @PostMapping("/api/credit-risk/predict")
    public Map<String, Object> predict(
            @RequestBody CreditRiskRequest request) {

        Map<String, Object> result =
                creditRiskService.predict(request.getFeatures());

        Prediction prediction = new Prediction();

        prediction.setPrediction(
                (String) result.get("prediction"));

        prediction.setRiskScore(
                ((Number) result.get("riskScore")).doubleValue());

        prediction.setBadCreditProbability(
                ((Number) result.get("badCreditProbability")).doubleValue());

        prediction.setThreshold(
                ((Number) result.get("threshold")).doubleValue());

        Prediction savedPrediction =
                predictionRepository.save(prediction);

        result.put("predictionId", savedPrediction.getId());
        result.put("createdAt", savedPrediction.getCreatedAt());

        return result;
    }
    
@GetMapping("/api/credit-risk/history")
public List<Prediction> getPredictionHistory() {
    return predictionRepository.findAll();
}
}
