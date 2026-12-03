

# ActiveContractCreatedEvent

The event that created the contract.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**contractId** | **String** | The Canton contract id. |  |
|**templateId** | **String** | The template of the contract, in package-id form as the ledger reports it. |  |
|**packageName** | **String** | The package name of the template. |  |
|**createArgument** | **Map&lt;String, Object&gt;** | Free-form contract create arguments. The shape depends on the template. |  |
|**signatories** | **List&lt;String&gt;** | The signatory parties of the contract. |  |
|**observers** | **List&lt;String&gt;** | The observer parties of the contract. |  |
|**witnessParties** | **List&lt;String&gt;** | The parties that see the contract. |  |
|**createdAt** | **String** | When the contract was created. |  |
|**createdEventBlob** | **String** | Base64 blob for disclosing the contract. Only present when &#x60;includeCreatedEventBlob&#x60; is true on the matching filter. |  [optional] |
|**interfaceViews** | **List&lt;Map&lt;String, Object&gt;&gt;** | Interface views. Only present for an &#x60;InterfaceFilter&#x60; with &#x60;includeInterfaceView&#x60;. |  [optional] |



