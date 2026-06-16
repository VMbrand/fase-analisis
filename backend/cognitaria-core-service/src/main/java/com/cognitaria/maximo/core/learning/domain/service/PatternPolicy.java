package com.cognitaria.maximo.core.learning.domain.service;

public class PatternPolicy {

    public boolean hasEnoughEvidence(long evidenceCount, int threshold) {
        if (threshold < 2) {
            throw new IllegalArgumentException("threshold must be at least 2");
        }
        return evidenceCount >= threshold;
    }

    public double confidence(long evidenceCount, int threshold) {
        return Math.min(1.0d, (double) evidenceCount / (threshold * 2.0d));
    }
}
