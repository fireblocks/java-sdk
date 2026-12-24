

# InvestPositionOrderSummary


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **String** | Order identifier. |  |
|**side** | **InvestOrderSide** | BUY subscribes, SELL redeems. |  |
|**status** | **String** | Order status as reported by the provider. The values differ by provider, so they are not a fixed set. Use &#x60;securitiesStatus&#x60; for the normalized lifecycle status. |  |
|**securitiesStatus** | **InvestSecuritiesStatus** | Order lifecycle status across providers. |  |
|**paymentTokenAmount** | **String** | Payment asset amount, as a decimal string. |  |
|**securityTokenAmount** | **String** | Security token amount, as a decimal string. |  |
|**createdAt** | **OffsetDateTime** | When the order was created (ISO 8601). |  |
|**failureReason** | **String** | Why the order failed. Set only while the order is failed. |  |
|**failureMessage** | **String** | Human-readable detail behind &#x60;failureReason&#x60;. |  |
|**executionSteps** | [**List&lt;InvestOrderExecutionStep&gt;**](InvestOrderExecutionStep.md) | The payment and delivery legs of the order, in chronological order. |  |



