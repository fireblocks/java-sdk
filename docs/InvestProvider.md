

# InvestProvider


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **String** | Provider identifier. |  |
|**name** | **String** | Provider name. |  |
|**description** | **String** | Provider description. |  |
|**type** | **InvestProviderType** | Whether the provider is a primary or secondary market. |  |
|**logoUrl** | **String** | Link to the provider logo. |  |
|**iconUrl** | **String** | Link to the square icon for the provider. |  |
|**websiteUrl** | **String** | Provider website. |  |
|**onboardingUrl** | **String** | Where the investor starts onboarding with the provider. |  |
|**onboardingInstructions** | **String** | How to onboard with the provider. |  |
|**supportContact** | **String** | Provider support contact. |  |
|**legalName** | **String** | Registered name of the broker-dealer that executes the trade. |  |
|**legalAddress** | **String** | Registered address of that firm. |  |
|**legalCrdNumber** | **String** | Central Registration Depository number of that firm. |  |
|**legalSecNumber** | **String** | SEC file number of that firm. |  |
|**legalBrokerCheckUrl** | **String** | FINRA BrokerCheck page of that firm. |  |
|**requiredDocumentation** | **List&lt;String&gt;** | Documents the investor must supply. |  |
|**eligibleInvestorTypes** | **List&lt;String&gt;** | Investor types the provider accepts. |  |
|**eligibleJurisdictions** | **List&lt;String&gt;** | Jurisdictions the provider serves, as descriptive text. |  |
|**restrictedJurisdictions** | **List&lt;String&gt;** | Jurisdictions the provider does not serve, as descriptive text. |  |
|**customerStatus** | [**CustomerStatusEnum**](#CustomerStatusEnum) | Provider onboarding state of the workspace. Currently returns &#x60;NOT_STARTED&#x60;. |  |
|**productCount** | **Integer** | Number of products the provider issues. |  |
|**disclosures** | [**InvestProviderDisclosures**](InvestProviderDisclosures.md) | Regulatory disclosures for the provider. |  |



## Enum: CustomerStatusEnum

| Name | Value |
|---- | -----|
| NOT_STARTED | &quot;NOT_STARTED&quot; |
| IN_PROGRESS | &quot;IN_PROGRESS&quot; |
| ONBOARDED | &quot;ONBOARDED&quot; |



