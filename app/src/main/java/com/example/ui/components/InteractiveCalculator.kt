package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.math.FinancialMathEngine
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.Navy900
import com.example.ui.theme.QuartileQ1Green
import com.example.ui.theme.QuartileQ2Yellow
import com.example.ui.theme.QuartileQ4Red
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SoftBlueContainer
import java.text.NumberFormat
import java.util.Locale

@Composable
fun InteractiveCalculator(
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Parametric VaR",
        "BSM & Greeks",
        "Duration & Convexity",
        "Credit Expected Loss",
        "Basel III Ratios"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_calculator_screen")
    ) {
        // Tab header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(SoftBlueContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Financial Risk Workbench",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Real-time Quantitative Risk Solvers",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    contentColor = ElectricBlue
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Selected Workbench Calculator
        when (selectedTab) {
            0 -> VaRCalculatorView()
            1 -> BSMCalculatorView()
            2 -> BondSensitivityCalculatorView()
            3 -> CreditELCalculatorView()
            4 -> BaselCalculatorView()
        }
    }
}

@Composable
private fun VaRCalculatorView() {
    var portfolioValueStr by remember { mutableStateOf("1000000") }
    var volPercentStr by remember { mutableStateOf("20") }
    var horizonDaysStr by remember { mutableStateOf("1") }
    var confidencePctStr by remember { mutableStateOf("99") }
    var expectedReturnStr by remember { mutableStateOf("0") }

    val pVal = portfolioValueStr.toDoubleOrNull() ?: 1000000.0
    val vol = volPercentStr.toDoubleOrNull() ?: 20.0
    val horizon = horizonDaysStr.toDoubleOrNull() ?: 1.0
    val conf = confidencePctStr.toDoubleOrNull() ?: 99.0
    val ret = expectedReturnStr.toDoubleOrNull() ?: 0.0

    val result = FinancialMathEngine.calculateVaR(
        portfolioValue = pVal,
        volatilityPercent = vol,
        horizonDays = horizon,
        confidencePct = conf,
        expectedReturnAnnualPct = ret
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Parametric Value-at-Risk (VaR)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "VaR(α, T) = [-μ*T + Z_α * σ * √T] * Portfolio",
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall.copy(color = ElectricBlue)
            )

            Spacer(modifier = Modifier.height(14.dp))

            CalcNumberInput(
                label = "Portfolio Value ($)",
                value = portfolioValueStr,
                onValueChange = { portfolioValueStr = it }
            )
            CalcNumberInput(
                label = "Annualized Volatility σ (%)",
                value = volPercentStr,
                onValueChange = { volPercentStr = it }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcNumberInput(
                    label = "Horizon T (Days)",
                    value = horizonDaysStr,
                    onValueChange = { horizonDaysStr = it },
                    modifier = Modifier.weight(1f)
                )
                CalcNumberInput(
                    label = "Confidence α (e.g. 95, 99)",
                    value = confidencePctStr,
                    onValueChange = { confidencePctStr = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Results Display Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Navy900,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "SOLVER RESULTS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ResultRow(
                        label = "Dollar VaR (${conf}%):",
                        value = formatCurrency(result.dollarVaR),
                        valueColor = Color(0xFF38BDF8)
                    )
                    ResultRow(
                        label = "Percentage VaR:",
                        value = "${String.format(Locale.US, "%.3f", result.percentageVaR)}%",
                        valueColor = Color.White
                    )
                    ResultRow(
                        label = "Basel Scaled 10-Day VaR:",
                        value = formatCurrency(result.tenDayScaledVaR),
                        valueColor = Color(0xFFFBBF24)
                    )
                    ResultRow(
                        label = "Z-Score Evaluated:",
                        value = String.format(Locale.US, "%.3f", result.zScore),
                        valueColor = Color(0xFFCBD5E1)
                    )
                }
            }
        }
    }
}

@Composable
private fun BSMCalculatorView() {
    var spotStr by remember { mutableStateOf("100") }
    var strikeStr by remember { mutableStateOf("100") }
    var rateStr by remember { mutableStateOf("5") }
    var volStr by remember { mutableStateOf("25") }
    var timeDaysStr by remember { mutableStateOf("180") }
    var dividendStr by remember { mutableStateOf("0") }

    val s = spotStr.toDoubleOrNull() ?: 100.0
    val k = strikeStr.toDoubleOrNull() ?: 100.0
    val r = rateStr.toDoubleOrNull() ?: 5.0
    val v = volStr.toDoubleOrNull() ?: 25.0
    val days = timeDaysStr.toDoubleOrNull() ?: 180.0
    val q = dividendStr.toDoubleOrNull() ?: 0.0

    val tYears = days / 365.0
    val res = FinancialMathEngine.calculateBSM(
        spot = s,
        strike = k,
        ratePercent = r,
        volPercent = v,
        timeYears = tYears,
        dividendYieldPercent = q
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Black-Scholes-Merton & Option Greeks",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcNumberInput(label = "Spot Price S₀ ($)", value = spotStr, onValueChange = { spotStr = it }, modifier = Modifier.weight(1f))
                CalcNumberInput(label = "Strike Price K ($)", value = strikeStr, onValueChange = { strikeStr = it }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcNumberInput(label = "Risk-free Rate r (%)", value = rateStr, onValueChange = { rateStr = it }, modifier = Modifier.weight(1f))
                CalcNumberInput(label = "Volatility σ (%)", value = volStr, onValueChange = { volStr = it }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcNumberInput(label = "Days to Expiry (T)", value = timeDaysStr, onValueChange = { timeDaysStr = it }, modifier = Modifier.weight(1f))
                CalcNumberInput(label = "Dividend Yield q (%)", value = dividendStr, onValueChange = { dividendStr = it }, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Navy900,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "PREMIUM & GREEKS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = GoldAccent)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ResultRow(label = "European Call Price:", value = "$${String.format(Locale.US, "%.4f", res.callPrice)}", valueColor = Color(0xFF34D399))
                    ResultRow(label = "European Put Price:", value = "$${String.format(Locale.US, "%.4f", res.putPrice)}", valueColor = Color(0xFFF87171))
                    ResultRow(label = "Delta (Call / Put):", value = "${String.format(Locale.US, "%.4f", res.deltaCall)} / ${String.format(Locale.US, "%.4f", res.deltaPut)}", valueColor = Color.White)
                    ResultRow(label = "Gamma (Γ):", value = String.format(Locale.US, "%.5f", res.gamma), valueColor = Color(0xFF38BDF8))
                    ResultRow(label = "Vega (per 1% σ):", value = "$${String.format(Locale.US, "%.4f", res.vega)}", valueColor = Color(0xFFFBBF24))
                    ResultRow(label = "Theta (decay/day):", value = "$${String.format(Locale.US, "%.4f", res.thetaCallPerDay)}", valueColor = Color(0xFFE2E8F0))
                }
            }
        }
    }
}

@Composable
private fun BondSensitivityCalculatorView() {
    var priceStr by remember { mutableStateOf("1000") }
    var modDurationStr by remember { mutableStateOf("7.5") }
    var convexityStr by remember { mutableStateOf("65") }
    var yieldChangeBpsStr by remember { mutableStateOf("100") }

    val p = priceStr.toDoubleOrNull() ?: 1000.0
    val d = modDurationStr.toDoubleOrNull() ?: 7.5
    val c = convexityStr.toDoubleOrNull() ?: 65.0
    val dy = yieldChangeBpsStr.toDoubleOrNull() ?: 100.0

    val res = FinancialMathEngine.calculateBondSensitivity(
        initialPrice = p,
        modifiedDuration = d,
        convexity = c,
        yieldChangeBps = dy
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Bond Sensitivity: Duration & Convexity",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "ΔP ≈ -D* * P * Δy + 0.5 * C * P * (Δy)²",
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall.copy(color = ElectricBlue)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcNumberInput(label = "Initial Bond Price ($)", value = priceStr, onValueChange = { priceStr = it }, modifier = Modifier.weight(1f))
                CalcNumberInput(label = "Modified Duration D*", value = modDurationStr, onValueChange = { modDurationStr = it }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcNumberInput(label = "Convexity C", value = convexityStr, onValueChange = { convexityStr = it }, modifier = Modifier.weight(1f))
                CalcNumberInput(label = "Yield Shift (bps)", value = yieldChangeBpsStr, onValueChange = { yieldChangeBpsStr = it }, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Navy900,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "PRICE SENSITIVITY BREAKDOWN",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = GoldAccent)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ResultRow(label = "Duration Dollar Effect:", value = "$${String.format(Locale.US, "%.2f", res.durationDollarEffect)}", valueColor = Color(0xFFF87171))
                    ResultRow(label = "Convexity Buffer (+0.5*C):", value = "+$${String.format(Locale.US, "%.2f", res.convexityDollarEffect)}", valueColor = Color(0xFF34D399))
                    ResultRow(label = "Net Price Change (ΔP):", value = "$${String.format(Locale.US, "%.2f", res.totalDollarChange)} (${String.format(Locale.US, "%.2f", res.percentageChange)}%)", valueColor = Color(0xFF38BDF8))
                    ResultRow(label = "New Bond Price:", value = "$${String.format(Locale.US, "%.2f", res.newPrice)}", valueColor = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CreditELCalculatorView() {
    var eadStr by remember { mutableStateOf("5000000") }
    var pdStr by remember { mutableStateOf("2.5") }
    var lgdStr by remember { mutableStateOf("45") }

    val ead = eadStr.toDoubleOrNull() ?: 5000000.0
    val pd = pdStr.toDoubleOrNull() ?: 2.5
    val lgd = lgdStr.toDoubleOrNull() ?: 45.0

    val res = FinancialMathEngine.calculateCreditEL(
        ead = ead,
        pdPercent = pd,
        lgdPercent = lgd
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Credit Expected Loss (EL)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "EL = PD * LGD * EAD",
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall.copy(color = ElectricBlue)
            )

            Spacer(modifier = Modifier.height(10.dp))

            CalcNumberInput(label = "Exposure at Default EAD ($)", value = eadStr, onValueChange = { eadStr = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcNumberInput(label = "Default Probability PD (%)", value = pdStr, onValueChange = { pdStr = it }, modifier = Modifier.weight(1f))
                CalcNumberInput(label = "Loss Given Default LGD (%)", value = lgdStr, onValueChange = { lgdStr = it }, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Navy900,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "EXPECTED LOSS PROVISIONS",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = GoldAccent)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ResultRow(label = "Expected Loss Dollar:", value = formatCurrency(res.expectedLossDollar), valueColor = Color(0xFFF87171))
                    ResultRow(label = "Expected Loss Rate:", value = "${String.format(Locale.US, "%.3f", res.expectedLossPct)}%", valueColor = Color(0xFF38BDF8))
                    ResultRow(label = "Required Provisions:", value = formatCurrency(res.expectedLossDollar), valueColor = Color.White)
                }
            }
        }
    }
}

@Composable
private fun BaselCalculatorView() {
    var cet1Str by remember { mutableStateOf("9000") }
    var at1Str by remember { mutableStateOf("2000") }
    var tier2Str by remember { mutableStateOf("3000") }
    var rwaStr by remember { mutableStateOf("100000") }

    val cet1 = cet1Str.toDoubleOrNull() ?: 9000.0
    val at1 = at1Str.toDoubleOrNull() ?: 2000.0
    val t2 = tier2Str.toDoubleOrNull() ?: 3000.0
    val rwa = rwaStr.toDoubleOrNull() ?: 100000.0

    val res = FinancialMathEngine.calculateBaselRatios(
        cet1Capital = cet1,
        at1Capital = at1,
        tier2Capital = t2,
        rwa = rwa
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Basel III Capital Ratios & Buffers",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(10.dp))

            CalcNumberInput(label = "Common Equity Tier 1 (CET1) (\$M)", value = cet1Str, onValueChange = { cet1Str = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcNumberInput(label = "Additional Tier 1 (AT1) (\$M)", value = at1Str, onValueChange = { at1Str = it }, modifier = Modifier.weight(1f))
                CalcNumberInput(label = "Tier 2 Capital (\$M)", value = tier2Str, onValueChange = { tier2Str = it }, modifier = Modifier.weight(1f))
            }
            CalcNumberInput(label = "Total Risk-Weighted Assets (RWA) (\$M)", value = rwaStr, onValueChange = { rwaStr = it })

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Navy900,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "REGULATORY CAPITAL ADEQUACY",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = GoldAccent)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    BaselTierRow(tier = res.cet1Tier)
                    BaselTierRow(tier = res.tier1Tier)
                    BaselTierRow(tier = res.totalCapitalTier)

                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (res.overallCompliance) QuartileQ1Green.copy(alpha = 0.2f) else QuartileQ4Red.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (res.overallCompliance) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (res.overallCompliance) QuartileQ1Green else QuartileQ4Red,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (res.overallCompliance) "Compliant: Meets all minimums & 2.5% Capital Conservation Buffer" else "Non-Compliant: Mandatory capital distribution restrictions triggered",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (res.overallCompliance) Color(0xFF34D399) else Color(0xFFF87171),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BaselTierRow(tier: com.example.math.FinancialMathEngine.BaselRatioTier) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = tier.name,
                style = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = "Min: ${tier.minRequiredPct}% • With CCB: ${tier.withBufferRequiredPct}%",
                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8), fontSize = 10.sp)
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${String.format(Locale.US, "%.2f", tier.actualRatioPct)}%",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (tier.isBufferPassed) QuartileQ1Green else if (tier.isPassed) QuartileQ2Yellow else QuartileQ4Red
                )
            )
            Text(
                text = if (tier.surplusDollar >= 0) "+$${String.format(Locale.US, "%.0f", tier.surplusDollar)}M surplus" else "$${String.format(Locale.US, "%.0f", tier.surplusDollar)}M deficit",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (tier.surplusDollar >= 0) Color(0xFF34D399) else Color(0xFFF87171),
                    fontSize = 10.sp
                )
            )
        }
    }
}

@Composable
private fun CalcNumberInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricBlue,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    )
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFCBD5E1))
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold,
                color = valueColor,
                fontFamily = FontFamily.Monospace
            )
        )
    }
}

private fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}
