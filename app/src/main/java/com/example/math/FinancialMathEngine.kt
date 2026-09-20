package com.example.math

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

object FinancialMathEngine {

    /**
     * Standard Normal Cumulative Distribution Function N(x)
     * Abramowitz & Stegun approximation (Formula 26.2.17), error < 7.5e-8
     */
    fun normalCdf(x: Double): Double {
        val b1 = 0.319381530
        val b2 = -0.356563782
        val b3 = 1.781477937
        val b4 = -1.821255978
        val b5 = 1.330274429
        val p = 0.2316419
        val c = 0.3989422804014327 // 1 / sqrt(2 * PI)

        if (x >= 0.0) {
            val t = 1.0 / (1.0 + p * x)
            return 1.0 - c * exp(-x * x / 2.0) * t * (t * (t * (t * (t * b5 + b4) + b3) + b2) + b1)
        } else {
            val t = 1.0 / (1.0 - p * x)
            return c * exp(-x * x / 2.0) * t * (t * (t * (t * (t * b5 + b4) + b3) + b2) + b1)
        }
    }

    /**
     * Standard Normal Probability Density Function N'(x)
     */
    fun normalPdf(x: Double): Double {
        return (1.0 / sqrt(2.0 * PI)) * exp(-0.5 * x * x)
    }

    // 1. Parametric VaR
    data class VaRResult(
        val dollarVaR: Double,
        val percentageVaR: Double,
        val tenDayScaledVaR: Double,
        val zScore: Double
    )

    fun calculateVaR(
        portfolioValue: Double,
        volatilityPercent: Double,
        horizonDays: Double,
        confidencePct: Double,
        expectedReturnAnnualPct: Double = 0.0
    ): VaRResult {
        val z = when {
            confidencePct >= 99.9 -> 3.090
            confidencePct >= 99.0 -> 2.326
            confidencePct >= 97.5 -> 1.960
            confidencePct >= 95.0 -> 1.645
            else -> 1.282 // 90%
        }
        val dailyVol = (volatilityPercent / 100.0) / sqrt(252.0)
        val horizonVol = dailyVol * sqrt(horizonDays)
        val dailyReturn = (expectedReturnAnnualPct / 100.0) / 252.0 * horizonDays

        // VaR = - (mu - z * sigma)
        val pctVaR = (z * horizonVol - dailyReturn).coerceAtLeast(0.0)
        val dollarVaR = pctVaR * portfolioValue
        val tenDayScaled = dollarVaR * sqrt(10.0 / horizonDays.coerceAtLeast(1.0))

        return VaRResult(
            dollarVaR = dollarVaR,
            percentageVaR = pctVaR * 100.0,
            tenDayScaledVaR = tenDayScaled,
            zScore = z
        )
    }

    // 2. Black-Scholes-Merton Option Pricing & Greeks
    data class BSMResult(
        val callPrice: Double,
        val putPrice: Double,
        val deltaCall: Double,
        val deltaPut: Double,
        val gamma: Double,
        val vega: Double,
        val thetaCallPerDay: Double,
        val d1: Double,
        val d2: Double
    )

    fun calculateBSM(
        spot: Double,
        strike: Double,
        ratePercent: Double,
        volPercent: Double,
        timeYears: Double,
        dividendYieldPercent: Double = 0.0
    ): BSMResult {
        if (spot <= 0.0 || strike <= 0.0 || timeYears <= 0.0 || volPercent <= 0.0) {
            return BSMResult(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        }

        val r = ratePercent / 100.0
        val q = dividendYieldPercent / 100.0
        val sigma = volPercent / 100.0
        val t = timeYears

        val sqrtT = sqrt(t)
        val d1 = (ln(spot / strike) + (r - q + 0.5 * sigma * sigma) * t) / (sigma * sqrtT)
        val d2 = d1 - sigma * sqrtT

        val nD1 = normalCdf(d1)
        val nD2 = normalCdf(d2)
        val nNegD1 = normalCdf(-d1)
        val nNegD2 = normalCdf(-d2)
        val pdfD1 = normalPdf(d1)

        val discountR = exp(-r * t)
        val discountQ = exp(-q * t)

        val call = spot * discountQ * nD1 - strike * discountR * nD2
        val put = strike * discountR * nNegD2 - spot * discountQ * nNegD1

        val deltaCall = discountQ * nD1
        val deltaPut = discountQ * (nD1 - 1.0)
        val gamma = (discountQ * pdfD1) / (spot * sigma * sqrtT)
        val vega = (spot * discountQ * sqrtT * pdfD1) / 100.0 // Per 1% vol change

        val thetaTerm1 = -(spot * discountQ * pdfD1 * sigma) / (2.0 * sqrtT)
        val thetaCallAnnual = thetaTerm1 - r * strike * discountR * nD2 + q * spot * discountQ * nD1
        val thetaCallPerDay = thetaCallAnnual / 365.0

        return BSMResult(
            callPrice = call.coerceAtLeast(0.0),
            putPrice = put.coerceAtLeast(0.0),
            deltaCall = deltaCall,
            deltaPut = deltaPut,
            gamma = gamma,
            vega = vega,
            thetaCallPerDay = thetaCallPerDay,
            d1 = d1,
            d2 = d2
        )
    }

    // 3. Bond Sensitivity (Duration & Convexity)
    data class BondSensitivityResult(
        val durationDollarEffect: Double,
        val convexityDollarEffect: Double,
        val totalDollarChange: Double,
        val percentageChange: Double,
        val newPrice: Double
    )

    fun calculateBondSensitivity(
        initialPrice: Double,
        modifiedDuration: Double,
        convexity: Double,
        yieldChangeBps: Double
    ): BondSensitivityResult {
        val dy = yieldChangeBps / 10000.0 // 1 bps = 0.0001
        val durationEffect = -modifiedDuration * initialPrice * dy
        val convexityEffect = 0.5 * convexity * initialPrice * (dy * dy)
        val totalDeltaP = durationEffect + convexityEffect
        val pctChange = (totalDeltaP / initialPrice) * 100.0
        val newP = initialPrice + totalDeltaP

        return BondSensitivityResult(
            durationDollarEffect = durationEffect,
            convexityDollarEffect = convexityEffect,
            totalDollarChange = totalDeltaP,
            percentageChange = pctChange,
            newPrice = newP
        )
    }

    // 4. Credit Expected Loss
    data class CreditELResult(
        val expectedLossDollar: Double,
        val expectedLossPct: Double
    )

    fun calculateCreditEL(
        ead: Double,
        pdPercent: Double,
        lgdPercent: Double
    ): CreditELResult {
        val pd = pdPercent / 100.0
        val lgd = lgdPercent / 100.0
        val elPct = pd * lgd
        val elDollar = elPct * ead
        return CreditELResult(
            expectedLossDollar = elDollar,
            expectedLossPct = elPct * 100.0
        )
    }

    // 5. Basel III Capital Ratios
    data class BaselRatioTier(
        val name: String,
        val actualRatioPct: Double,
        val minRequiredPct: Double,
        val withBufferRequiredPct: Double,
        val isPassed: Boolean,
        val isBufferPassed: Boolean,
        val surplusDollar: Double
    )

    data class BaselCalculationResult(
        val cet1Tier: BaselRatioTier,
        val tier1Tier: BaselRatioTier,
        val totalCapitalTier: BaselRatioTier,
        val overallCompliance: Boolean
    )

    fun calculateBaselRatios(
        cet1Capital: Double,
        at1Capital: Double,
        tier2Capital: Double,
        rwa: Double
    ): BaselCalculationResult {
        val rwaSafe = rwa.coerceAtLeast(1.0)
        val tier1Capital = cet1Capital + at1Capital
        val totalCapital = tier1Capital + tier2Capital

        val cet1Ratio = (cet1Capital / rwaSafe) * 100.0
        val tier1Ratio = (tier1Capital / rwaSafe) * 100.0
        val totalRatio = (totalCapital / rwaSafe) * 100.0

        val cet1 = BaselRatioTier(
            name = "CET1 Ratio",
            actualRatioPct = cet1Ratio,
            minRequiredPct = 4.5,
            withBufferRequiredPct = 7.0, // 4.5% + 2.5% CCB
            isPassed = cet1Ratio >= 4.5,
            isBufferPassed = cet1Ratio >= 7.0,
            surplusDollar = (cet1Ratio - 7.0) / 100.0 * rwaSafe
        )

        val t1 = BaselRatioTier(
            name = "Tier 1 Capital Ratio",
            actualRatioPct = tier1Ratio,
            minRequiredPct = 6.0,
            withBufferRequiredPct = 8.5,
            isPassed = tier1Ratio >= 6.0,
            isBufferPassed = tier1Ratio >= 8.5,
            surplusDollar = (tier1Ratio - 8.5) / 100.0 * rwaSafe
        )

        val total = BaselRatioTier(
            name = "Total Capital Ratio",
            actualRatioPct = totalRatio,
            minRequiredPct = 8.0,
            withBufferRequiredPct = 10.5,
            isPassed = totalRatio >= 8.0,
            isBufferPassed = totalRatio >= 10.5,
            surplusDollar = (totalRatio - 10.5) / 100.0 * rwaSafe
        )

        return BaselCalculationResult(
            cet1Tier = cet1,
            tier1Tier = t1,
            totalCapitalTier = total,
            overallCompliance = cet1.isBufferPassed && t1.isBufferPassed && total.isBufferPassed
        )
    }
}
