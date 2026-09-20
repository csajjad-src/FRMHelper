package com.example.data

import com.example.data.model.CardType
import com.example.data.model.ExamPart
import com.example.data.model.Flashcard

object FlashcardData {

    val defaultFlashcards: List<Flashcard> by lazy {
        listOf(
            // --- Part I: FRM ---
            Flashcard(
                id = "fc_frm_01",
                chapterId = "c_frm_05",
                bookCode = "FRM",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "Capital Asset Pricing Model (CAPM)",
                prompt = "What is the formula for the Expected Return of an asset under CAPM, and how is Beta defined?",
                formulaLatex = "E(R_i) = R_f + \\beta_i [E(R_m) - R_f]",
                answer = "The expected excess return is proportional to systematic risk (Beta) multiplied by the market risk premium [E(Rm) - Rf].",
                variablesLegend = listOf(
                    "E(R_i)" to "Expected return on asset i",
                    "R_f" to "Risk-free rate of return",
                    "\\beta_i" to "Cov(R_i, R_m) / Var(R_m)",
                    "E(R_m) - R_f" to "Market Risk Premium"
                ),
                assumptionsAndEdgeCases = "Assumes zero transaction costs, homogeneous expectations, single-period horizon, and ability to borrow/lend at Rf. Unsystematic risk is fully diversified away."
            ),
            Flashcard(
                id = "fc_frm_02",
                chapterId = "c_frm_07",
                bookCode = "FRM",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "Sharpe Ratio vs. Treynor Ratio vs. Sortino Ratio",
                prompt = "Compare the mathematical formulations of Sharpe, Treynor, and Sortino performance metrics.",
                formulaLatex = "Sharpe = \\frac{R_p - R_f}{\\sigma_p}, \\quad Treynor = \\frac{R_p - R_f}{\\beta_p}, \\quad Sortino = \\frac{R_p - MAR}{SemiDeviation}",
                answer = "Sharpe evaluates excess return per unit of TOTAL risk (sigma). Treynor evaluates excess return per unit of SYSTEMATIC risk (beta). Sortino penalizes only downside volatility below MAR (Minimum Acceptable Return).",
                variablesLegend = listOf(
                    "\\sigma_p" to "Total portfolio volatility",
                    "\\beta_p" to "Portfolio Beta to benchmark",
                    "SemiDeviation" to "Downside standard deviation of negative excess returns"
                ),
                assumptionsAndEdgeCases = "Use Sharpe for un-diversified stand-alone portfolios. Use Treynor when comparing sub-funds added to a well-diversified core portfolio."
            ),
            Flashcard(
                id = "fc_frm_03",
                chapterId = "c_frm_12",
                bookCode = "FRM",
                part = ExamPart.PART_I,
                type = CardType.THEORY,
                title = "BCBS 239: 4 Overarching Governance Principles",
                prompt = "What are the four primary pillars and key mandate principles of Basel BCBS 239?",
                answer = "1. Governance & Infrastructure: Senior management ownership and robust IT architecture during normal and crisis times.\n2. Risk Data Aggregation Capabilities: Accuracy & Integrity, Completeness, Timeliness, and Adaptability.\n3. Risk Reporting Practices: Comprehensive, clear, useful reports distributed with appropriate frequency to board/executives.\n4. Supervisory Review: Regulators evaluate compliance and impose remedial actions/capital add-ons if reporting is deficient.",
                assumptionsAndEdgeCases = "Applies primarily to G-SIBs and D-SIBs to prevent fragmented data silos that contributed to 2008 failures."
            ),

            // --- Part I: QA ---
            Flashcard(
                id = "fc_qa_01",
                chapterId = "c_qa_01",
                bookCode = "QA",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "Bayes' Theorem for Risk Event Probability",
                prompt = "State Bayes' Rule for conditional probability of state A given evidence B.",
                formulaLatex = "P(A|B) = \\frac{P(B|A) \\cdot P(A)}{P(B)} = \\frac{P(B|A) \\cdot P(A)}{P(B|A)P(A) + P(B|A^c)P(A^c)}",
                answer = "Updates prior probability P(A) into posterior probability P(A|B) based on test likelihood P(B|A).",
                variablesLegend = listOf(
                    "P(A|B)" to "Posterior probability of state A given condition B",
                    "P(A)" to "Prior probability of state A",
                    "P(B|A)" to "Likelihood of observing B given state A occurs"
                ),
                assumptionsAndEdgeCases = "Frequently tested in credit rating transition verification and false-positive fraud detection models."
            ),
            Flashcard(
                id = "fc_qa_02",
                chapterId = "c_qa_07",
                bookCode = "QA",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "OLS Linear Regression Slope (Beta)",
                prompt = "How are the OLS slope coefficient (beta) and intercept (alpha) estimated?",
                formulaLatex = "\\hat{\\beta}_1 = \\frac{Cov(X, Y)}{Var(X)} = \\rho_{XY} \\frac{\\sigma_Y}{\\sigma_X}, \\quad \\hat{\\beta}_0 = \\bar{Y} - \\hat{\\beta}_1 \\bar{X}",
                answer = "OLS minimizes the Sum of Squared Residuals (SSR). The slope is directly proportional to correlation times the volatility ratio.",
                variablesLegend = listOf(
                    "Cov(X, Y)" to "Sample covariance between regressor and dependent variable",
                    "Var(X)" to "Variance of regressor X",
                    "\\rho_{XY}" to "Correlation coefficient between X and Y"
                ),
                assumptionsAndEdgeCases = "Gauss-Markov theorem guarantees BLUE if error terms have zero mean, homoskedasticity, zero autocorrelation, and no multicollinearity."
            ),
            Flashcard(
                id = "fc_qa_03",
                chapterId = "c_qa_09",
                bookCode = "QA",
                part = ExamPart.PART_I,
                type = CardType.THEORY,
                title = "Stationarity Conditions for AR(1) Model",
                prompt = "What mathematical condition is required for an AR(1) process Y_t = phi * Y_{t-1} + epsilon_t to be weakly stationary?",
                formulaLatex = "|\\phi| < 1",
                answer = "The autoregressive coefficient absolute value must be strictly less than 1. If phi = 1, it has a unit root (random walk with infinite variance).",
                assumptionsAndEdgeCases = "Mean = 0 (for driftless), Unconditional Variance = sigma^2 / (1 - phi^2). Dickey-Fuller test evaluates H0: phi = 1."
            ),

            // --- Part I: FMP ---
            Flashcard(
                id = "fc_fmp_01",
                chapterId = "c_fmp_04",
                bookCode = "FMP",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "Optimal Hedge Ratio and Number of Contracts",
                prompt = "What is the minimum variance hedge ratio (h*) and the formula for total futures contracts (N*)?",
                formulaLatex = "h^* = \\rho \\frac{\\sigma_S}{\\sigma_F}, \\quad N^* = h^* \\frac{Q_A}{Q_F} = \\left(\\rho \\frac{\\sigma_S}{\\sigma_F}\\right) \\frac{Q_A}{Q_F}",
                answer = "The optimal hedge ratio minimizes tracking error between spot position and futures contract hedge.",
                variablesLegend = listOf(
                    "\\rho" to "Correlation between spot change and futures change",
                    "\\sigma_S, \\sigma_F" to "Standard deviation of spot and futures price changes",
                    "Q_A" to "Size of asset position to be hedged",
                    "Q_F" to "Contract unit size of one futures contract"
                ),
                assumptionsAndEdgeCases = "Hedging with stock index futures uses Beta: N* = Beta * (Portfolio Value / Futures Contract Notional)."
            ),
            Flashcard(
                id = "fc_fmp_02",
                chapterId = "c_fmp_06",
                bookCode = "FMP",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "Cost of Carry Forward Pricing Model",
                prompt = "Express the forward price of an asset with continuous dividend yield (q) or storage cost (u).",
                formulaLatex = "F_0 = S_0 e^{(r - q + u)T}",
                answer = "Spot compounded at risk-free rate r, reduced by dividend yield q, increased by storage cost u (and reduced by convenience yield y).",
                assumptionsAndEdgeCases = "If F0 > S0 * e^{(r-q)T}, arbitrageurs short forward and long spot (Cash-and-Carry). If F0 < S0 * e^{(r-q)T}, Reverse Cash-and-Carry (requires short-selling spot)."
            ),
            Flashcard(
                id = "fc_fmp_03",
                chapterId = "c_fmp_10",
                bookCode = "FMP",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "Put-Call Parity with Discrete and Continuous Dividends",
                prompt = "What is the Put-Call Parity formula for European options with continuous yield q?",
                formulaLatex = "C + K e^{-rT} = P + S_0 e^{-qT}",
                answer = "A fiduciary call (Call + PV of strike) exactly replicates a protective put (Put + Stock).",
                variablesLegend = listOf(
                    "C" to "European Call Price",
                    "P" to "European Put Price",
                    "K e^{-rT}" to "Present Value of Strike Strike discounted at risk-free rate",
                    "S_0 e^{-qT}" to "Spot price adjusted for continuous dividends"
                ),
                assumptionsAndEdgeCases = "Holds strictly for European options. Violations create conversion or reversal arbitrage opportunities."
            ),

            // --- Part I: VRM ---
            Flashcard(
                id = "fc_vrm_01",
                chapterId = "c_vrm_01",
                bookCode = "VRM",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "Parametric Value-at-Risk (VaR) and Expected Shortfall (ES)",
                prompt = "State the parametric formula for 1-day 99% or 95% VaR and define Expected Shortfall (CVaR).",
                formulaLatex = "VaR_\\alpha = -(\\mu \\Delta t - Z_\\alpha \\cdot \\sigma \\sqrt{\\Delta t}) \\cdot P \\approx Z_\\alpha \\cdot \\sigma \\sqrt{\\Delta t} \\cdot P",
                answer = "VaR is the maximum dollar loss at confidence alpha over horizon delta t. Expected Shortfall (ES) is the conditional expectation of loss exceeding VaR: ES = E[Loss | Loss > VaR].",
                variablesLegend = listOf(
                    "Z_{95\\%}" to "1.645 (one-tailed standard normal)",
                    "Z_{99\\%}" to "2.326 (one-tailed standard normal)",
                    "\\sigma" to "Periodic asset or portfolio volatility",
                    "P" to "Total portfolio mark-to-market position value"
                ),
                assumptionsAndEdgeCases = "VaR is NOT a coherent risk measure because it violates sub-additivity under fat-tailed distributions. Expected Shortfall IS coherent."
            ),
            Flashcard(
                id = "fc_vrm_02",
                chapterId = "c_vrm_05",
                bookCode = "VRM",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "Black-Scholes-Merton (BSM) Call Formula & Greeks",
                prompt = "State the BSM call price formula and expressions for Delta, Gamma, and Vega.",
                formulaLatex = "C = S_0 N(d_1) - K e^{-rT} N(d_2), \\quad \\Delta = N(d_1), \\quad \\Gamma = \\frac{N'(d_1)}{S_0 \\sigma \\sqrt{T}}, \\quad \\mathcal{V} = S_0 \\sqrt{T} N'(d_1)",
                answer = "d1 = [ln(S0/K) + (r + sigma^2/2)T] / [sigma*sqrt(T)], and d2 = d1 - sigma*sqrt(T). N(d2) is the risk-neutral probability of expiring in the money.",
                assumptionsAndEdgeCases = "Assumes geometric Brownian motion, constant volatility and interest rates, lognormal prices, frictionless trading. Vega and Gamma are identical for European Call and Put."
            ),
            Flashcard(
                id = "fc_vrm_03",
                chapterId = "c_vrm_06",
                bookCode = "VRM",
                part = ExamPart.PART_I,
                type = CardType.FORMULA,
                title = "Modified Duration & Convexity Price Approximation",
                prompt = "What is the two-term Taylor expansion for bond price change using Modified Duration and Convexity?",
                formulaLatex = "\\frac{\\Delta P}{P} \\approx -D^* \\cdot \\Delta y + \\frac{1}{2} C \\cdot (\\Delta y)^2",
                answer = "Duration captures linear interest rate slope; Convexity accounts for curvature. Modified Duration D* = Macaulay Duration / (1 + y/m).",
                variablesLegend = listOf(
                    "D^*" to "Modified Duration",
                    "C" to "Bond Convexity = (1/P) * d^2P / dy^2",
                    "\\Delta y" to "Change in yield to maturity (in decimals)"
                ),
                assumptionsAndEdgeCases = "For large yield increases, duration overstates price drop; convexity softens the loss. For yield drops, convexity magnifies price gain."
            ),

            // --- Part II: MRM ---
            Flashcard(
                id = "fc_mrm_01",
                chapterId = "c_mrm_02",
                bookCode = "MRM",
                part = ExamPart.PART_II,
                type = CardType.THEORY,
                title = "Extreme Value Theory (EVT): GEV vs. Peaks-Over-Threshold (POT)",
                prompt = "Compare the Block Maxima (GEV) and Peaks-Over-Threshold (POT/GPD) approaches in EVT.",
                answer = "1. Block Maxima (GEV): Splits historical data into fixed blocks (e.g. annual maxima). Fits Generalized Extreme Value distribution (Frechet, Gumbel, Weibull). Wasteful of tail data.\n2. Peaks-Over-Threshold (POT): Sets high threshold u. Models all exceedances X - u using Generalized Pareto Distribution (GPD). Far more efficient for financial tail estimation.",
                assumptionsAndEdgeCases = "Threshold u selection is a bias-variance tradeoff: too high gives large variance, too low includes central non-tail data."
            ),
            Flashcard(
                id = "fc_mrm_02",
                chapterId = "c_mrm_03",
                bookCode = "MRM",
                part = ExamPart.PART_II,
                type = CardType.FORMULA,
                title = "Kupiec Proportion of Failures (POF) Likelihood Ratio Test",
                prompt = "What is the likelihood ratio test statistic for Kupiec backtesting of VaR exceptions?",
                formulaLatex = "LR_{POF} = -2 \\ln \\left[ \\frac{p^x (1-p)^{N-x}}{(x/N)^x (1 - x/N)^{N-x}} \\right] \\sim \\chi^2(1)",
                answer = "Tests H0: failure rate equals alpha against alternative. Under H0, LR is chi-squared distributed with 1 degree of freedom (critical value 3.841 at 5% significance).",
                variablesLegend = listOf(
                    "N" to "Total backtesting days (typically 250 days)",
                    "x" to "Number of observed VaR exceedances",
                    "p" to "Nominal failure rate (e.g., 0.01 for 99% VaR, 0.05 for 95% VaR)"
                ),
                assumptionsAndEdgeCases = "Only tests exception frequency, not clustering. Christoffersen test combines POF with independence test (Markov chain)."
            ),

            // --- Part II: CRM ---
            Flashcard(
                id = "fc_crm_01",
                chapterId = "c_crm_02",
                bookCode = "CRM",
                part = ExamPart.PART_II,
                type = CardType.FORMULA,
                title = "Merton Structural Model of Corporate Default",
                prompt = "Under Merton's model, how is equity and debt viewed as options on firm asset value V?",
                formulaLatex = "E_T = \\max(V_T - D, 0), \\quad Debt_T = V_T - E_T = \\min(V_T, D) = D - \\max(D - V_T, 0)",
                answer = "Equity is a European Call on firm assets V with strike equal to face value of debt D. Risky debt equals risk-free debt minus a put option on firm assets (credit spread).",
                assumptionsAndEdgeCases = "Distance to Default (DD) = [ln(V0/D) + (mu - 0.5*sigma_V^2)T] / [sigma_V*sqrt(T)]. Probability of Default = N(-DD)."
            ),
            Flashcard(
                id = "fc_crm_02",
                chapterId = "c_crm_04",
                bookCode = "CRM",
                part = ExamPart.PART_II,
                type = CardType.FORMULA,
                title = "Credit Expected Loss (EL) vs. Unexpected Loss (UL)",
                prompt = "What are the formulas for Expected Loss and Unexpected Loss across a credit exposure?",
                formulaLatex = "EL = PD \\times LGD \\times EAD, \\quad UL = EAD \\sqrt{PD \\cdot \\sigma_{LGD}^2 + LGD^2 \\cdot \\sigma_{PD}^2}",
                answer = "Expected Loss is budgeted as ordinary operating expense via loan loss provisions. Unexpected Loss drives economic capital requirement.",
                variablesLegend = listOf(
                    "PD" to "Probability of Default",
                    "LGD" to "Loss Given Default = 1 - Recovery Rate (RR)",
                    "EAD" to "Exposure at Default"
                ),
                assumptionsAndEdgeCases = "Basel IRB risk-weight formula uses Vasicek single-factor asymptotic model to calculate capital covering 99.9% UL."
            ),
            Flashcard(
                id = "fc_crm_03",
                chapterId = "c_crm_08",
                bookCode = "CRM",
                part = ExamPart.PART_II,
                type = CardType.THEORY,
                title = "CVA, DVA, FVA, and Wrong-Way Risk (WWR)",
                prompt = "Define Credit Valuation Adjustment (CVA) and distinguish Specific vs. General Wrong-Way Risk.",
                answer = "CVA is the market value of counterparty credit risk on OTC derivatives. DVA is Debt Valuation Adjustment (own credit risk).\nWrong-Way Risk (WWR) occurs when exposure to counterparty is positively correlated with counterparty default probability.\n- Specific WWR: direct structural connection (e.g. buying put on company A written by company A subsidiary).\n- General WWR: macroeconomic factor simultaneously increases exposure and default rate (e.g. cross-currency swap where foreign currency depreciates as sovereign debt crisis emerges).",
                assumptionsAndEdgeCases = "Right-Way Risk occurs when exposure drops as default probability rises (e.g. buying put on gold from gold producer)."
            ),

            // --- Part II: ORR ---
            Flashcard(
                id = "fc_orr_01",
                chapterId = "c_orr_01",
                bookCode = "ORR",
                part = ExamPart.PART_II,
                type = CardType.THEORY,
                title = "Basel III Standardized Measurement Approach (SMA) for OpRisk",
                prompt = "How is the operational risk capital calculated under the Basel III Standardized Measurement Approach (SMA)?",
                formulaLatex = "K_{SMA} = BIC \\times ILM, \\quad BIC = \\sum \\alpha_i \\cdot BI_i, \\quad ILM = \\ln \\left( \\exp(1) - 1 + \\left( \\frac{LC}{BIC} \\right)^{0.8} \\right)",
                answer = "Replaces BIA, TSA, and AMA. Combines Business Indicator Component (BIC based on financial statement volume: interest, services, financial components) with Internal Loss Multiplier (ILM based on bank's 10-year historical loss component LC).",
                assumptionsAndEdgeCases = "If LC = BIC, ILM = 1. If bank has poor historical loss track record (LC > BIC), ILM > 1, penalizing bank with higher capital charge."
            ),

            // --- Part II: LTRM ---
            Flashcard(
                id = "fc_ltrm_01",
                chapterId = "c_ltrm_03",
                bookCode = "LTRM",
                part = ExamPart.PART_II,
                type = CardType.FORMULA,
                title = "Basel III Liquidity Coverage Ratio (LCR) & NSFR",
                prompt = "State the formulas and required minimum regulatory levels for LCR and Net Stable Funding Ratio (NSFR).",
                formulaLatex = "LCR = \\frac{\\text{High-Quality Liquid Assets (HQLA)}}{\\text{Total Net Cash Outflows over 30 Days}} \\ge 100\\%, \\quad NSFR = \\frac{\\text{Available Stable Funding (ASF)}}{\\text{Required Stable Funding (RSF)}} \\ge 100\\%",
                answer = "LCR addresses acute short-term 30-day liquidity stress. NSFR addresses structural, medium-to-long term 1-year asset-liability funding mismatch.",
                assumptionsAndEdgeCases = "HQLA consists of Level 1 (cash, central bank reserves, 0% risk sovereign debt with 0% haircut) and Level 2 (2A with 15% haircut, 2B with 50% haircut). Level 2 capped at 40% of total HQLA."
            ),

            // --- Part II: RMIM ---
            Flashcard(
                id = "fc_rmim_01",
                chapterId = "c_rmim_04",
                bookCode = "RMIM",
                part = ExamPart.PART_II,
                type = CardType.FORMULA,
                title = "Component VaR and Marginal VaR Decomposition",
                prompt = "How is Portfolio VaR decomposed into Marginal VaR and Component VaR (Euler's Theorem)?",
                formulaLatex = "MVaR_i = \\frac{\\partial VaR_p}{\\partial w_i} = \\beta_{i,p} \\cdot \\frac{VaR_p}{W}, \\quad CVaR_i = w_i \\cdot MVaR_i, \\quad \\sum_{i=1}^N CVaR_i = VaR_p",
                answer = "Marginal VaR is the derivative of portfolio VaR with respect to dollar weight wi. Component VaR is the dollar risk contribution such that their sum equals total portfolio VaR exactly.",
                variablesLegend = listOf(
                    "\\beta_{i,p}" to "Beta of asset i relative to total portfolio = Cov(R_i, R_p) / Var(R_p)",
                    "CVaR_i" to "Component VaR of position i"
                ),
                assumptionsAndEdgeCases = "If CVaRi / Portfolio VaR > wi, increasing position i increases portfolio risk disproportionately."
            ),

            // --- Part II: CI ---
            Flashcard(
                id = "fc_ci_01",
                chapterId = "c_ci_02",
                bookCode = "CI",
                part = ExamPart.PART_II,
                type = CardType.THEORY,
                title = "TCFD Framework & Physical vs. Transition Climate Risks",
                prompt = "What are the 4 core pillars of TCFD and how do Physical Risks differ from Transition Risks?",
                answer = "TCFD 4 Pillars: Governance, Strategy, Risk Management, Metrics & Targets.\n- Physical Risks: Acute weather shocks (floods, hurricanes) and chronic shifts (rising sea levels, sustained heatwaves) impacting physical facilities and agricultural yields.\n- Transition Risks: Policy & legal shifts (carbon taxation, emissions caps), technology substitution (renewable energy replacing fossil assets leading to stranded assets), market preference changes, and reputational backlash.",
                assumptionsAndEdgeCases = "NGFS (Network for Greening the Financial System) scenarios model Orderly, Disorderly, and Hot-House World pathways."
            )
        )
    }
}
