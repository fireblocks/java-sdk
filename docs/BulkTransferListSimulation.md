

# BulkTransferListSimulation


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**simulationId** | **String** | The ID of the simulation. |  |
|**state** | [**StateEnum**](#StateEnum) | The state of the simulation. |  |
|**startedAt** | **OffsetDateTime** | When the simulation started. |  [optional] |
|**deadlineAt** | **OffsetDateTime** | Deadline by which the simulation must complete. |  [optional] |
|**completedAt** | **OffsetDateTime** | When the simulation completed; null while it is running. |  [optional] |
|**error** | [**ErrorEnum**](#ErrorEnum) | The error code when the simulation did not complete successfully; absent otherwise. |  [optional] |
|**balance** | [**FundsAssessmentSummary**](FundsAssessmentSummary.md) |  |  [optional] |



## Enum: StateEnum

| Name | Value |
|---- | -----|
| RUNNING | &quot;RUNNING&quot; |
| COMPLETED | &quot;COMPLETED&quot; |
| FAILED | &quot;FAILED&quot; |
| CANCELED | &quot;CANCELED&quot; |



## Enum: ErrorEnum

| Name | Value |
|---- | -----|
| TIMED_OUT | &quot;TIMED_OUT&quot; |
| CANCELED | &quot;CANCELED&quot; |
| NOT_ELIGIBLE | &quot;NOT_ELIGIBLE&quot; |
| INPUT_CHANGED | &quot;INPUT_CHANGED&quot; |



