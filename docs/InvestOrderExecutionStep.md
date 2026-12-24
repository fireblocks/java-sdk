

# InvestOrderExecutionStep

One leg of an order.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**type** | **String** | The asset the leg moves, never the direction. PAYMENT is the cash leg, DELIVERY the security leg, ATOMIC a swap that moves both, TRANSFER a payment sent as a Fireblocks transfer, and RETURN a leg the provider sent back unprocessed. |  |
|**status** | **String** | Status of the leg. WAITING means the leg was not observed yet. |  |
|**fee** | [**InvestFee**](InvestFee.md) | Fee charged on the leg. |  [optional] |
|**txId** | **String** | Fireblocks transaction id of the leg. |  [optional] |
|**txHash** | **String** | Blockchain transaction hash of the leg. |  [optional] |
|**error** | **String** | Bucketed reason the leg failed. The specific reason is on the order. |  [optional] |
|**signerAddress** | **String** | Address of the account that signed the leg, the investor&#39;s vault address. |  [optional] |
|**blockNumber** | **Long** | Block the leg landed in. |  [optional] |
|**completedAt** | **OffsetDateTime** | When the leg reached its final state (ISO 8601). |  [optional] |



