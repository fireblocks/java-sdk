

# InvestPosition


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**id** | **String** | Position identifier. |  |
|**productId** | **String** | Product the position holds. |  |
|**providerId** | **String** | Provider that issues the product. |  |
|**productName** | **String** | Product name. |  |
|**ticker** | **String** | Product ticker. |  |
|**vaultAccountId** | **String** | Vault account that holds the position. |  |
|**vaultAccountName** | **String** | Name of the vault account when the position was created. |  |
|**blockchain** | **String** | Blockchain the position is held on. |  |
|**tokenBalance** | **String** | Balance attributed to this position from its recorded orders and transfers, as a canonical decimal string. It can be less than the on-chain balance. |  |
|**unreconciledQty** | **String** | Signed units observed on chain and not yet attributed. They are not in &#x60;tokenBalance&#x60;. A canonical decimal string. |  |
|**unreconciledCount** | **Integer** | Number of observed transfers behind &#x60;unreconciledQty&#x60;. |  |
|**observedBalance** | **String** | On-chain balance read by the last holdings scan, as a canonical decimal string. Null until the first scan. |  |
|**observedAtBlock** | **Long** | Block number at which the balance was read. Null until the first scan. |  |
|**observedAt** | **OffsetDateTime** | When the balance was read (ISO 8601). Null until the first scan. |  |
|**currentValue** | **String** | &#x60;tokenBalance&#x60; multiplied by the latest net asset value per share, as a canonical decimal string. Null when no snapshot values the product. |  |
|**totalCostBasis** | **String** | Cost basis of the units currently held, as a canonical decimal string. |  |
|**costBasisMethod** | **InvestCostBasisMethod** | Method that produced the cost basis, realized profit and total return. Indicative, not tax advice. |  |
|**unmatchedDisposalQty** | **String** | Units disposed of that no acquisition could be matched to, as a canonical decimal string. |  |
|**realizedPnl** | **String** | Profit or loss from settled sales, as a canonical decimal string. Excludes yield. |  |
|**yieldEarned** | **String** | Cumulative value of yield distributions received, at the net asset value on arrival, as a canonical decimal string. |  |
|**totalReturn** | **BigDecimal** | &#x60;realizedPnl&#x60; plus &#x60;yieldEarned&#x60; plus the unrealised gain. Null when &#x60;currentValue&#x60; is null. |  |
|**acquisitionDate** | **LocalDate** | Calendar date of the earliest fund-token inflow. If none, the position creation date or, for a historical read, the requested date if earlier. |  |
|**lastYieldDate** | **LocalDate** | Calendar date of the last yield distribution. If none, the position creation date or, for a historical read, the requested date if earlier. |  |
|**lastActivityAt** | **OffsetDateTime** | Latest order or yield distribution of the position (ISO 8601). |  |
|**status** | **InvestPositionStatus** | Status of the position. |  |
|**orders** | [**List&lt;InvestPositionOrderSummary&gt;**](InvestPositionOrderSummary.md) | Orders of the position, oldest first. Use &#x60;latestOrder&#x60; for the most recent order. |  |
|**latestOrder** | [**InvestPositionLatestOrder**](InvestPositionLatestOrder.md) | The newest order for this position, or null when the position has no orders. |  |
|**pendingSecurityTokenAmount** | **String** | Fund tokens still to arrive from BUY orders in flight, as a canonical decimal string. |  |
|**pendingPaymentTokenAmount** | **String** | Cash still to arrive from SELL orders in flight, as a canonical decimal string. |  |



