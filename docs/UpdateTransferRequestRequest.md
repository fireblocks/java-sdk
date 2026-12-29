

# UpdateTransferRequestRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**bulkTransferId** | **UUID** | The ID of the bulk transfer that owns the transfer request. Optional; when sent, it must match. |  [optional] |
|**expectedVersion** | **Integer** | The transfer request&#39;s current version. The update fails if it has changed. |  |
|**destinationType** | [**DestinationTypeEnum**](#DestinationTypeEnum) | The new destination type. |  [optional] |
|**destination** | **String** | The new destination, interpreted according to &#x60;destinationType&#x60;. |  [optional] |
|**assetId** | **String** | The new asset ID. |  [optional] |
|**amount** | **String** | The new amount, a positive decimal in asset units with no sign or exponent. |  [optional] |



## Enum: DestinationTypeEnum

| Name | Value |
|---- | -----|
| VAULT_ACCOUNT | &quot;VAULT_ACCOUNT&quot; |
| ONE_TIME_ADDRESS | &quot;ONE_TIME_ADDRESS&quot; |
| UNMANAGED_WALLET | &quot;UNMANAGED_WALLET&quot; |



