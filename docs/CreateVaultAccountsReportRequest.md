

# CreateVaultAccountsReportRequest

Request body for creating a new VAULT_ACCOUNTS report job. The report lists one row per vault account and asset, with the asset's total balance and when that balance was last updated.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**reportType** | [**ReportTypeEnum**](#ReportTypeEnum) | The type of report to generate. |  |
|**outputFormat** | **ReportOutputFormat** |  |  |
|**compress** | **Boolean** | Gzip the output file. Defaults to false. |  [optional] |
|**filters** | [**VaultAccountsFilters**](VaultAccountsFilters.md) |  |  [optional] |



## Enum: ReportTypeEnum

| Name | Value |
|---- | -----|
| VAULT_ACCOUNTS | &quot;VAULT_ACCOUNTS&quot; |



