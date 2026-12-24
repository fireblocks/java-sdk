

# InvestProduct


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **String** | Product identifier. |  |
|**issuingProviderId** | **String** | Provider that issues the token. |  |
|**name** | **String** | Product name. |  |
|**ticker** | **String** | Product ticker. |  |
|**assetClass** | **InvestAssetClass** | Asset class of the product. |  |
|**description** | **String** | Product description. |  |
|**issuerName** | **String** | Name of the issuer. |  |
|**tokenStandard** | **String** | Token standard of the security token. |  |
|**eligibilityRequirements** | **String** | Who may invest in the product. |  |
|**eligibleJurisdictions** | **List&lt;String&gt;** | ISO 3166-1 alpha-2 codes of the countries of incorporation that may see and trade the product. |  |
|**minimumInvestment** | **String** | Minimum investment, in whole USD, as a canonical decimal string. The low end where the minimum varies by chain. |  |
|**minimumInvestmentMax** | **String** | High end of the minimum investment, as a canonical decimal string. Null when the product has a single minimum. |  |
|**minimumInvestmentRange** | [**InvestMinimumAmountRange**](InvestMinimumAmountRange.md) | Minimum investment as a range. Null when the product publishes no minimum. |  |
|**minimumRedemption** | **String** | Minimum redemption, in whole USD, as a canonical decimal string. The low end where the minimum varies by chain. |  |
|**minimumRedemptionMax** | **String** | High end of the minimum redemption, as a canonical decimal string. Null when the product has a single minimum. |  |
|**minimumRedemptionRange** | [**InvestMinimumAmountRange**](InvestMinimumAmountRange.md) | Minimum redemption as a range. Null when the product publishes no minimum. |  |
|**feeStructure** | **String** | Description of the fees. |  |
|**subscriptionSettlement** | **String** | Subscription settlement, in the form &#x60;&lt;time&gt;: &lt;detail&gt;&#x60;. |  |
|**redemptionSettlement** | **String** | Redemption settlement, in the form &#x60;&lt;time&gt;: &lt;detail&gt;&#x60;. |  |
|**redemptionLiquidityNotes** | **String** | Notes on redemption liquidity. |  |
|**offeringDocumentsUrl** | **String** | Link to the offering documents. |  |
|**performancePageUrl** | **String** | Link to the issuer&#39;s performance page. Null when the issuer publishes none. |  |
|**currentYield** | **BigDecimal** | Catalogue yield, as an annualised percentage net of fees. Read it with &#x60;yieldBasis&#x60;. &#x60;performance.currentYield&#x60; is live and wins where both are present. |  |
|**yieldBasis** | [**YieldBasisEnum**](#YieldBasisEnum) | How &#x60;currentYield&#x60; was measured. Null when the product publishes no yield. |  |
|**yieldAsOf** | **OffsetDateTime** | When &#x60;currentYield&#x60; was observed (ISO 8601). |  |
|**totalAum** | **String** | Total assets under management, in USD, as a canonical decimal string. |  |
|**performance** | [**InvestProductPerformance**](InvestProductPerformance.md) | Latest performance snapshot. Null until the first snapshot, and always null for a product whose provider publishes none. |  |
|**customerEligible** | **Boolean** | True when &#x60;eligibilityState&#x60; is ELIGIBLE. |  |
|**tradingPairs** | [**List&lt;InvestTradingPair&gt;**](InvestTradingPair.md) | Routing combinations for the product, enabled and disabled. |  |
|**disclosures** | [**InvestProductDisclosures**](InvestProductDisclosures.md) | Regulatory disclosures. Null in the list response and for a product whose provider publishes none. |  |
|**eligibilityState** | **InvestEligibilityState** | Whether the workspace can hold the product. |  |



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



