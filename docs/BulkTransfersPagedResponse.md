

# BulkTransfersPagedResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**data** | [**List&lt;BulkTransferListItem&gt;**](BulkTransferListItem.md) | The page of bulk transfers. |  |
|**next** | **String** | Cursor to the next page; absent on the last page. Replay it with the same filters and sort it was issued with. |  [optional] |
|**total** | **Integer** | The number of bulk transfers matching the filters. Computed once on the first page and carried in the cursor so subsequent pages return the same total without recounting. |  |



