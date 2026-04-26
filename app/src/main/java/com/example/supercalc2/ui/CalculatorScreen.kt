package com.example.supercalc2.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.supercalc2.math.AngleMode
import com.example.supercalc2.viewmodel.CalculatorViewModel
import com.example.supercalc2.viewmodel.NumBase

// ─── Color palette ────────────────────────────────────────────────────────────
private val BG            = Color(0xFF1E1E1E)
private val DisplayBg     = Color(0xFF4A5140)   // LCD olive-green
private val DisplayText   = Color(0xFF1A1A0A)
private val DisplaySub    = Color(0xFF2A2A1A)

private val BtnGraphite   = Color(0xFF3A3A3A)
private val BtnGraphiteTp = Color(0xFF4A4A4A)
private val BtnDarkBlue   = Color(0xFF1C2A4A)
private val BtnDarkBlueTp = Color(0xFF223366)
private val BtnDarkRed    = Color(0xFF8B1A1A)
private val BtnDarkRedTp  = Color(0xFFAA2020)
private val BtnYellow     = Color(0xFFD4B800)
private val BtnYellowTp   = Color(0xFFFFD600)

private val TextWhite     = Color(0xFFEEEEEE)
private val TextYellow    = Color(0xFFFFD600)
private val TextOrange    = Color(0xFFFF8800)
private val TextRed       = Color(0xFFFF4444)

// ─── Button data model ────────────────────────────────────────────────────────
data class CalcButton(
    val label: String,
    val shiftLabel: String = "",   // shown in yellow above button
    val action: String = "",       // action sent to VM (defaults to label)
    val color: BtnColor = BtnColor.GRAPHITE,
    val textColor: Color = TextWhite,
    val span: Int = 1              // column span
)

enum class BtnColor { GRAPHITE, DARK_BLUE, DARK_RED, YELLOW, YELLOW_OUTLINE }

// ─── Button layout definition ─────────────────────────────────────────────────
private val ROW0 = listOf(
    CalcButton("SHIFT", "", "SHIFT", BtnColor.YELLOW, Color(0xFF222222)),
    CalcButton("DRG►", "", "DEG",   BtnColor.DARK_BLUE),
    CalcButton("FSE",  "", "FSE",   BtnColor.DARK_BLUE),
    CalcButton("MR",   "", "MR",    BtnColor.DARK_BLUE),
    CalcButton("MS",   "", "MS",    BtnColor.DARK_BLUE),
    CalcButton("M+",   "", "M+",    BtnColor.DARK_BLUE)
)
private val ROW1 = listOf(
    CalcButton("sin",  "sin⁻¹", "sin",  BtnColor.DARK_BLUE),
    CalcButton("cos",  "cos⁻¹", "cos",  BtnColor.DARK_BLUE),
    CalcButton("tan",  "tan⁻¹", "tan",  BtnColor.DARK_BLUE),
    CalcButton("ln",   "eˣ",    "ln",   BtnColor.DARK_BLUE),
    CalcButton("log",  "10ˣ",   "log",  BtnColor.DARK_BLUE)
)
private val ROW2 = listOf(
    CalcButton("x√y",  "yˣ",    "^",    BtnColor.DARK_BLUE),
    CalcButton("√",    "³√",    "√",    BtnColor.DARK_BLUE),
    CalcButton("x²",   "x³",    "x²",   BtnColor.DARK_BLUE),
    CalcButton("%",    "1/x",   "%",    BtnColor.DARK_BLUE),
    CalcButton("(",    ")",     "(",    BtnColor.DARK_BLUE),
    CalcButton(")",    ")",     ")",    BtnColor.DARK_BLUE)
)
private val ROW3 = listOf(
    CalcButton("7",  color = BtnColor.GRAPHITE),
    CalcButton("8",  color = BtnColor.GRAPHITE),
    CalcButton("9",  color = BtnColor.GRAPHITE),
    CalcButton("DEL","",   "DEL", BtnColor.DARK_RED),
    CalcButton("AC", "",   "AC",  BtnColor.DARK_RED)
)
private val ROW4 = listOf(
    CalcButton("n!",  "nCr", "n!",  BtnColor.DARK_BLUE),
    CalcButton("nCr", "nPr", "nCr", BtnColor.DARK_BLUE),
    CalcButton("nPr", "Ran", "nPr", BtnColor.DARK_BLUE),
    CalcButton("DEC", "",    "DEC", BtnColor.GRAPHITE),
    CalcButton("HEX", "",    "HEX", BtnColor.GRAPHITE)
)
private val ROW5 = listOf(
    CalcButton("4",  color = BtnColor.GRAPHITE),
    CalcButton("5",  color = BtnColor.GRAPHITE),
    CalcButton("6",  color = BtnColor.GRAPHITE),
    CalcButton("×",  color = BtnColor.GRAPHITE),
    CalcButton("÷",  color = BtnColor.GRAPHITE)
)
private val ROW6 = listOf(
    CalcButton("π",   "e",   "π",   BtnColor.DARK_BLUE),
    CalcButton("e",   "π",   "e",   BtnColor.DARK_BLUE),
    CalcButton("3",   color = BtnColor.GRAPHITE),
    CalcButton("OCT", "",    "OCT", BtnColor.GRAPHITE),
    CalcButton("BIN", "",    "BIN", BtnColor.GRAPHITE)
)
private val ROW7 = listOf(
    CalcButton("1",  color = BtnColor.GRAPHITE),
    CalcButton("2",  color = BtnColor.GRAPHITE),
    CalcButton("3",  color = BtnColor.GRAPHITE),
    CalcButton("+",  color = BtnColor.GRAPHITE),
    CalcButton("-",  color = BtnColor.GRAPHITE)
)
private val ROW8 = listOf(
    CalcButton("CONV","",   "CONV", BtnColor.DARK_BLUE),
    CalcButton("CNST","",   "CNST", BtnColor.DARK_BLUE),
    CalcButton("±",   "",   "±",    BtnColor.GRAPHITE),
    CalcButton("MOD", "",   "MOD",  BtnColor.GRAPHITE),
    CalcButton("ANS", "",   "ANS",  BtnColor.GRAPHITE)
)
private val ROW9 = listOf(
    CalcButton("0",   "",   "0",    BtnColor.GRAPHITE, span = 2),
    CalcButton(".",   "",   ".",    BtnColor.GRAPHITE),
    CalcButton("EXP", "",   "EXP",  BtnColor.GRAPHITE),
    CalcButton("=",   "",   "=",    BtnColor.YELLOW, Color(0xFF111111))
)

private val ALL_ROWS = listOf(ROW0, ROW1, ROW2, ROW3, ROW4, ROW5, ROW6, ROW7, ROW8, ROW9)

// ─── Main Screen ──────────────────────────────────────────────────────────────
@Composable
fun CalculatorScreen(
    modifier: Modifier = Modifier,
    vm: CalculatorViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    Column(
        modifier = modifier
            .background(BG)
            .fillMaxSize()
    ) {
        // Display area
        Display(
            expression   = state.expression,
            result       = state.result,
            angleMode    = state.angleMode,
            isShift      = state.isShiftActive,
            hasMemory    = state.hasMemory,
            numBase      = state.numBase
        )

        // Button grid
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            ALL_ROWS.forEach { row ->
                ButtonRow(row = row, isShift = state.isShiftActive) { action ->
                    vm.onAction(action)
                }
            }
        }
    }
}

// ─── LCD Display ──────────────────────────────────────────────────────────────
@Composable
fun Display(
    expression: String,
    result: String,
    angleMode: AngleMode,
    isShift: Boolean,
    hasMemory: Boolean,
    numBase: NumBase
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DisplayBg)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
            // Status indicators row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isShift) Indicator("SHIFT", Color(0xFF443300))
                    if (hasMemory) Indicator("M", Color(0xFF1A3A1A))
                    Indicator(
                        when (angleMode) {
                            AngleMode.DEG  -> "DEG"
                            AngleMode.RAD  -> "RAD"
                            AngleMode.GRAD -> "GRAD"
                        },
                        Color(0xFF1A1A3A)
                    )
                    if (numBase != NumBase.DEC) {
                        Indicator(numBase.name, Color(0xFF3A1A1A))
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Expression (smaller, secondary line)
            if (expression.isNotEmpty()) {
                Text(
                    text = expression,
                    color = DisplaySub,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Main result
            val resultFontSize = when {
                result.length > 14 -> 26.sp
                result.length > 10 -> 32.sp
                else               -> 42.sp
            }
            Text(
                text = result,
                color = DisplayText,
                fontSize = resultFontSize,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun Indicator(text: String, bg: Color) {
    Text(
        text = text,
        color = DisplayText,
        fontSize = 10.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(bg.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp)
    )
}

// ─── Button Row ───────────────────────────────────────────────────────────────
@Composable
fun ButtonRow(
    row: List<CalcButton>,
    isShift: Boolean,
    onAction: (String) -> Unit
) {
    val totalSpans = row.sumOf { it.span }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        row.forEach { btn ->
            CalcButtonView(
                btn = btn,
                isShift = isShift,
                modifier = Modifier.weight(btn.span.toFloat()),
                onAction = onAction
            )
        }
    }
}

// ─── Individual Button ────────────────────────────────────────────────────────
@Composable
fun CalcButtonView(
    btn: CalcButton,
    isShift: Boolean,
    modifier: Modifier = Modifier,
    onAction: (String) -> Unit
) {
    val (bg, bgTop) = when (btn.color) {
        BtnColor.GRAPHITE      -> BtnGraphite to BtnGraphiteTp
        BtnColor.DARK_BLUE     -> BtnDarkBlue to BtnDarkBlueTp
        BtnColor.DARK_RED      -> BtnDarkRed  to BtnDarkRedTp
        BtnColor.YELLOW        -> BtnYellow   to BtnYellowTp
        BtnColor.YELLOW_OUTLINE -> BtnGraphite to BtnGraphiteTp
    }

    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(5.dp)

    // Resolve actual action accounting for shift-sensitive functions
    val resolvedAction = when {
        isShift && btn.action == "x²" -> "x³"
        isShift && btn.action == "√"  -> "cbrt("
        isShift && btn.action == "%"  -> "1/x"
        isShift && btn.action == "("  -> "("
        else -> btn.action.ifEmpty { btn.label }
    }

    Box(
        modifier = modifier
            .height(44.dp)
            .shadow(3.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(bgTop, bg))
            )
            .border(0.5.dp, Color.White.copy(alpha = 0.08f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.3f))
            ) { onAction(resolvedAction) },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Shift label (small yellow text above)
            if (btn.shiftLabel.isNotEmpty()) {
                Text(
                    text = btn.shiftLabel,
                    color = if (isShift) TextYellow else TextYellow.copy(alpha = 0.45f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 8.sp
                )
            }
            // Main label
            Text(
                text = btn.label,
                color = btn.textColor,
                fontSize = when (btn.label.length) {
                    1    -> 17.sp
                    2    -> 15.sp
                    3    -> 13.sp
                    4    -> 11.sp
                    else -> 10.sp
                },
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
