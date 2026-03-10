package com.quantlab.core.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class Delta {

    private static final Logger logger = LoggerFactory.getLogger(Delta.class);
    
    // Pre-computed constant
    private static final double INV_SQRT2 = 1.0 / Math.sqrt(2.0);
    
    // Fallback delta values for edge cases
    private static final double FALLBACK_CALL_DELTA = 0.5;
    private static final double FALLBACK_PUT_DELTA = -0.5;

    /**
     * Fast standard normal CDF - no object creation.
     * Abramowitz and Stegun approximation - accurate to 7.5e-8
     */
    private static double N(double x) {
        if (x < -8.0) return 0.0;
        if (x > 8.0) return 1.0;
        return 0.5 * (1.0 + erf(x * INV_SQRT2));
    }
    
    /**
     * Fast error function approximation.
     */
    private static double erf(double x) {
        double a1 =  0.254829592;
        double a2 = -0.284496736;
        double a3 =  1.421413741;
        double a4 = -1.453152027;
        double a5 =  1.061405429;
        double p  =  0.3275911;

        int sign = x < 0 ? -1 : 1;
        x = Math.abs(x);

        double t = 1.0 / (1.0 + p * x);
        double t2 = t * t;
        double t3 = t2 * t;
        double t4 = t3 * t;
        double t5 = t4 * t;
        
        double y = 1.0 - (a1 * t + a2 * t2 + a3 * t3 + a4 * t4 + a5 * t5) * Math.exp(-x * x);
        return sign * y;
    }

    /**
     * Calculate d1 for Black-Scholes formula.
     */
    private double calculateD1(double future, double strike, double riskFreeInterest, double sigma, double timeToExpiry) {
        double sigmaSquared = sigma * sigma;
        double numerator = Math.log(future / strike) + (riskFreeInterest + sigmaSquared / 2.0) * timeToExpiry;
        double denominator = sigma * Math.sqrt(timeToExpiry);
        return numerator / denominator;
    }

    /**
     * Calculate option delta.
     *
     * @param future future/spot price of the underlying
     * @param strike strike price (changed from int to double for precision)
     * @param timeToExpiry time to expiration in years
     * @param iv implied volatility (decimal form)
     * @param riskFreeInterest annual risk-free interest rate
     * @param optionType option type: 'c' for call, 'p' for put
     * @return delta value
     */
    public double calculateDelta(double future, double strike, double timeToExpiry, double iv, double riskFreeInterest, char optionType) {
        // Input validation with edge case handling
        if (future <= 0.0 || strike <= 0.0) {
            return (optionType == 'p') ? FALLBACK_PUT_DELTA : FALLBACK_CALL_DELTA;
        }
        
        // Handle edge cases that would cause division by zero
        if (iv <= 0.0 || timeToExpiry <= 0.0) {
            // At expiry or zero vol: delta is either 0, 1, or -1 based on moneyness
            if (optionType == 'p') {
                return (future < strike) ? -1.0 : 0.0;
            } else {
                return (future > strike) ? 1.0 : 0.0;
            }
        }
        
        double d1 = calculateD1(future, strike, riskFreeInterest, iv, timeToExpiry);
        
        // Check for NaN or Infinity
        if (Double.isNaN(d1) || Double.isInfinite(d1)) {
            return (optionType == 'p') ? FALLBACK_PUT_DELTA : FALLBACK_CALL_DELTA;
        }
        
        if (optionType == 'p') {
            return N(d1) - 1.0;
        } else {
            return N(d1);
        }
    }
    
    /**
     * Overloaded method for backward compatibility with int strike.
     * @deprecated Use calculateDelta with double strike for better precision
     */
    @Deprecated
    public double calculateDelta(double future, int strike, double timeToExpiry, double iv, double riskFreeInterest, char optionType) {
        return calculateDelta(future, (double) strike, timeToExpiry, iv, riskFreeInterest, optionType);
    }
}

