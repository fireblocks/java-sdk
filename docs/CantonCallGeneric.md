

# CantonCallGeneric

A generic Canton call. `payload.commands` is a Canton JSON Ledger API `JsCommands` object that Fireblocks signs and submits from the vault account's Canton party. Fireblocks does not interpret the template arguments, so any template and choice can be used. Top-level fields other than the four listed here are accepted (the schema does not forbid them) and dropped.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**type** | [**TypeEnum**](#TypeEnum) | Which call to make. &#x60;GENERIC_CANTON_CALL&#x60; takes a Canton &#x60;JsCommands&#x60; object in &#x60;payload.commands&#x60;. |  |
|**vaultAccountId** | **String** | The vault account whose Canton wallet makes this call. |  |
|**blockchainId** | [**BlockchainIdEnum**](#BlockchainIdEnum) | The blockchain the vault account&#39;s Canton party is connected to — &#x60;CANTON&#x60; or &#x60;CANTON_TEST&#x60;. |  |
|**payload** | [**CantonCallGenericPayload**](CantonCallGenericPayload.md) |  |  |



## Enum: TypeEnum

| Name | Value |
|---- | -----|
| GENERIC_CANTON_CALL | &quot;GENERIC_CANTON_CALL&quot; |



## Enum: BlockchainIdEnum

| Name | Value |
|---- | -----|
| CANTON | &quot;CANTON&quot; |
| CANTON_TEST | &quot;CANTON_TEST&quot; |



