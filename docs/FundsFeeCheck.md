

# FundsFeeCheck


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**sourceId** | **String** | The ID of the source the fee check applies to. |  |
|**assetId** | **String** | The ID of the asset. |  |
|**status** | [**StatusEnum**](#StatusEnum) | Result of the fee check. |  |
|**reason** | **String** | Explanation for the fee check status. |  |



## Enum: StatusEnum

| Name | Value |
|---- | -----|
| SKIPPED | &quot;SKIPPED&quot; |
| UNSUPPORTED | &quot;UNSUPPORTED&quot; |
| UNAVAILABLE | &quot;UNAVAILABLE&quot; |
| CHECKED | &quot;CHECKED&quot; |



