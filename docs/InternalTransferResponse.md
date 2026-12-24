

# InternalTransferResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**success** | **Boolean** | Indicates whether the transfer was successful |  |
|**id** | **String** | The transaction ID of the internal transfer |  [optional] |
|**status** | **Integer** | The internal transfer request status code. A value of &#x60;0&#x60; means the request succeeded, not that the transfer has completed. Only present for asynchronous internal transfers. |  [optional] |
|**systemMessages** | [**List&lt;SystemMessageInfo&gt;**](SystemMessageInfo.md) | System messages returned by the transaction manager about the health of the transfer being performed. Only present when the transfer was processed via the transaction manager flow. |  [optional] |



