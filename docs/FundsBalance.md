

# FundsBalance


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**sourceId** | **String** | The ID of the source the balance belongs to. |  |
|**assetId** | **String** | The ID of the asset. |  |
|**available** | **String** | Available balance. All monetary strings use decimal asset units. Absent fee/total means unknown, not zero. |  |
|**requiredAmount** | **String** | Amount required by the transfer requests, excluding fees. |  |
|**requiredFee** | **String** | Fee required by the transfer requests; absent when unknown. |  [optional] |
|**missingAmount** | **String** | Shortfall of the transfer amount relative to the available balance. |  |
|**missingTotal** | **String** | Total shortfall including fees; absent when unknown. |  [optional] |



