

# ListBulkTransferAssetsResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**data** | [**List&lt;BulkTransferAsset&gt;**](BulkTransferAsset.md) | The bulk transfer&#39;s assets, ordered by USD value descending, then by asset ID. Assets without a USD value come last. |  |
|**next** | **String** | Cursor of the next page. Absent on the last page. |  [optional] |
|**total** | **Integer** | Number of assets in the bulk transfer, across all pages. |  |



