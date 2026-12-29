

# TransferRequestRow


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**destinationType** | **String** | &#x60;VAULT_ACCOUNT&#x60; (destination is a vault account ID), &#x60;ONE_TIME_ADDRESS&#x60; (destination is a blockchain address) or &#x60;UNMANAGED_WALLET&#x60; (destination is an external wallet ID). |  |
|**destination** | **String** | The destination, interpreted according to &#x60;destinationType&#x60;. |  |
|**assetId** | **String** | The ID of the asset to transfer. |  |
|**amount** | **String** | Positive decimal amount in asset units, with no sign or exponent. |  |
|**customerReference** | **String** | Free-text reference for the transfer request. |  [optional] |



