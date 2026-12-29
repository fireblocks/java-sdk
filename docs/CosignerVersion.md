

# CosignerVersion


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**cosignerId** | **UUID** | The unique identifier of the cosigner |  |
|**cosignerType** | [**CosignerTypeEnum**](#CosignerTypeEnum) | The type of the cosigner, or &#x60;null&#x60; if it is not known |  |
|**current** | [**CurrentCosignerVersion**](CurrentCosignerVersion.md) |  |  |
|**upgradeAvailable** | **Boolean** | Whether a newer version exists: &#x60;true&#x60;, &#x60;false&#x60; (the cosigner is up to date), or &#x60;null&#x60; when it cannot be told. It is &#x60;null&#x60;, never &#x60;false&#x60;, when the version the cosigner runs is not known, when no newest version is known for its type (or its type is not known), or when the two version names cannot be compared. |  |
|**latest** | [**LatestCosignerVersion**](LatestCosignerVersion.md) |  |  |



## Enum: CosignerTypeEnum

| Name | Value |
|---- | -----|
| SANDBOX | &quot;SANDBOX&quot; |
| SGX | &quot;SGX&quot; |
| GCP_CONFSPACE | &quot;GCP-CONFSPACE&quot; |
| AWS_NITRO | &quot;AWS-NITRO&quot; |
| PLAIN | &quot;PLAIN&quot; |



