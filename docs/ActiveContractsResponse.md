

# ActiveContractsResponse

The active contracts at the current ledger end. Not paged, and no ledger offset is returned.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**activeContracts** | [**List&lt;ActiveContractEntry&gt;**](ActiveContractEntry.md) | The active contracts that match the filter, at most 1000 and about 3 MiB in total. Empty when nothing matched. When more match, the request is a 400 instead: narrow the filter. |  |



