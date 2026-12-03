

# UtxoBoostTransactionResponse

The outcome of a boost. Returned with 200 when the boost was created and with 400 when it was refused; boostStatus says which, and a refusal carries the figures needed to retry.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**boostStatus** | [**BoostStatusEnum**](#BoostStatusEnum) | UTXO_BOOST_STATUS_SUCCESS when the child transaction was created; any other value is a refusal. UTXO_BOOST_STATUS_FEE_EXCEEDS_MAX_FEE: the fee would be above the maxFee you sent. UTXO_BOOST_STATUS_FEE_RATE_EXCEEDS_CAP: the child&#39;s own fee rate would be above the limit the network node accepts. UTXO_BOOST_STATUS_FEE_EXCEEDS_SYSTEM_CAP: the total fee would be above the maximum Fireblocks allows for one boost, whatever maxFee says. UTXO_BOOST_STATUS_FAILED: any other refusal, including the child transfer itself being refused (balance, policy, address, with the reason in transferStatus) and internal problems that give you nothing to act on. UTXO_BOOST_STATUS_CHAIN_TOO_LONG can be retried, with a new Idempotency-Key, once some of the chain confirms. |  |
|**transferStatus** | **String** | The transfer status of the child transaction, with the same values POST /transactions uses, e.g. SUCCESS. |  [optional] |
|**txId** | **String** | The ID of the new child transaction that carries the fee when one was created; otherwise the transaction that was asked about. |  |
|**txStatus** | **String** | The status of the child transaction when one was created. |  [optional] |
|**actualBoostedTxId** | **String** | The transaction the child was actually attached to. A child can only attach at the end of a chain, so if the target already had unconfirmed descendants this is the last of them, and the boost pays for all of them. |  [optional] |
|**errorDescription** | **String** | Why the boost was refused. |  [optional] |
|**requiredFee** | **String** | The fee the boost would have needed, in satoshi. Set when maxFee was too low, so the request can be repeated with that value. Also set when the maximum we allow, or the vault&#39;s funds, were the limit; raising maxFee does not help then. |  [optional] |
|**currentFeeRate** | **String** | What the unconfirmed chain already pays, in satoshi per vbyte. Set when the requested rate did not exceed it. |  [optional] |



## Enum: BoostStatusEnum

| Name | Value |
|---- | -----|
| UTXO_BOOST_STATUS_SUCCESS | &quot;UTXO_BOOST_STATUS_SUCCESS&quot; |
| UTXO_BOOST_STATUS_NO_CHANGE_OUTPUT | &quot;UTXO_BOOST_STATUS_NO_CHANGE_OUTPUT&quot; |
| UTXO_BOOST_STATUS_INSUFFICIENT_FUNDS | &quot;UTXO_BOOST_STATUS_INSUFFICIENT_FUNDS&quot; |
| UTXO_BOOST_STATUS_TARGET_NOT_ABOVE_CURRENT_RATE | &quot;UTXO_BOOST_STATUS_TARGET_NOT_ABOVE_CURRENT_RATE&quot; |
| UTXO_BOOST_STATUS_FEE_EXCEEDS_MAX_FEE | &quot;UTXO_BOOST_STATUS_FEE_EXCEEDS_MAX_FEE&quot; |
| UTXO_BOOST_STATUS_FEE_RATE_EXCEEDS_CAP | &quot;UTXO_BOOST_STATUS_FEE_RATE_EXCEEDS_CAP&quot; |
| UTXO_BOOST_STATUS_FEE_EXCEEDS_SYSTEM_CAP | &quot;UTXO_BOOST_STATUS_FEE_EXCEEDS_SYSTEM_CAP&quot; |
| UTXO_BOOST_STATUS_CHAIN_NOT_IN_MEMPOOL | &quot;UTXO_BOOST_STATUS_CHAIN_NOT_IN_MEMPOOL&quot; |
| UTXO_BOOST_STATUS_UNSUPPORTED_ASSET | &quot;UTXO_BOOST_STATUS_UNSUPPORTED_ASSET&quot; |
| UTXO_BOOST_STATUS_TRANSACTION_NOT_BROADCAST | &quot;UTXO_BOOST_STATUS_TRANSACTION_NOT_BROADCAST&quot; |
| UTXO_BOOST_STATUS_CHANGE_ALREADY_SPENT | &quot;UTXO_BOOST_STATUS_CHANGE_ALREADY_SPENT&quot; |
| UTXO_BOOST_STATUS_CHAIN_TOO_LONG | &quot;UTXO_BOOST_STATUS_CHAIN_TOO_LONG&quot; |
| UTXO_BOOST_STATUS_FAILED | &quot;UTXO_BOOST_STATUS_FAILED&quot; |



