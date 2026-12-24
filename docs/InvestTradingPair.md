

# InvestTradingPair

A routing combination under which a product can be bought or sold.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **UUID** | Trading pair identifier. |  |
|**providerId** | **String** | Provider that routes the pair. It can differ from the issuing provider. |  |
|**baseAssetId** | **String** | Fireblocks base asset id of the chain the pair settles on. |  |
|**purchaseType** | **InvestPurchaseType** | Primary issuance or a secondary venue. |  |
|**direction** | **InvestOrderSide** | BUY subscribes, SELL redeems. |  |
|**paymentAssetId** | **String** | Fireblocks asset id of the payment asset. |  |
|**tokenContractAddress** | **String** | On-chain address of the security token on &#x60;baseAssetId&#x60;. |  |
|**tokenAssetId** | **String** | Fireblocks asset id of the token in this environment. Null when it cannot be resolved. |  |
|**settlement** | **String** | Settlement time and detail, in the form &#x60;&lt;time&gt;: &lt;detail&gt;&#x60;. |  |
|**feeTransaction** | **BigDecimal** | Transaction fee, in basis points. |  |
|**feeAnnual** | **BigDecimal** | Annual fee, in basis points. |  |
|**enabled** | **Boolean** | False when the pair is shown but cannot take new orders. |  |



