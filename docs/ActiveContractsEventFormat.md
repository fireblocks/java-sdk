

# ActiveContractsEventFormat

Canton's `eventFormat`. `filtersForAnyParty` and `verbose` are not supported. `filtersByParty` must hold exactly one key.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**filtersByParty** | [**Map&lt;String, ActiveContractsPartyFilter&gt;**](ActiveContractsPartyFilter.md) | Filters keyed by Canton party id. Exactly one key, and it must be the vault account&#39;s own Canton party, which is the party of the vault&#39;s Canton deposit address. |  |



