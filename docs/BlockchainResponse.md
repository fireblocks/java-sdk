

# BlockchainResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **String** | The ID of the blockchain |  |
|**legacyId** | **String** | The old blockchain ID representation of the blockchain |  |
|**displayName** | **String** | The name of the blockchain |  |
|**nativeAssetId** | **String** | Native asset ID of this blockchain |  |
|**onchain** | [**BlockchainOnchain**](BlockchainOnchain.md) |  |  |
|**metadata** | [**BlockchainMetadata**](BlockchainMetadata.md) |  |  |
|**slaLevel** | [**SlaLevelEnum**](#SlaLevelEnum) | The blockchain&#39;s SLA level (Standard SLA / Basic SLA). Returned only for workspaces where the Blockchain SLA feature is enabled; otherwise the field is omitted. Testnet blockchains are always BASIC. See [Blockchain SLA](https://support.fireblocks.io/hc/en-us/articles/15948217169436-Blockchains-SLA). |  [optional] |



## Enum: SlaLevelEnum

| Name | Value |
|---- | -----|
| BASIC | &quot;BASIC&quot; |
| STANDARD | &quot;STANDARD&quot; |



