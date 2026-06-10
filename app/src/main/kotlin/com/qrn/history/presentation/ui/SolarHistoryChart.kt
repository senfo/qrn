package com.qrn.history.presentation.ui

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.qrn.dashboard.domain.model.SolarReading

@Composable
fun SolarHistoryChart(
    readings: List<SolarReading>,
    onReadingSelected: (SolarReading) -> Unit,
    modifier: Modifier = Modifier,
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(readings) {
        if (readings.isNotEmpty()) {
            modelProducer.runTransaction {
                lineSeries { series(readings.map { it.sfi.toFloat() }) }
                lineSeries { series(readings.map { it.kIndex.toFloat() }) }
                lineSeries { series(readings.map { it.ssn.toFloat() }) }
            }
        }
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(),
            rememberLineCartesianLayer(),
            rememberLineCartesianLayer(),
        ),
        modelProducer = modelProducer,
        scrollState   = rememberVicoScrollState(),
        modifier      = modifier,
    )
}
