package com.quantlab.core.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Component
public class NewImpliedVolatility {

    private static final Logger logger = LoggerFactory.getLogger(NewImpliedVolatility.class);

    private static final double FALLBACK_IV = 0.25;
    private static final double MIN_VOL = 0.001;    // 0.1% minimum
    private static final double MAX_VOL = 5.0;      // 500% maximum
    private static final int MAX_ITERATIONS = 10;   // Newton-Raphson converges in 3-5 iterations
    private static final double TOLERANCE = 1e-6;
    
    // Pre-computed constants for standard normal PDF/CDF
    private static final double SQRT_2PI = Math.sqrt(2.0 * Math.PI);
    private static final double INV_SQRT2 = 1.0 / Math.sqrt(2.0);

    /**
     * Calculates implied volatility using Newton-Raphson method.
     * Much faster than Brent's method - typically 3-5 iterations vs 50-100.
     */
    public double calculateImpliedVolatility(double marketPrice, double S, double K, double T, double r, boolean isCall) {
        // Input validation
        if (marketPrice <= 0.0 || T <= 0.0 || S <= 0.0 || K <= 0.0) {
            return FALLBACK_IV;
        }

        // Quick bounds check - intrinsic value
        double intrinsic = isCall ? Math.max(S - K * Math.exp(-r * T), 0) : Math.max(K * Math.exp(-r * T) - S, 0);
        if (marketPrice < intrinsic) {
            return FALLBACK_IV;
        }

        // Initial guess using Brenner-Subrahmanyam approximation (very fast)
        double vol = getInitialGuess(marketPrice, S, K, T);
        
        // Newton-Raphson iteration
        for (int i = 0; i < MAX_ITERATIONS; i++) {
            double[] priceAndVega = blackScholesPriceAndVega(S, K, T, r, vol, isCall);
            double price = priceAndVega[0];
            double vega = priceAndVega[1];
            
            double diff = price - marketPrice;
            
            // Check convergence
            if (Math.abs(diff) < TOLERANCE) {
                return clamp(vol, MIN_VOL, MAX_VOL);
            }
            
            // Avoid division by tiny vega
            if (vega < 1e-10) {
                break;
            }
            
            // Newton-Raphson update
            vol = vol - diff / vega;
            
            // Keep vol in bounds
            if (vol <= MIN_VOL) vol = MIN_VOL;
            if (vol >= MAX_VOL) break;
        }
        
        return clamp(vol, MIN_VOL, MAX_VOL);
    }

    /**
     * Brenner-Subrahmanyam initial guess for IV.
     * Provides a good starting point for Newton-Raphson.
     */
    private double getInitialGuess(double price, double S, double K, double T) {
        // Simple ATM approximation: sigma ≈ price * sqrt(2*pi/T) / S
        double atm = price * SQRT_2PI / (S * Math.sqrt(T));
        // Clamp to reasonable range
        return clamp(atm, 0.1, 1.0);
    }

    /**
     * Compute Black-Scholes price AND vega in one pass (optimization).
     * Returns [price, vega]
     */
    private double[] blackScholesPriceAndVega(double S, double K, double T, double r, double vol, boolean isCall) {
        double sqrtT = Math.sqrt(T);
        double volSqrtT = vol * sqrtT;
        
        double d1 = (Math.log(S / K) + (r + 0.5 * vol * vol) * T) / volSqrtT;
        double d2 = d1 - volSqrtT;
        
        double nd1 = normCdf(d1);
        double nd2 = normCdf(d2);
        double pdf_d1 = normPdf(d1);
        
        double discountFactor = Math.exp(-r * T);
        
        double price;
        if (isCall) {
            price = S * nd1 - K * discountFactor * nd2;
        } else {
            price = K * discountFactor * (1 - nd2) - S * (1 - nd1);
        }
        
        // Vega is the same for calls and puts
        double vega = S * sqrtT * pdf_d1;
        
        return new double[]{price, vega};
    }

    /**
     * Fast standard normal CDF approximation.
     * Abramowitz and Stegun approximation - accurate to 7.5e-8
     */
    private static double normCdf(double x) {
        if (x < -8.0) return 0.0;
        if (x > 8.0) return 1.0;
        
        // Use error function relationship: Φ(x) = 0.5 * (1 + erf(x / sqrt(2)))
        return 0.5 * (1.0 + erf(x * INV_SQRT2));
    }

    /**
     * Fast error function approximation.
     * Horner's method for polynomial evaluation.
     */
    private static double erf(double x) {
        // Constants for approximation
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
     * Standard normal PDF.
     */
    private static double normPdf(double x) {
        return Math.exp(-0.5 * x * x) / SQRT_2PI;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
