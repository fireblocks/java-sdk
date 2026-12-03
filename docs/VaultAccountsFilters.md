

# VaultAccountsFilters

Filter options for the `VAULT_ACCOUNTS` report type. All filters are optional and combine with AND; an omitted filter leaves the report unfiltered on that dimension.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**vaultAccountIds** | **List&lt;String&gt;** | Restrict to the listed vault account IDs. Max 1000 items. Pass a single ID as a one-element array. |  [optional] |
|**assets** | **List&lt;String&gt;** | Restrict to the listed asset IDs (exact match). Max 1000 items. Pass a single ID as a one-element array. |  [optional] |
|**accountNamePrefix** | **String** | Restrict to vault accounts whose name starts with this value (case-insensitive). Leading whitespace is ignored. |  [optional] |
|**accountNameSuffix** | **String** | Restrict to vault accounts whose name ends with this value (case-insensitive). Trailing whitespace is ignored. |  [optional] |
|**totalBalanceGte** | **String** | Minimum total balance, inclusive. A non-negative decimal string with up to 20 integer and 18 fractional digits. Rows with no balance are excluded when either balance bound is set. |  [optional] |
|**totalBalanceLte** | **String** | Maximum total balance, inclusive. A non-negative decimal string with up to 20 integer and 18 fractional digits. Rows with no balance are excluded when either balance bound is set. |  [optional] |
|**lastUpdatedAfter** | **OffsetDateTime** | Include rows whose balance was last updated at or after this instant (inclusive). ISO-8601 &#x60;YYYY-MM-DDTHH:mm:ss[.SSS]&#x60; with &#x60;Z&#x60; or a &#x60;±hh:mm&#x60; offset. Up to 9 fractional digits are accepted and truncated to milliseconds. Rows with no balance are excluded when either date bound is set. |  [optional] |
|**lastUpdatedBefore** | **OffsetDateTime** | Include rows whose balance was last updated strictly before this instant (exclusive). ISO-8601 &#x60;YYYY-MM-DDTHH:mm:ss[.SSS]&#x60; with &#x60;Z&#x60; or a &#x60;±hh:mm&#x60; offset. Up to 9 fractional digits are accepted and truncated to milliseconds. Rows with no balance are excluded when either date bound is set. |  [optional] |



