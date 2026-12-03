

# UtxoBoostTransactionRequest

Exactly one of feeLevel or feePerByte is required.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**feeLevel** | [**FeeLevelEnum**](#FeeLevelEnum) | The fee level to target for the accelerated chain. |  [optional] |
|**feePerByte** | **String** | The target fee rate in satoshi per vbyte, for the whole unconfirmed chain rather than for the child alone. The child&#39;s own rate is derived from this and will be considerably higher. |  [optional] |
|**maxFee** | **String** | Ceiling on the total boost fee, in satoshi (a positive whole number). A boost pays for the target transaction and every unconfirmed transaction it depends on, which is not visible to the caller, so this bounds the cost. Recommended. A refused boost returns the fee it would have needed in &#x60;requiredFee&#x60;, also in satoshi, so the request can be repeated with that value. |  [optional] |



## Enum: FeeLevelEnum

| Name | Value |
|---- | -----|
| LOW | &quot;LOW&quot; |
| MEDIUM | &quot;MEDIUM&quot; |
| HIGH | &quot;HIGH&quot; |



