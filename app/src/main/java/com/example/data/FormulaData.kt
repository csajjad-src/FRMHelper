package com.example.data

import com.example.data.model.ExamPart
import com.example.data.model.FormulaCheatItem

object FormulaData {

    val cheatSheetFormulas: List<FormulaCheatItem> by lazy {
        listOf(
            // --- Part I: QA ---
            FormulaCheatItem(
                id = "f_01",
                bookCode = "QA",
                chapterId = "c_qa_01",
                part = ExamPart.PART_I,
                title = "Bayes' Theorem for Conditional Probability",
                formulaDisplay = "P(A | B) = [P(B | A) * P(A)] / [P(B | A)*P(A) + P(B | Aᶜ)*P(Aᶜ)]",
                variables = listOf(
                    "P(A|B)" to "Posterior probability after observing evidence B",
                    "P(A)" to "Prior probability of state A",
                    "P(B|A)" to "Likelihood of evidence B given true state A"
                ),
                edgeCases = "Watch out for base-rate fallacy: rare events (P(A) << 1%) have high false alarm rates even with 99% test accuracy."
            ),
            FormulaCheatItem(
                id = "f_02",
                bookCode = "QA",
                chapterId = "c_qa_07",
                part = ExamPart.PART_I,
                title = "OLS Slope & Correlation Relationship",
                formulaDisplay = "β̂₁ = Cov(X, Y) / Var(X) = ρ(X, Y) * (σ_Y / σ_X)",
                variables = listOf(
                    "β̂₁" to "Regression slope coefficient",
                    "ρ(X, Y)" to "Pearson correlation coefficient",
                    "σ_Y, σ_X" to "Standard deviations of dependent and explanatory variables"
                ),
                edgeCases = "R² = (β̂₁)² * (Var(X) / Var(Y)) = ρ². Slope is non-zero only if correlation is non-zero."
            ),

            // --- Part I: FMP ---
            FormulaCheatItem(
                id = "f_03",
                bookCode = "FMP",
                chapterId = "c_fmp_04",
                part = ExamPart.PART_I,
                title = "Minimum Variance Hedge Ratio & Contract Count",
                formulaDisplay = "h* = ρ * (σ_S / σ_F),    N* = h* * (Q_A / Q_F)",
                variables = listOf(
                    "h*" to "Optimal hedge ratio (futures to spot ratio)",
                    "N*" to "Total contracts needed to minimize variance",
                    "Q_A" to "Total units of spot asset to hedge",
                    "Q_F" to "Notional unit size of single futures contract"
                ),
                edgeCases = "If hedging with equity index futures: N* = (β_target - β_portfolio) * (Portfolio Value / Futures Notional)."
            ),
            FormulaCheatItem(
                id = "f_04",
                bookCode = "FMP",
                chapterId = "c_fmp_06",
                part = ExamPart.PART_I,
                title = "Cost-of-Carry Forward Price with Dividends / Costs",
                formulaDisplay = "F₀ = S₀ * e^[(r - q + u - y) * T]",
                variables = listOf(
                    "F₀" to "Arbitrage-free forward price",
                    "S₀" to "Spot price at inception",
                    "q" to "Continuous dividend yield",
                    "u" to "Continuous storage cost percentage",
                    "y" to "Convenience yield of physical holding"
                ),
                edgeCases = "Cash-and-carry holds when F₀ > theoretical price. Reverse cash-and-carry can fail for physical commodities if short-selling spot is impossible."
            ),
            FormulaCheatItem(
                id = "f_05",
                bookCode = "FMP",
                chapterId = "c_fmp_10",
                part = ExamPart.PART_I,
                title = "European Put-Call Parity",
                formulaDisplay = "C + K * e^(-r * T) = P + S₀ * e^(-q * T)",
                variables = listOf(
                    "C, P" to "Prices of European Call and Put with same strike K and maturity T",
                    "K * e^(-rT)" to "Present value of cash strike payment",
                    "S₀ * e^(-qT)" to "Prepaid forward spot price"
                ),
                edgeCases = "For American options: S₀ - K ≤ C_Amer - P_Amer ≤ S₀ - K * e^(-rT). American call on non-dividend stock is never exercised early."
            ),

            // --- Part I: VRM ---
            FormulaCheatItem(
                id = "f_06",
                bookCode = "VRM",
                chapterId = "c_vrm_01",
                part = ExamPart.PART_I,
                title = "Parametric Value-at-Risk (VaR) & Time Scaling",
                formulaDisplay = "VaR(α, T) = [ -μ * T + Z_α * σ * √T ] * Portfolio_Value",
                variables = listOf(
                    "Z_α" to "Z-score (1.645 for 95%, 2.326 for 99%, 2.576 for 99.5%)",
                    "σ" to "Annualized or daily standard deviation of portfolio return",
                    "T" to "Holding period horizon in days or years (Square root of time rule)"
                ),
                edgeCases = "Square root of time rule (σ_T = σ_1 * √T) strictly requires i.i.d. returns (zero autocorrelation). Positive autocorrelation underestimates long-horizon VaR."
            ),
            FormulaCheatItem(
                id = "f_07",
                bookCode = "VRM",
                chapterId = "c_vrm_05",
                part = ExamPart.PART_I,
                title = "Black-Scholes-Merton Call & Option Greeks",
                formulaDisplay = "C = S₀ * N(d₁) - K * e^(-rT) * N(d₂)\nΔ = N(d₁),   Γ = N'(d₁) / [S₀ * σ * √T],   Vega = S₀ * √T * N'(d₁)",
                variables = listOf(
                    "d₁" to "[ln(S₀/K) + (r + 0.5 * σ²)T] / [σ * √T]",
                    "d₂" to "d₁ - σ * √T",
                    "N'(x)" to "(1 / √(2π)) * e^(-x² / 2) (Standard normal PDF)"
                ),
                edgeCases = "Gamma and Vega are strictly greatest for at-the-money options as maturity approaches zero."
            ),
            FormulaCheatItem(
                id = "f_08",
                bookCode = "VRM",
                chapterId = "c_vrm_06",
                part = ExamPart.PART_I,
                title = "Bond Price Sensitivity: Duration & Convexity",
                formulaDisplay = "ΔP / P ≈ -D* * Δy + 0.5 * C * (Δy)²\nDollar Change: ΔP ≈ -D* * P * Δy + 0.5 * C * P * (Δy)²",
                variables = listOf(
                    "D*" to "Modified Duration = Macaulay Duration / (1 + y/m)",
                    "C" to "Convexity = (1 / P) * Σ [t*(t+1)*CF_t / (1 + y/m)^(t+2)]",
                    "Δy" to "Parallel yield curve shift (e.g., +0.01 for +100 bps)"
                ),
                edgeCases = "Always include the factor 0.5 (one-half) on convexity in the Taylor expansion. Effective duration must be used for bonds with embedded options."
            ),

            // --- Part II: MRM ---
            FormulaCheatItem(
                id = "f_09",
                bookCode = "MRM",
                chapterId = "c_mrm_03",
                part = ExamPart.PART_II,
                title = "Kupiec POF Likelihood Ratio Test",
                formulaDisplay = "LR_POF = -2 * ln[ (p^x * (1-p)^(N-x)) / ((x/N)^x * (1 - x/N)^(N-x)) ]",
                variables = listOf(
                    "x" to "Observed count of VaR exceptions over backtest",
                    "N" to "Total sample days (typically 250 days)",
                    "p" to "Expected failure rate (0.01 for 99% VaR, 0.05 for 95% VaR)"
                ),
                edgeCases = "Reject risk model if LR > 3.841 (5% critical value of χ² with 1 degree of freedom). Under Basel traffic light: 0-4 exceptions (Green), 5-9 (Yellow), 10+ (Red)."
            ),

            // --- Part II: CRM ---
            FormulaCheatItem(
                id = "f_10",
                bookCode = "CRM",
                chapterId = "c_crm_04",
                part = ExamPart.PART_II,
                title = "Credit Expected Loss & Unexpected Loss",
                formulaDisplay = "EL = PD * LGD * EAD = PD * (1 - Recovery_Rate) * EAD\nUL = EAD * √[PD * σ_LGD² + LGD² * σ_PD²]",
                variables = listOf(
                    "PD" to "Probability of Default (1-year cumulative)",
                    "LGD" to "Loss Given Default in percentage (1 - Recovery Rate)",
                    "EAD" to "Gross exposure at time of default (drawn + % undrawn commitments)"
                ),
                edgeCases = "Provisions reserve for EL; regulatory capital buffers for UL. When PD is low, UL is heavily dominated by LGD * √[PD * (1-PD)]."
            ),

            // --- Part II: LTRM & Basel ---
            FormulaCheatItem(
                id = "f_11",
                bookCode = "LTRM",
                chapterId = "c_ltrm_03",
                part = ExamPart.PART_II,
                title = "Basel III Minimum Regulatory Capital & Liquidity Ratios",
                formulaDisplay = "CET1 Ratio = CET1 / RWA ≥ 4.5% (7.0% with Conservation Buffer)\nTier 1 Ratio = Tier 1 / RWA ≥ 6.0% (8.5% with Buffer)\nTotal Capital = Total / RWA ≥ 8.0% (10.5% with Buffer)\nLCR = HQLA / Net_Outflows_30d ≥ 100%",
                variables = listOf(
                    "CET1" to "Common Equity Tier 1 (Common shares, retained earnings, AOCI)",
                    "RWA" to "Total Risk-Weighted Assets (Credit + Market + Operational RWA)",
                    "CCB" to "Capital Conservation Buffer of 2.5% strictly comprised of CET1"
                ),
                edgeCases = "If bank's CET1 falls into the 2.5% conservation buffer zone, mandatory distribution constraints on executive bonuses, dividends, and share buybacks are triggered."
            )
        )
    }
}
