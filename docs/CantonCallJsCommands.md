

# CantonCallJsCommands

The Canton JSON Ledger API `JsCommands` object (Canton 3.6), with `actAs` and `commandId` optional. Send `Numeric` and `Int64` values as JSON strings, not numbers. Fireblocks sets `userId`, `synchronizerId`, `submissionId` and the deduplication period itself; sending any of them is a 400. These fields are sent on to the ledger: `disclosedContracts`, `packageIdSelectionPreference`, `prefetchContractKeys`, `tapsMaxPasses`, `minLedgerTimeAbs` and `minLedgerTimeRel`. `workflowId` is not supported: a non-empty value is a 400, because externally signed commands have no workflow id in the Canton Ledger API (absent, `null` or `\"\"` means not set). Other `JsCommands` fields, such as `transactionFormat`, are accepted and not sent to the ledger.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**commands** | [**List&lt;CantonCallJsCommandsCommandsInner&gt;**](CantonCallJsCommandsCommandsInner.md) | Exactly one command, &#x60;CreateCommand&#x60; or &#x60;ExerciseCommand&#x60;. The array matches Canton&#39;s &#x60;JsCommands&#x60;, but Fireblocks submits through Canton&#39;s interactive submission (external signing), which supports a single command per transaction. More than one is a 400. &#x60;CreateAndExerciseCommand&#x60; and &#x60;ExerciseByKeyCommand&#x60; are not available. |  |
|**commandId** | **String** | Your identifier for the command, a Canton &#x60;LedgerString&#x60;. Optional; Fireblocks generates one when it is absent. |  [optional] |
|**actAs** | **List&lt;String&gt;** | Optional. When present it must be exactly the Canton party of the vault account that signs the call. When absent the vault account&#39;s party is used. |  [optional] |
|**readAs** | **List&lt;String&gt;** | Optional. Absent, empty, or only the vault account&#39;s Canton party. |  [optional] |



