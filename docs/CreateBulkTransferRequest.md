

# CreateBulkTransferRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**clientRequestId** | **String** | Idempotency key for the bulk transfer, scoped to the workspace. |  |
|**displayName** | **String** | Human-readable name of the bulk transfer. |  |
|**schemaVersion** | **String** | Version of the row format. Only &#x60;1&#x60; is supported. |  |
|**sourceType** | [**SourceTypeEnum**](#SourceTypeEnum) | The type of the source the transfers are sent from. |  |
|**sourceId** | **String** | The ID of the vault account or wallet pool the transfers are sent from. |  |
|**recoveryOfBulkTransferId** | **UUID** | The ID of the bulk transfer this one recovers. |  [optional] |
|**rows** | [**List&lt;TransferRequestRow&gt;**](TransferRequestRow.md) | The transfer requests, one per row. The row number is the index plus one. |  |



## Enum: SourceTypeEnum

| Name | Value |
|---- | -----|
| VAULT_ACCOUNT | &quot;VAULT_ACCOUNT&quot; |
| WALLET_POOL | &quot;WALLET_POOL&quot; |



