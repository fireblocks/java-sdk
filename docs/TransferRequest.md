

# TransferRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **UUID** | The ID of the transfer request. |  |
|**bulkTransferId** | **UUID** | The ID of the bulk transfer that owns the transfer request. |  |
|**sourceRowNumber** | **Integer** | For a JSON create request, the 1-based index in &#x60;rows&#x60;. |  |
|**sourceType** | [**SourceTypeEnum**](#SourceTypeEnum) | The type of the source the transfer is funded from. |  |
|**sourceId** | **String** | The ID of the source the transfer is funded from. |  |
|**destinationType** | **DestinationType** |  |  |
|**destination** | **String** | The destination, interpreted according to &#x60;destinationType&#x60;. |  |
|**assetId** | **String** | The Fireblocks asset ID. |  |
|**amount** | **String** | Canonical decimal amount in asset units, as submitted or edited. |  |
|**executedAmount** | **String** | The amount sent to execution. |  |
|**customerReference** | **String** | Free-text reference for the transfer request; empty when none was set. |  |
|**state** | **TransferRequestState** |  |  |
|**batchId** | **UUID** | The ID of the batch the transfer request belongs to; absent until batched. |  [optional] |
|**childTransactionId** | **UUID** | The Fireblocks transaction ID that carries the transfer request; absent until dispatched. |  [optional] |
|**transactionHash** | **String** | The blockchain transaction hash; absent until known. |  [optional] |
|**reasonCode** | **String** | The reason the transfer request did not settle; absent unless a terminal result set it. |  [optional] |
|**stateChangedAt** | **OffsetDateTime** | When the transfer request reached a terminal result; null until then. |  [optional] |
|**transactionStatus** | **String** | Latest status of the carrying transaction; empty until the batch was accepted. |  |
|**transactionSubStatus** | **String** | Latest sub-status of the carrying transaction; empty when none. |  |
|**version** | **Integer** | The transfer request&#39;s version. Send it as &#x60;expectedVersion&#x60; on the next update. |  |
|**amountUsd** | **String** | Amount in USD at the simulation-time rate. Absent when the bulk transfer was not priced or the asset has no rate. |  [optional] |



## Enum: SourceTypeEnum

| Name | Value |
|---- | -----|
| VAULT_ACCOUNT | &quot;VAULT_ACCOUNT&quot; |
| WALLET_POOL | &quot;WALLET_POOL&quot; |



