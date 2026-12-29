

# BulkTransferBatch


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**batchId** | **UUID** | The ID of the batch. |  |
|**childTransactionId** | **UUID** | The Fireblocks transaction ID of the batch; absent until the transaction is created. |  [optional] |
|**assetId** | **String** | The Fireblocks asset ID. |  |
|**amount** | **String** | Sum of the batch&#39;s transfer request amounts, in asset units. |  |
|**transferRequestCount** | **Integer** | Number of transfer requests in the batch. |  |
|**state** | **TransferRequestState** |  |  |



