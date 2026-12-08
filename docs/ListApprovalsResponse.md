

# ListApprovalsResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**data** | [**List&lt;ApprovalRequestItem&gt;**](ApprovalRequestItem.md) | The approval requests the authenticated user is eligible to act on. |  |
|**next** | **String** | Cursor for the next page of results. Pass it back as the &#x60;pageCursor&#x60; query param to fetch the next page. Empty or absent when this is the last page. |  [optional] |
|**prev** | **String** | Cursor for the previous page of results. Pass it back as the &#x60;pageCursor&#x60; query param to fetch the previous page. Empty or absent on the first page. |  [optional] |



