

# PolicyReview


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**state** | [**StateEnum**](#StateEnum) | The state of the policy review. |  |
|**setReason** | **String** | The policy engine&#39;s reason when the bulk transfer was blocked without a rule; absent otherwise. |  [optional] |
|**reviewedBatches** | **Integer** | Number of batches reviewed so far. |  |
|**totalBatches** | **Integer** | Total number of batches to review. |  |



## Enum: StateEnum

| Name | Value |
|---- | -----|
| PENDING | &quot;PENDING&quot; |
| RUNNING | &quot;RUNNING&quot; |
| COMPLETED | &quot;COMPLETED&quot; |
| PARTIAL | &quot;PARTIAL&quot; |
| UNAVAILABLE | &quot;UNAVAILABLE&quot; |



