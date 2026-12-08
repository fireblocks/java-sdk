

# OnchainEvent


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **UUID** | Unique identifier for the event |  |
|**transactionHash** | **String** | Hash of the transaction that emitted this event |  |
|**contractAddress** | **String** | Address of the contract that emitted the event |  |
|**chainId** | **Long** | Chain ID of the blockchain |  |
|**baseAssetId** | **String** | The blockchain base asset identifier |  |
|**blockNumber** | **Long** | Block number containing this event |  |
|**logIndex** | **Integer** | Index of the log within the transaction |  |
|**data** | **String** | Raw (non-indexed) event data |  |
|**topics0** | **String** | First topic of the event log (typically the event signature hash) |  |
|**topics1** | **String** | Second topic of the event log |  |
|**topics2** | **String** | Third topic of the event log |  |
|**topics3** | **String** | Fourth topic of the event log |  |
|**eventName** | **String** | Decoded name of the event (e.g. \&quot;Transfer\&quot;, \&quot;Approval\&quot;), if recognized |  |
|**decodedLog** | [**DecodedLog**](DecodedLog.md) |  |  |
|**blockTimestamp** | **OffsetDateTime** | Timestamp when the block was mined |  |
|**createdAt** | **OffsetDateTime** | Timestamp when this record was created |  |



