

# InvestMinimumAmountRange

A minimum amount that can vary by chain.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**min** | **String** | Low end, in whole USD, as a canonical decimal string. |  |
|**max** | **String** | High end, as a canonical decimal string. Equal to &#x60;min&#x60; when the minimum is not a range. |  |
|**currency** | **String** | Currency of the amounts. Always USD today. |  |
|**isRange** | **Boolean** | True only when &#x60;min&#x60; and &#x60;max&#x60; differ, meaning the minimum varies by chain. |  |



