

# GetOmnibusBalancesResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**total** | **Integer** | The total number of addresses matching the request (respecting &#x60;search&#x60; and &#x60;excludeZeroBalances&#x60;, ignoring pagination). With &#x60;excludeZeroBalances&#x60;, only addresses whose available balance is above 0 are counted. Returned only on the first page. |  [optional] |
|**data** | [**List&lt;OmnibusAddressBalances&gt;**](OmnibusAddressBalances.md) | A page of per-address balances |  |
|**next** | **String** | The cursor for the next page. Absent on the last page. |  [optional] |



