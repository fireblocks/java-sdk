

# FundsAssessment


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**status** | **FundsAssessmentStatus** |  |  |
|**checkedAt** | **OffsetDateTime** | When the funds were checked. |  [optional] |
|**balances** | [**List&lt;FundsBalance&gt;**](FundsBalance.md) | Per-source, per-asset balance results. |  |
|**feeChecks** | [**List&lt;FundsFeeCheck&gt;**](FundsFeeCheck.md) | Per-source, per-asset fee check results. |  |
|**issues** | [**List&lt;FundsIssue&gt;**](FundsIssue.md) | Issues found while assessing funds. |  |
|**blockedTransferRequestCount** | **Integer** | Number of transfer requests blocked by the funds assessment. |  [optional] |



