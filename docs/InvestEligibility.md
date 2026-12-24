

# InvestEligibility


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **String** | Eligibility verdict identifier. |  |
|**providerId** | **String** | Provider the verdict is for. |  |
|**productId** | **String** | Product the verdict is for. |  |
|**granularity** | **InvestEligibilityGranularity** | WORKSPACE: one verdict for the workspace. VAULT: one verdict per vault account and chain. |  |
|**vaultAccountId** | **String** | Vault account the verdict is for. Null for a workspace verdict. |  |
|**vaultAddress** | **String** | On-chain address of the vault that was checked. |  |
|**baseAssetId** | **String** | Fireblocks base asset id of the chain the verdict was checked on. |  |
|**isEligible** | **Boolean** | True when the vault or workspace can hold the product. |  |
|**source** | **InvestEligibilitySource** | Where the verdict came from. |  |
|**reason** | **String** | Why the verdict is what it is, when there is a reason to give. |  |
|**lastCheckedAt** | **OffsetDateTime** | When the verdict was last checked (ISO 8601). |  |
|**onboardingRequestedAt** | **OffsetDateTime** | When onboarding was first requested while not yet eligible (ISO 8601). |  |



