package com.example.ui.screens.estimation

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.CostEstimateFull
import com.example.domain.calc.NumberFormatter
import com.example.domain.estimation.CostCategoryType
import com.example.domain.estimation.DetailedEstimateSummary
import com.example.domain.estimation.IranMeasurementUnit
import com.example.domain.estimation.QuickEstimateOutput
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.ui.components.formatJalaliTimestamp
import com.example.ui.components.formatMoneyFromToman
import java.io.FileOutputStream
import java.io.OutputStream

object ReportExportUtils {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    fun buildReportLines(
        estimateFull: CostEstimateFull,
        summary: DetailedEstimateSummary?,
        quickOutput: QuickEstimateOutput?,
        currency: AppCurrency,
        language: AppLanguage
    ): List<Pair<String, Boolean>> {
        val est = estimateFull.estimate
        val isFa = language == AppLanguage.PERSIAN
        val lines = mutableListOf<Pair<String, Boolean>>()

        lines += (if (isFa) "گزارش برآورد هزینه ساخت - ساخت‌یار" else "SakhtYar Construction Cost Report") to true
        lines += "${est.title} (${est.province} - ${est.city})" to true
        lines += (if (isFa) "تاریخ به‌روزرسانی: ${formatJalaliTimestamp(est.updatedAtMillis, language)}"
        else "Updated: ${formatJalaliTimestamp(est.updatedAtMillis, language)}") to false
        lines += (if (isFa) "زیربنای کل: ${NumberFormatter.formatDecimal(est.totalBuiltArea)} مترمربع"
        else "Total Built Area: ${NumberFormatter.formatDecimal(est.totalBuiltArea)} m²") to false

        if (est.isIllustrative) {
            lines += (if (isFa) "توجه: برآورد نمایشی است و بدون نرخ تأییدشده بازار محاسبه شده است."
            else "Notice: Illustrative estimate without a verified user price profile.") to true
        } else if (est.priceProfileNameSnapshot.isNotBlank()) {
            val snapDate = est.priceProfileUpdatedAtSnapshot?.let { formatJalaliTimestamp(it, language) }.orEmpty()
            lines += (if (isFa) "پروفایل قیمت: ${est.priceProfileNameSnapshot} ($snapDate)"
            else "Price Profile: ${est.priceProfileNameSnapshot} ($snapDate)") to false
        }

        lines += "----------------------------------------" to false

        if (summary != null) {
            lines += (if (isFa) "جمع کل برآورد: ${formatMoneyFromToman(summary.grandTotal, currency, language)}"
            else "Grand Total: ${formatMoneyFromToman(summary.grandTotal, currency, language)}") to true
            summary.costPerSqm?.let { perSqm ->
                lines += (if (isFa) "هزینه هر مترمربع: ${formatMoneyFromToman(perSqm, currency, language)}"
                else "Cost per m²: ${formatMoneyFromToman(perSqm, currency, language)}") to false
            }
            lines += (if (isFa) "مصالح: ${formatMoneyFromToman(summary.totalMaterialCost, currency, language)}"
            else "Materials: ${formatMoneyFromToman(summary.totalMaterialCost, currency, language)}") to false
            lines += (if (isFa) "دستمزد: ${formatMoneyFromToman(summary.totalLaborCost, currency, language)}"
            else "Labor: ${formatMoneyFromToman(summary.totalLaborCost, currency, language)}") to false
            lines += (if (isFa) "ماشین‌آلات: ${formatMoneyFromToman(summary.totalEquipmentCost, currency, language)}"
            else "Equipment: ${formatMoneyFromToman(summary.totalEquipmentCost, currency, language)}") to false
            lines += (if (isFa) "هزینه‌های قانونی و بالاسری: ${formatMoneyFromToman(summary.administrativeAndIndirectCost, currency, language)}"
            else "Legal & Indirect: ${formatMoneyFromToman(summary.administrativeAndIndirectCost, currency, language)}") to false
            lines += (if (isFa) "ذخیره احتیاطی (${NumberFormatter.formatDecimal(summary.contingencyPercent)}%): ${formatMoneyFromToman(summary.contingencyAmount, currency, language)}"
            else "Contingency (${NumberFormatter.formatDecimal(summary.contingencyPercent)}%): ${formatMoneyFromToman(summary.contingencyAmount, currency, language)}") to false
            lines += "----------------------------------------" to false
            lines += (if (isFa) "تفکیک ۱۶ سرفصل:" else "16 Categories Breakdown:") to true

            summary.categoryBreakdowns.filter { it.categoryTotal > 0.0 || it.itemCount > 0 }.forEach { cat ->
                val catName = if (isFa) cat.category.titleFa else cat.category.titleEn
                lines += "${cat.category.order}. $catName: ${formatMoneyFromToman(cat.categoryTotal, currency, language)} (${NumberFormatter.formatDecimal(cat.percentageOfSubtotal)}%)" to false
            }
        } else if (quickOutput != null) {
            lines += (if (isFa) "جمع کل برآورد سریع: ${formatMoneyFromToman(quickOutput.totalEstimatedCostToman, currency, language)}"
            else "Total Quick Estimate: ${formatMoneyFromToman(quickOutput.totalEstimatedCostToman, currency, language)}") to true
            lines += (if (isFa) "هزینه هر مترمربع: ${formatMoneyFromToman(quickOutput.costPerSqmToman, currency, language)}"
            else "Cost per m²: ${formatMoneyFromToman(quickOutput.costPerSqmToman, currency, language)}") to false
            lines += (if (isFa) "سناریو کم / متوسط / بالا: ${formatMoneyFromToman(quickOutput.lowScenarioToman, currency, language)} / ${formatMoneyFromToman(quickOutput.mediumScenarioToman, currency, language)} / ${formatMoneyFromToman(quickOutput.highScenarioToman, currency, language)}"
            else "Scenarios Low/Med/High: ${formatMoneyFromToman(quickOutput.lowScenarioToman, currency, language)} / ${formatMoneyFromToman(quickOutput.mediumScenarioToman, currency, language)} / ${formatMoneyFromToman(quickOutput.highScenarioToman, currency, language)}") to false
            lines += "----------------------------------------" to false
            quickOutput.stageBreakdowns.forEach { st ->
                val name = if (isFa) st.titleFa else st.titleEn
                lines += "$name (${st.percent.toInt()}%): ${formatMoneyFromToman(st.amountToman, currency, language)}" to false
            }
        }

        return lines
    }

    fun generatePdfDocument(
        context: Context,
        estimateFull: CostEstimateFull,
        summary: DetailedEstimateSummary?,
        quickOutput: QuickEstimateOutput?,
        currency: AppCurrency,
        language: AppLanguage
    ): PdfDocument {
        val doc = PdfDocument()
        try {
            val fontTypeface = runCatching {
                ResourcesCompat.getFont(
                    context,
                    if (language == AppLanguage.PERSIAN) R.font.vazirmatn else R.font.plus_jakarta_sans
                )
            }.getOrNull() ?: Typeface.DEFAULT

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(fontTypeface, Typeface.BOLD)
                textSize = 13f
                color = AndroidColor.rgb(14, 71, 53)
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = fontTypeface
                textSize = 10.5f
                color = AndroidColor.rgb(28, 36, 32)
            }
            val headerBgPaint = Paint().apply {
                color = AndroidColor.rgb(14, 71, 53)
            }

            val lines = buildReportLines(estimateFull, summary, quickOutput, currency, language)
            val contentWidth = (PAGE_WIDTH - 2 * MARGIN).toInt()
            val direction = if (language == AppLanguage.PERSIAN) {
                TextDirectionHeuristics.RTL
            } else {
                TextDirectionHeuristics.LTR
            }

            var pageNum = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            var page = doc.startPage(pageInfo)
            var canvas = page.canvas
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 14f, headerBgPaint)
            var y = MARGIN

            lines.forEach { (text, isHeader) ->
                val paint = if (isHeader) titlePaint else bodyPaint
                val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setTextDirection(direction)
                    .setLineSpacing(2f, 1.15f)
                    .build()

                if (y + layout.height > PAGE_HEIGHT - MARGIN) {
                    doc.finishPage(page)
                    pageNum++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                    page = doc.startPage(pageInfo)
                    canvas = page.canvas
                    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 10f, headerBgPaint)
                    y = MARGIN
                }

                canvas.save()
                canvas.translate(MARGIN, y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + 6f
            }

            doc.finishPage(page)
            return doc
        } catch (t: Throwable) {
            runCatching { doc.close() }
            throw t
        }
    }

    fun writePdfToStream(
        context: Context,
        estimateFull: CostEstimateFull,
        summary: DetailedEstimateSummary?,
        quickOutput: QuickEstimateOutput?,
        currency: AppCurrency,
        language: AppLanguage,
        outputStream: OutputStream
    ) {
        val doc = generatePdfDocument(context, estimateFull, summary, quickOutput, currency, language)
        try {
            doc.writeTo(outputStream)
        } finally {
            doc.close()
        }
    }

    fun generateEstimateCsv(
        estimateFull: CostEstimateFull,
        summary: DetailedEstimateSummary?,
        currency: AppCurrency,
        language: AppLanguage
    ): String {
        val isFa = language == AppLanguage.PERSIAN
        val sb = StringBuilder()
        // UTF-8 BOM for proper Persian Excel rendering
        sb.append('\uFEFF')
        if (isFa) {
            sb.appendLine("سرفصل,نام ردیف,مقدار,واحد,هزینه مصالح,دستمزد,ماشین‌آلات,سایر هزینه‌ها,جمع ردیف,توضیحات")
        } else {
            sb.appendLine("Category,Item Name,Quantity,Unit,Material Cost,Labor Cost,Equipment Cost,Additional Cost,Line Total,Notes")
        }

        estimateFull.items.forEach { item ->
            val cat = CostCategoryType.fromId(item.categoryId)
            val unit = IranMeasurementUnit.fromId(item.unitId)
            val breakdown = summary?.itemBreakdowns?.get(item.id)
            val catName = if (isFa) cat.titleFa else cat.titleEn
            val unitName = if (isFa) unit.titleFa else unit.titleEn
            sb.appendLine(
                listOf(
                    escapeCsv(catName),
                    escapeCsv(item.itemName),
                    item.quantity.toString(),
                    escapeCsv(unitName),
                    (breakdown?.materialCost ?: 0.0).toLong().toString(),
                    (breakdown?.laborCost ?: 0.0).toLong().toString(),
                    (breakdown?.equipmentCost ?: 0.0).toLong().toString(),
                    (breakdown?.additionalCost ?: 0.0).toLong().toString(),
                    (breakdown?.itemTotal ?: 0.0).toLong().toString(),
                    escapeCsv(item.notes)
                ).joinToString(",")
            )
        }

        if (summary != null) {
            val totalLabel = if (isFa) "جمع کل (${currency.code})" else "Grand Total (${currency.code})"
            sb.appendLine("${escapeCsv(totalLabel)},,,,,,,,${summary.grandTotal.toLong()},")
        }

        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return "\"$clean\""
    }

    fun printReport(
        context: Context,
        estimateFull: CostEstimateFull,
        summary: DetailedEstimateSummary?,
        quickOutput: QuickEstimateOutput?,
        currency: AppCurrency,
        language: AppLanguage
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "SakhtYar_${estimateFull.estimate.title}"
        printManager.print(
            jobName,
            object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    if (cancellationSignal?.isCanceled == true || destination == null) {
                        callback.onWriteCancelled()
                        return
                    }
                    val doc = generatePdfDocument(context, estimateFull, summary, quickOutput, currency, language)
                    try {
                        FileOutputStream(destination.fileDescriptor).use { out ->
                            doc.writeTo(out)
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    } finally {
                        doc.close()
                    }
                }
            },
            null
        )
    }
}
