

# InvalidTransferRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **UUID** | The ID of the invalid transfer request. |  |
|**bulkTransferId** | **UUID** | The ID of the bulk transfer. |  |
|**sourceRowNumber** | **Integer** | For a JSON create request, the 1-based index in &#x60;rows&#x60;. |  |
|**destinationType** | **String** | Destination type as submitted; empty when the cell was empty, too long, or the row had the wrong column count. |  |
|**destination** | **String** | Destination as submitted; empty when the cell was empty, too long, or the row had the wrong column count. |  |
|**assetId** | **String** | Asset ID as submitted; empty when the cell was empty, too long, or the row had the wrong column count. |  |
|**amount** | **String** | Amount as submitted, not normalized; empty when the cell was empty, too long, or the row had the wrong column count. |  |
|**customerReference** | **String** | Customer reference as submitted; empty when the cell was empty, too long, contained disallowed characters, or the row had the wrong column count. |  |
|**validationError** | **String** | Message of the first validation issue recorded for this row; absent when no issue was kept for the row. |  [optional] |
|**version** | **Integer** | Optimistic-lock version of the row, incremented on each edit. Send it as &#x60;expectedVersion&#x60; on the next update or delete. |  |



