

# InvestProductPerformance

Latest net asset value and performance snapshot for a product.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**nav** | **String** | Net asset value per share, as a canonical decimal string. |  |
|**totalNav** | **String** | Total net asset value, shares outstanding multiplied by &#x60;nav&#x60;, as a canonical decimal string. |  |
|**sharesOutstanding** | **String** | Circulating shares outstanding, as a canonical decimal string. |  |
|**currentYield** | **BigDecimal** | Annualized current yield, as a percentage. Read it with &#x60;yieldBasis&#x60;. |  |
|**yieldBasis** | [**YieldBasisEnum**](#YieldBasisEnum) | How &#x60;currentYield&#x60; was measured. Null when &#x60;currentYield&#x60; is null. |  |
|**yieldAsOf** | **OffsetDateTime** | Date &#x60;currentYield&#x60; was measured on (ISO 8601), when the source reports one. |  |
|**expenseRatio** | [**InvestExpenseRatio**](InvestExpenseRatio.md) | Annual expense ratios. Null when neither is known. |  |
|**averageAnnualTotalReturns** | [**InvestAverageAnnualTotalReturns**](InvestAverageAnnualTotalReturns.md) | Standardized returns. Null when the provider publishes none. |  |
|**inceptionDate** | **LocalDate** | Date the fund launched, as YYYY-MM-DD. |  |
|**asOf** | **OffsetDateTime** | Time the snapshot is as of (ISO 8601). |  |



## Enum: YieldBasisEnum

| Name | Value |
|---- | -----|
| SEVEN_DAY_APY | &quot;SEVEN_DAY_APY&quot; |
| THIRTY_DAY_APY | &quot;THIRTY_DAY_APY&quot; |
| DISTRIBUTION_YIELD | &quot;DISTRIBUTION_YIELD&quot; |
| DAILY_ACCRUAL_ANNUALISED | &quot;DAILY_ACCRUAL_ANNUALISED&quot; |
| TARGET | &quot;TARGET&quot; |
| SYNTHETIC | &quot;SYNTHETIC&quot; |
| SEVEN_DAY_SEC_YIELD | &quot;SEVEN_DAY_SEC_YIELD&quot; |
| THIRTY_DAY_SEC_YIELD | &quot;THIRTY_DAY_SEC_YIELD&quot; |



