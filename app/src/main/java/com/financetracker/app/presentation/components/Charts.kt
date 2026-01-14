package com.financetracker.app.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.financetracker.app.presentation.viewmodel.CategoryData
import com.financetracker.app.presentation.viewmodel.MonthlyData
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PieChart(
    data: List<CategoryData>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No data available",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Pie chart
        Canvas(
            modifier = Modifier
                .size(200.dp)
                .weight(1f)
        ) {
            val radius = size.minDimension / 2
            val center = Offset(size.width / 2, size.height / 2)
            var currentAngle = -90f
            
            data.forEach { category ->
                val sweepAngle = (category.percentage / 100f) * 360f
                
                drawArc(
                    color = Color(category.color),
                    startAngle = currentAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2)
                )
                
                currentAngle += sweepAngle
            }
            
            // Draw white circle in center for donut effect
            drawCircle(
                color = Color.White,
                radius = radius * 0.5f,
                center = center
            )
        }
        
        // Legend
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            data.take(6).forEach { category ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(12.dp)) {
                        drawCircle(color = Color(category.color))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = category.category,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${category.percentage.toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BarChart(
    data: List<MonthlyData>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No data available",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    
    val maxValue = data.maxOfOrNull { maxOf(it.income, it.expense) } ?: 0.0
    val incomeColor = Color(0xFF4CAF50)
    val expenseColor = Color(0xFFF44336)
    
    Column(modifier = modifier) {
        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(12.dp)) {
                drawCircle(color = incomeColor)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Income",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.width(16.dp))
            Canvas(modifier = Modifier.size(12.dp)) {
                drawCircle(color = expenseColor)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Expense",
                style = MaterialTheme.typography.bodySmall
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Bar chart
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val barWidth = size.width / (data.size * 2.5f)
            val chartHeight = size.height - 30.dp.toPx()
            val spacing = barWidth * 0.5f
            
            data.forEachIndexed { index, monthData ->
                val x = index * (barWidth * 2 + spacing) + spacing
                
                // Income bar
                val incomeHeight = if (maxValue > 0) {
                    (monthData.income / maxValue * chartHeight).toFloat()
                } else 0f
                
                drawRect(
                    color = incomeColor,
                    topLeft = Offset(x, chartHeight - incomeHeight),
                    size = Size(barWidth, incomeHeight)
                )
                
                // Expense bar
                val expenseHeight = if (maxValue > 0) {
                    (monthData.expense / maxValue * chartHeight).toFloat()
                } else 0f
                
                drawRect(
                    color = expenseColor,
                    topLeft = Offset(x + barWidth, chartHeight - expenseHeight),
                    size = Size(barWidth, expenseHeight)
                )
            }
        }
        
        // Month labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            data.forEach { monthData ->
                Text(
                    text = monthData.month,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CategoryList(
    data: List<CategoryData>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        data.forEach { category ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        drawCircle(color = Color(category.color))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = category.category,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${category.percentage.toInt()}% of spending",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "$currencySymbol%.2f".format(category.amount),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
