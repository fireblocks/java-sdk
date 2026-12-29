

# BulkTransferListItem


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **UUID** | The ID of the bulk transfer. |  |
|**clientRequestId** | **String** | Client-supplied idempotency key for the request that created the bulk transfer. |  |
|**displayName** | **String** | Human-readable name of the bulk transfer. |  |
|**recoveryOfBulkTransferId** | **UUID** | The ID of the bulk transfer this one recovers; absent when it is not a recovery. |  [optional] |
|**phase** | [**PhaseEnum**](#PhaseEnum) | The lifecycle phase of the bulk transfer. |  |
|**status** | [**StatusEnum**](#StatusEnum) | The status of the bulk transfer. |  [optional] |
|**statusSince** | **OffsetDateTime** | When the bulk transfer entered its current status. |  [optional] |
|**transferRequestCounts** | [**TransferRequestCounts**](TransferRequestCounts.md) |  |  |
|**validationSummary** | [**BulkTransferValidationSummary**](BulkTransferValidationSummary.md) | Returned only when getting a single bulk transfer; null in list responses. |  [optional] |
|**batchCount** | **Integer** | Number of batches derived from the bulk transfer. |  |
|**createdAt** | **OffsetDateTime** | When the bulk transfer was created. |  |
|**updatedAt** | **OffsetDateTime** | When the bulk transfer was last updated. |  |
|**expiresAt** | **OffsetDateTime** | When the bulk transfer expires. |  |
|**terminatedAt** | **OffsetDateTime** | When the bulk transfer reached a terminal state; null until then. |  [optional] |
|**schemaVersion** | **String** | Version of the input layout declared when the bulk transfer was created. |  |
|**sourceType** | [**SourceTypeEnum**](#SourceTypeEnum) | The type of the source the transfers are funded from. |  |
|**sourceId** | **String** | The ID of the source the transfers are funded from. |  |
|**sourceName** | **String** | The name of the source the transfers are funded from. |  |
|**summaryStatus** | **BulkTransferListStatus** |  |  |
|**valuation** | [**UsdValuation**](UsdValuation.md) | USD valuation taken at simulation; null until the bulk transfer has been simulated. |  [optional] |
|**totalAmountUsd** | **String** | Total USD value of the valid transfer requests; absent when not priced. |  [optional] |
|**batchStatusSummary** | [**TransferRequestStatusSummary**](TransferRequestStatusSummary.md) | Batch counts by status. Returned only when getting a single bulk transfer; null in list responses. |  [optional] |
|**initiatorName** | **String** | The name of the user who initiated the bulk transfer; absent when it cannot be resolved. |  [optional] |
|**policyReview** | [**PolicyReview**](PolicyReview.md) | Null unless a policy rule blocked the bulk transfer. |  [optional] |
|**fundingFailure** | [**FundsAssessmentSummary**](FundsAssessmentSummary.md) |  |  [optional] |
|**simulation** | [**BulkTransferListSimulation**](BulkTransferListSimulation.md) |  |  [optional] |



## Enum: PhaseEnum

| Name | Value |
|---- | -----|
| VALIDATING | &quot;VALIDATING&quot; |
| AWAITING_POLICY | &quot;AWAITING_POLICY&quot; |
| AWAITING_BATCH_AUTHORIZATION | &quot;AWAITING_BATCH_AUTHORIZATION&quot; |
| READY_TO_DISPATCH | &quot;READY_TO_DISPATCH&quot; |
| DISPATCHING | &quot;DISPATCHING&quot; |
| MONITORING | &quot;MONITORING&quot; |
| CANCELING | &quot;CANCELING&quot; |
| TERMINAL | &quot;TERMINAL&quot; |
| DRAFT | &quot;DRAFT&quot; |
| UPLOADED | &quot;UPLOADED&quot; |



## Enum: StatusEnum

| Name | Value |
|---- | -----|
| COMPLETED | &quot;COMPLETED&quot; |
| PARTIALLY_COMPLETED | &quot;PARTIALLY_COMPLETED&quot; |
| VALIDATION_FAILED | &quot;VALIDATION_FAILED&quot; |
| POLICY_REJECTED | &quot;POLICY_REJECTED&quot; |
| AUTHORIZATION_FAILED | &quot;AUTHORIZATION_FAILED&quot; |
| CANCELED | &quot;CANCELED&quot; |
| FAILED | &quot;FAILED&quot; |
| VALIDATION_RETRYING | &quot;VALIDATION_RETRYING&quot; |
| VALIDATION_RETRY_PAUSED | &quot;VALIDATION_RETRY_PAUSED&quot; |
| POLICY_RETRYING | &quot;POLICY_RETRYING&quot; |
| POLICY_RETRY_PAUSED | &quot;POLICY_RETRY_PAUSED&quot; |
| AWAITING_CUSTOMER_APPROVAL | &quot;AWAITING_CUSTOMER_APPROVAL&quot; |
| AUTHORIZATION_RETRYING | &quot;AUTHORIZATION_RETRYING&quot; |
| AUTHORIZATION_RETRY_PAUSED | &quot;AUTHORIZATION_RETRY_PAUSED&quot; |
| DISPATCH_DISABLED | &quot;DISPATCH_DISABLED&quot; |
| DISPATCH_RETRYING | &quot;DISPATCH_RETRYING&quot; |
| CANCEL_REQUESTED | &quot;CANCEL_REQUESTED&quot; |
| RECONCILIATION_REQUIRED | &quot;RECONCILIATION_REQUIRED&quot; |
| DISPATCH_RETRY_PAUSED | &quot;DISPATCH_RETRY_PAUSED&quot; |
| BALANCE_CHECK_RETRYING | &quot;BALANCE_CHECK_RETRYING&quot; |
| VALIDATING | &quot;VALIDATING&quot; |
| SIMULATING | &quot;SIMULATING&quot; |



## Enum: SourceTypeEnum

| Name | Value |
|---- | -----|
| VAULT_ACCOUNT | &quot;VAULT_ACCOUNT&quot; |
| WALLET_POOL | &quot;WALLET_POOL&quot; |



