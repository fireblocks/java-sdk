

# ActiveContractsRequest

Which vault account and blockchain to read, and the Canton filter to apply.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**vaultAccountId** | **String** | The vault account whose Canton wallet is read. |  |
|**blockchainId** | [**BlockchainIdEnum**](#BlockchainIdEnum) | The blockchain the vault account&#39;s Canton party is connected to. |  |
|**payload** | [**ActiveContractsRequestPayload**](ActiveContractsRequestPayload.md) |  |  |



## Enum: BlockchainIdEnum

| Name | Value |
|---- | -----|
| CANTON | &quot;CANTON&quot; |
| CANTON_TEST | &quot;CANTON_TEST&quot; |



