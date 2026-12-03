

# CantonGenericCallDetails

Written for `GENERIC_CANTON_CALL` transactions. `callData` is the call input as submitted.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**version** | **Integer** | The shape of this block, stamped at creation. |  |
|**commandType** | **String** | The kind of the single command in the call, &#x60;CreateCommand&#x60; or &#x60;ExerciseCommand&#x60;. |  |
|**templateId** | **String** | The template the command targets. |  |
|**contractId** | **String** | The contract exercised. Set for &#x60;ExerciseCommand&#x60;. |  [optional] |
|**choice** | **String** | The choice exercised. Set for &#x60;ExerciseCommand&#x60;. |  [optional] |
|**commandId** | **String** | The Canton command id of the submission. Present when you sent a &#x60;commandId&#x60; in &#x60;payload.commands&#x60;. Optional. |  [optional] |
|**updateId** | **String** | The Canton update id of the ledger transaction that carried the call, for matching the call to ledger events. Optional: present once the call has completed and Fireblocks has recorded it. |  [optional] |
|**callData** | **Map&lt;String, Object&gt;** | The call input, the &#x60;JsCommands&#x60; the customer sent in &#x60;payload.commands&#x60;, as submitted. Free-form. |  |



