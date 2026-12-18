package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.calc.NumberFormatter
import com.example.domain.estimation.CurrencyConverter
import com.example.domain.estimation.IranLocationData
import com.example.domain.estimation.PersianCalendarUtils
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.LocalStrings
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmGoldSoft

fun formatMoneyFromToman(
    amountToman: Double,
    currency: AppCurrency,
    language: AppLanguage
): String {
    val converted = CurrencyConverter.convertFromToman(amountToman, currency)
    val symbol = if (language == AppLanguage.PERSIAN) currency.symbolFa else currency.symbolEn
    return "${NumberFormatter.formatCurrency(converted)} $symbol"
}

fun formatJalaliTimestamp(millis: Long, language: AppLanguage): String {
    val useFaDigits = language == AppLanguage.PERSIAN
    return PersianCalendarUtils.fromMillis(millis).formatNumeric(usePersianDigits = useFaDigits)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProvinceCityPicker(
    selectedProvinceFa: String,
    selectedCityFa: String,
    language: AppLanguage,
    onProvinceCitySelected: (provinceFa: String, cityFa: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val provinces = IranLocationData.provinces
    val currentProvince = provinces.firstOrNull { it.nameFa == selectedProvinceFa } ?: provinces.first()
    val cities = currentProvince.cities
    val currentCity = cities.firstOrNull { it.nameFa == selectedCityFa } ?: cities.first()

    var provinceExpanded by remember { mutableStateOf(false) }
    var cityExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ExposedDropdownMenuBox(
            expanded = provinceExpanded,
            onExpandedChange = { provinceExpanded = !provinceExpanded },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = if (language == AppLanguage.PERSIAN) currentProvince.nameFa else currentProvince.nameEn,
                onValueChange = {},
                readOnly = true,
                label = { Text(strings.est.provinceLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = provinceExpanded) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("province_dropdown")
            )
            ExposedDropdownMenu(
                expanded = provinceExpanded,
                onDismissRequest = { provinceExpanded = false }
            ) {
                provinces.forEach { province ->
                    DropdownMenuItem(
                        text = {
                            Text(if (language == AppLanguage.PERSIAN) province.nameFa else province.nameEn)
                        },
                        onClick = {
                            provinceExpanded = false
                            val firstCity = province.cities.first().nameFa
                            onProvinceCitySelected(province.nameFa, firstCity)
                        }
                    )
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = cityExpanded,
            onExpandedChange = { cityExpanded = !cityExpanded },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = if (language == AppLanguage.PERSIAN) currentCity.nameFa else currentCity.nameEn,
                onValueChange = {},
                readOnly = true,
                label = { Text(strings.est.cityLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cityExpanded) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("city_dropdown")
            )
            ExposedDropdownMenu(
                expanded = cityExpanded,
                onDismissRequest = { cityExpanded = false }
            ) {
                cities.forEach { city ->
                    DropdownMenuItem(
                        text = {
                            Text(if (language == AppLanguage.PERSIAN) city.nameFa else city.nameEn)
                        },
                        onClick = {
                            cityExpanded = false
                            onProvinceCitySelected(currentProvince.nameFa, city.nameFa)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun IllustrativeWarningBanner(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = WarmGoldSoft,
        border = BorderStroke(1.dp, WarmGold),
        modifier = modifier
            .fillMaxWidth()
            .testTag("illustrative_warning_banner")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = title,
                tint = ForestGreen,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C2420)
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF2D3833)
                )
            }
        }
    }
}

@Composable
fun SampleProfileBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}
