

# OmnibusAddressBalances


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**address** | **String** | The deposit address |  |
|**index** | **Integer** | The index of the deposit address within the omnibus account |  |
|**description** | **String** | The caller-supplied label of the address. Absent when no label was set. |  [optional] |
|**lastDepositAt** | **Long** | The time of the last recorded deposit of the asset at the address, in epoch milliseconds. Returned only when &#x60;sortBy&#x60; or &#x60;excludeZeroBalances&#x60; is set, and absent when no deposit was recorded. |  [optional] |
|**assets** | [**List&lt;OmnibusAssetBalance&gt;**](OmnibusAssetBalance.md) | The balance of the requested asset at the address |  |



