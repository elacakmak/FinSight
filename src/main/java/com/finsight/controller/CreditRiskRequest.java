package com.finsight.controller;

public class CreditRiskRequest {

    private double[] features;

    public CreditRiskRequest() {
    }

    public double[] getFeatures() {
        return features;
    }

    public void setFeatures(double[] features) {
        this.features = features;
    }
}

