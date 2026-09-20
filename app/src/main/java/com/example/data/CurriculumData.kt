package com.example.data

import com.example.data.model.Chapter
import com.example.data.model.CurriculumBook
import com.example.data.model.ExamPart

object CurriculumData {

    val books: List<CurriculumBook> by lazy {
        listOf(
            // ================= PART I BOOKS =================
            CurriculumBook(
                id = "b_frm",
                part = ExamPart.PART_I,
                code = "FRM",
                title = "Foundations of Risk Management",
                weightPercentage = 20,
                chapters = listOf(
                    createChapter("c_frm_01", "b_frm", "FRM", ExamPart.PART_I, 1, "The Building Blocks of Risk Management"),
                    createChapter("c_frm_02", "b_frm", "FRM", ExamPart.PART_I, 2, "How Do Firms Manage Financial Risk?"),
                    createChapter("c_frm_03", "b_frm", "FRM", ExamPart.PART_I, 3, "The Governance of Risk Management"),
                    createChapter("c_frm_04", "b_frm", "FRM", ExamPart.PART_I, 4, "Credit Risk Transfer Mechanisms"),
                    createChapter("c_frm_05", "b_frm", "FRM", ExamPart.PART_I, 5, "Modern Portfolio Management and the CAPM"),
                    createChapter("c_frm_06", "b_frm", "FRM", ExamPart.PART_I, 6, "The Arbitrage Pricing Theory and Multifactor Models of Risk"),
                    createChapter("c_frm_07", "b_frm", "FRM", ExamPart.PART_I, 7, "Risk-Adjusted Performance Measurement (RAPM)"),
                    createChapter("c_frm_08", "b_frm", "FRM", ExamPart.PART_I, 8, "Enterprise Risk Management (ERM) and Future Trends"),
                    createChapter("c_frm_09", "b_frm", "FRM", ExamPart.PART_I, 9, "Learning from Financial Disasters (LTCM, Barings, Orange County, etc.)"),
                    createChapter("c_frm_10", "b_frm", "FRM", ExamPart.PART_I, 10, "Anatomy of the Great Financial Crisis (2007–2009)"),
                    createChapter("c_frm_11", "b_frm", "FRM", ExamPart.PART_I, 11, "GARP Code of Conduct and Professional Standards"),
                    createChapter("c_frm_12", "b_frm", "FRM", ExamPart.PART_I, 12, "BCBS 239: Risk Data Aggregation and Reporting Principles")
                )
            ),
            CurriculumBook(
                id = "b_qa",
                part = ExamPart.PART_I,
                code = "QA",
                title = "Quantitative Analysis",
                weightPercentage = 20,
                chapters = listOf(
                    createChapter("c_qa_01", "b_qa", "QA", ExamPart.PART_I, 1, "Fundamentals of Probability & Bayes' Rule"),
                    createChapter("c_qa_02", "b_qa", "QA", ExamPart.PART_I, 2, "Random Variables and Probability Distributions"),
                    createChapter("c_qa_03", "b_qa", "QA", ExamPart.PART_I, 3, "Common Univariate Random Variables"),
                    createChapter("c_qa_04", "b_qa", "QA", ExamPart.PART_I, 4, "Multivariate Random Variables and Copulas"),
                    createChapter("c_qa_05", "b_qa", "QA", ExamPart.PART_I, 5, "Sample Moments and Estimators"),
                    createChapter("c_qa_06", "b_qa", "QA", ExamPart.PART_I, 6, "Hypothesis Testing and Confidence Intervals"),
                    createChapter("c_qa_07", "b_qa", "QA", ExamPart.PART_I, 7, "Linear Regression: Single Factor Models"),
                    createChapter("c_qa_08", "b_qa", "QA", ExamPart.PART_I, 8, "Linear Regression: Multiple Factor Models & Diagnostics (Heteroskedasticity, Multicollinearity)"),
                    createChapter("c_qa_09", "b_qa", "QA", ExamPart.PART_I, 9, "Stationary Time Series (AR, MA, ARMA Models)"),
                    createChapter("c_qa_10", "b_qa", "QA", ExamPart.PART_I, 10, "Non-Stationary Time Series (Unit Roots, Cointegration, Random Walks)"),
                    createChapter("c_qa_11", "b_qa", "QA", ExamPart.PART_I, 11, "Measuring Returns, Volatility, and Correlation"),
                    createChapter("c_qa_12", "b_qa", "QA", ExamPart.PART_I, 12, "Simulation & Bootstrapping Methods (Monte Carlo, Antithetic/Control Variates)"),
                    createChapter("c_qa_13", "b_qa", "QA", ExamPart.PART_I, 13, "Machine Learning in Risk Management")
                )
            ),
            CurriculumBook(
                id = "b_fmp",
                part = ExamPart.PART_I,
                code = "FMP",
                title = "Financial Markets and Products",
                weightPercentage = 30,
                chapters = listOf(
                    createChapter("c_fmp_01", "b_fmp", "FMP", ExamPart.PART_I, 1, "Banks, Insurance Companies, and Pension Funds"),
                    createChapter("c_fmp_02", "b_fmp", "FMP", ExamPart.PART_I, 2, "Fund Management and Alternative Investments"),
                    createChapter("c_fmp_03", "b_fmp", "FMP", ExamPart.PART_I, 3, "Introduction to Derivatives & Mechanics of Futures Markets"),
                    createChapter("c_fmp_04", "b_fmp", "FMP", ExamPart.PART_I, 4, "Hedging Strategies Using Futures and Hedge Ratio Calculation"),
                    createChapter("c_fmp_05", "b_fmp", "FMP", ExamPart.PART_I, 5, "Interest Rates, Spot Rates, Forward Rates, and Compounding"),
                    createChapter("c_fmp_06", "b_fmp", "FMP", ExamPart.PART_I, 6, "Determination of Forward and Futures Prices (Cost of Carry)"),
                    createChapter("c_fmp_07", "b_fmp", "FMP", ExamPart.PART_I, 7, "Interest Rate Futures (Eurodollar, Treasury Bond Futures, Duration-Based Hedging)"),
                    createChapter("c_fmp_08", "b_fmp", "FMP", ExamPart.PART_I, 8, "SWAPS: Interest Rate, Currency, and Cross-Currency Swaps"),
                    createChapter("c_fmp_09", "b_fmp", "FMP", ExamPart.PART_I, 9, "Mechanics of Options Markets & Trading Strategies"),
                    createChapter("c_fmp_10", "b_fmp", "FMP", ExamPart.PART_I, 10, "Properties of Stock Options and Put-Call Parity"),
                    createChapter("c_fmp_11", "b_fmp", "FMP", ExamPart.PART_I, 11, "Exotic Options (Barrier, Asian, Lookback, Digital)"),
                    createChapter("c_fmp_12", "b_fmp", "FMP", ExamPart.PART_I, 12, "Commodity Forwards and Futures"),
                    createChapter("c_fmp_13", "b_fmp", "FMP", ExamPart.PART_I, 13, "Foreign Exchange Risk & Covered/Uncovered Interest Parity"),
                    createChapter("c_fmp_14", "b_fmp", "FMP", ExamPart.PART_I, 14, "Corporate Bonds, Credit Ratings, and High-Yield Spreads"),
                    createChapter("c_fmp_15", "b_fmp", "FMP", ExamPart.PART_I, 15, "Mortgage-Backed Securities (MBS, CPR/PSA Prepayments, CMO Tranches)")
                )
            ),
            CurriculumBook(
                id = "b_vrm",
                part = ExamPart.PART_I,
                code = "VRM",
                title = "Valuation and Risk Models",
                weightPercentage = 30,
                chapters = listOf(
                    createChapter("c_vrm_01", "b_vrm", "VRM", ExamPart.PART_I, 1, "Measures of Financial Risk (VaR vs. Expected Shortfall, Coherent Risk Measures)"),
                    createChapter("c_vrm_02", "b_vrm", "VRM", ExamPart.PART_I, 2, "Quantifying Volatility in VaR (Historical Simulation, Parametric VaR, Hybrid)"),
                    createChapter("c_vrm_03", "b_vrm", "VRM", ExamPart.PART_I, 3, "Putting VaR to Work & VaR Mapping"),
                    createChapter("c_vrm_04", "b_vrm", "VRM", ExamPart.PART_I, 4, "Binomial Trees (One-Step, Multi-Step, American Options)"),
                    createChapter("c_vrm_05", "b_vrm", "VRM", ExamPart.PART_I, 5, "The Black-Scholes-Merton (BSM) Model & Greeks (Delta, Gamma, Vega, Theta, Rho)"),
                    createChapter("c_vrm_06", "b_vrm", "VRM", ExamPart.PART_I, 6, "Interest Rate Risk in the Banking Book (IRRBB) & Duration/Convexity"),
                    createChapter("c_vrm_07", "b_vrm", "VRM", ExamPart.PART_I, 7, "Country Risk and Sovereign Debt Valuation"),
                    createChapter("c_vrm_08", "b_vrm", "VRM", ExamPart.PART_I, 8, "Credit Risk Management: Ratings, Transition Matrices, Credit Scoring"),
                    createChapter("c_vrm_09", "b_vrm", "VRM", ExamPart.PART_I, 9, "Operational Risk: Basic Indicator, Standardized, and Advanced Approaches"),
                    createChapter("c_vrm_10", "b_vrm", "VRM", ExamPart.PART_I, 10, "Stress Testing, Reverse Stress Testing, and Scenario Analysis"),
                    createChapter("c_vrm_11", "b_vrm", "VRM", ExamPart.PART_I, 11, "Economic and Regulatory Capital Frameworks")
                )
            ),

            // ================= PART II BOOKS =================
            CurriculumBook(
                id = "b_mrm",
                part = ExamPart.PART_II,
                code = "MRM",
                title = "Market Risk Measurement and Management",
                weightPercentage = 20,
                chapters = listOf(
                    createChapter("c_mrm_01", "b_mrm", "MRM", ExamPart.PART_II, 1, "Estimating Market Risk Measures: Non-Parametric & Parametric VaR"),
                    createChapter("c_mrm_02", "b_mrm", "MRM", ExamPart.PART_II, 2, "Extreme Value Theory (EVT: GEV vs. Peaks-Over-Threshold)"),
                    createChapter("c_mrm_03", "b_mrm", "MRM", ExamPart.PART_II, 3, "Backtesting VaR Models (Kupiec POF, Christoffersen Independence Test)"),
                    createChapter("c_mrm_04", "b_mrm", "MRM", ExamPart.PART_II, 4, "VaR Mapping: Fixed Income, FX, Commodity, and Equity Portfolios"),
                    createChapter("c_mrm_05", "b_mrm", "MRM", ExamPart.PART_II, 5, "Advanced Greeks and Option Risk Management"),
                    createChapter("c_mrm_06", "b_mrm", "MRM", ExamPart.PART_II, 6, "Correlation Risk, Volatility Smiles, and Surface Dynamics"),
                    createChapter("c_mrm_07", "b_mrm", "MRM", ExamPart.PART_II, 7, "Fundamental Review of the Trading Book (FRTB): Standardized Approach vs. IMA")
                )
            ),
            CurriculumBook(
                id = "b_crm",
                part = ExamPart.PART_II,
                code = "CRM",
                title = "Credit Risk Measurement and Management",
                weightPercentage = 20,
                chapters = listOf(
                    createChapter("c_crm_01", "b_crm", "CRM", ExamPart.PART_II, 1, "Credit Ratings, Migration Matrices, and Rating Transitions"),
                    createChapter("c_crm_02", "b_crm", "CRM", ExamPart.PART_II, 2, "Structural Models of Default (Merton Model, KMV)"),
                    createChapter("c_crm_03", "b_crm", "CRM", ExamPart.PART_II, 3, "Reduced-Form Default Models and Hazard Rates"),
                    createChapter("c_crm_04", "b_crm", "CRM", ExamPart.PART_II, 4, "Estimating Default Probabilities (PD), Loss Given Default (LGD), and Exposure at Default (EAD)"),
                    createChapter("c_crm_05", "b_crm", "CRM", ExamPart.PART_II, 5, "Credit Derivatives: Single-Name CDS, Index CDS, Basket CDS"),
                    createChapter("c_crm_06", "b_crm", "CRM", ExamPart.PART_II, 6, "Collateralized Debt Obligations (CDO Waterfall, Copula Correlation Modeling)"),
                    createChapter("c_crm_07", "b_crm", "CRM", ExamPart.PART_II, 7, "Counterparty Credit Risk (CCR): PFE, Expected Exposure, and Effective EE"),
                    createChapter("c_crm_08", "b_crm", "CRM", ExamPart.PART_II, 8, "Credit Valuation Adjustment (CVA), DVA, FVA, and Wrong-Way Risk"),
                    createChapter("c_crm_09", "b_crm", "CRM", ExamPart.PART_II, 9, "Basel II/III/IV Capital Frameworks for Credit Risk (SA vs. IRB Approaches)")
                )
            ),
            CurriculumBook(
                id = "b_orr",
                part = ExamPart.PART_II,
                code = "ORR",
                title = "Operational Risk and Resiliency",
                weightPercentage = 20,
                chapters = listOf(
                    createChapter("c_orr_01", "b_orr", "ORR", ExamPart.PART_II, 1, "Basel Standardized Measurement Approach (SMA) for Operational Risk"),
                    createChapter("c_orr_02", "b_orr", "ORR", ExamPart.PART_II, 2, "Risk Capacity, Appetite, and Risk Control Self-Assessments (RCSA)"),
                    createChapter("c_orr_03", "b_orr", "ORR", ExamPart.PART_II, 3, "Key Risk Indicators (KRIs) and Loss Data Collection"),
                    createChapter("c_orr_04", "b_orr", "ORR", ExamPart.PART_II, 4, "Cyber Resilience, Information Security, and Cloud Third-Party Vendor Risk"),
                    createChapter("c_orr_05", "b_orr", "ORR", ExamPart.PART_II, 5, "Model Risk Management (SR 11-7 / Model Governance & Validation)"),
                    createChapter("c_orr_06", "b_orr", "ORR", ExamPart.PART_II, 6, "Business Continuity Planning (BCP) and Scenario Analysis"),
                    createChapter("c_orr_07", "b_orr", "ORR", ExamPart.PART_II, 7, "Conduct Risk, Reputational Risk, and Organizational Culture")
                )
            ),
            CurriculumBook(
                id = "b_ltrm",
                part = ExamPart.PART_II,
                code = "LTRM",
                title = "Liquidity and Treasury Risk Measurement and Management",
                weightPercentage = 15,
                chapters = listOf(
                    createChapter("c_ltrm_01", "b_ltrm", "LTRM", ExamPart.PART_II, 1, "Liquidity Principles: Funding vs. Market Liquidity"),
                    createChapter("c_ltrm_02", "b_ltrm", "LTRM", ExamPart.PART_II, 2, "Liquidity Risk Metrics: Bid-Ask Spread, Market Depth, Resiliency, Liquidity-Adjusted VaR (L-VaR)"),
                    createChapter("c_ltrm_03", "b_ltrm", "LTRM", ExamPart.PART_II, 3, "Basel III Liquidity Standards: Liquidity Coverage Ratio (LCR) & Net Stable Funding Ratio (NSFR)"),
                    createChapter("c_ltrm_04", "b_ltrm", "LTRM", ExamPart.PART_II, 4, "Intraday Liquidity Management and Contingency Funding Plans (CFP)"),
                    createChapter("c_ltrm_05", "b_ltrm", "LTRM", ExamPart.PART_II, 5, "Funds Transfer Pricing (FTP) and Balance Sheet Optimization"),
                    createChapter("c_ltrm_06", "b_ltrm", "LTRM", ExamPart.PART_II, 6, "Asset-Liability Management (ALM) & Managing Non-Maturity Deposits (NMDs)")
                )
            ),
            CurriculumBook(
                id = "b_rmim",
                part = ExamPart.PART_II,
                code = "RMIM",
                title = "Risk Management and Investment Management",
                weightPercentage = 15,
                chapters = listOf(
                    createChapter("c_rmim_01", "b_rmim", "RMIM", ExamPart.PART_II, 1, "Factor Theory and Portfolio Risk Budgeting"),
                    createChapter("c_rmim_02", "b_rmim", "RMIM", ExamPart.PART_II, 2, "Alpha, Beta, Tracking Error, and Information Ratio Decomposition"),
                    createChapter("c_rmim_03", "b_rmim", "RMIM", ExamPart.PART_II, 3, "Hedge Fund Risk Exposures, Style Analysis, and Operational Due Diligence"),
                    createChapter("c_rmim_04", "b_rmim", "RMIM", ExamPart.PART_II, 4, "Portfolio VaR, Component VaR, and Marginal VaR"),
                    createChapter("c_rmim_05", "b_rmim", "RMIM", ExamPart.PART_II, 5, "Performance Attribution: Brinson-Fachler Model"),
                    createChapter("c_rmim_06", "b_rmim", "RMIM", ExamPart.PART_II, 6, "Pension Fund Risk Management and Liability-Driven Investing (LDI)")
                )
            ),
            CurriculumBook(
                id = "b_ci",
                part = ExamPart.PART_II,
                code = "CI",
                title = "Current Issues in Financial Markets",
                weightPercentage = 10,
                chapters = listOf(
                    createChapter("c_ci_01", "b_ci", "CI", ExamPart.PART_II, 1, "Artificial Intelligence & Machine Learning in Risk Governance"),
                    createChapter("c_ci_02", "b_ci", "CI", ExamPart.PART_II, 2, "Climate Risk Modeling, TCFD Frameworks, and Transition Scenarios"),
                    createChapter("c_ci_03", "b_ci", "CI", ExamPart.PART_II, 3, "Private Credit and Direct Lending Structural Risks"),
                    createChapter("c_ci_04", "b_ci", "CI", ExamPart.PART_II, 4, "Geopolitical Shocks and Global Financial Resilience"),
                    createChapter("c_ci_05", "b_ci", "CI", ExamPart.PART_II, 5, "Digital Assets, Tokenization, and Central Bank Digital Currencies (CBDCs)")
                )
            )
        )
    }

    private fun createChapter(
        id: String,
        bookId: String,
        bookCode: String,
        part: ExamPart,
        readingNumber: Int,
        title: String
    ): Chapter {
        return Chapter(
            id = id,
            bookId = bookId,
            bookCode = bookCode,
            part = part,
            readingNumber = readingNumber,
            title = title
        )
    }
}
