# CantonApi

All URIs are relative to https://developers.fireblocks.com/reference/

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createCantonCall**](CantonApi.md#createCantonCall) | **POST** /operations/canton/calls | Make a Canton call |
| [**getCantonActiveContracts**](CantonApi.md#getCantonActiveContracts) | **POST** /operations/canton/active_contracts | Get active Canton contracts |
| [**respondToCantonOffer**](CantonApi.md#respondToCantonOffer) | **POST** /operations/canton/offers/{offerId}/responses | Answer an offer |



## createCantonCall

> CompletableFuture<ApiResponse<CallAccepted>> createCantonCall createCantonCall(cantonCall, idempotencyKey)

Make a Canton call

Submits a Canton call from a vault account&#39;s Canton wallet. &#x60;type&#x60; selects the call and the shape of &#x60;payload&#x60;.  **Generic calls (&#x60;GENERIC_CANTON_CALL&#x60;).** &#x60;payload.commands&#x60; is a Canton JSON Ledger API &#x60;JsCommands&#x60; object with exactly one &#x60;CreateCommand&#x60; or &#x60;ExerciseCommand&#x60;. Fireblocks does not interpret the template arguments and applies no DTCC or Tradeweb defaults. - Send &#x60;Numeric&#x60; and &#x60;Int64&#x60; values as JSON strings. A JSON number is read as a floating-point number, so a decimal can be rounded without any error. A number that is not finite, or an integer above 9007199254740991, is a 400. - &#x60;actAs&#x60; is optional. When present it must be exactly the Canton party of the vault account that signs. &#x60;readAs&#x60; may be absent, empty, or only that party. Anything else is a 400, and no transaction is created. - Fireblocks sets &#x60;userId&#x60;, &#x60;synchronizerId&#x60;, &#x60;submissionId&#x60; and the deduplication period; sending any of them is a 400. &#x60;minLedgerTimeAbs&#x60; and &#x60;minLedgerTimeRel&#x60; are passed on. - &#x60;workflowId&#x60; is not supported. A non-empty &#x60;workflowId&#x60; is a 400 with \&quot;workflowId is not supported for generic Canton calls: they are externally signed, and the Canton Ledger API has no workflow id for externally signed commands\&quot;. Absent, &#x60;null&#x60; or &#x60;\&quot;\&quot;&#x60; means not set. Other &#x60;JsCommands&#x60; fields that Fireblocks does not use, such as &#x60;transactionFormat&#x60;, are accepted and not sent to the ledger. - Fields next to &#x60;payload&#x60; at the top level of the request body are dropped. - &#x60;Idempotency-Key&#x60; is not an exactly-once guarantee. If you send no &#x60;commandId&#x60;, Fireblocks makes a new one for every call, so a retry is a second transaction. If you send the same &#x60;commandId&#x60; again, the ledger refuses the repeat for its configured maximum deduplication window. That window is set on the ledger and is usually much longer than a few seconds. Use a new &#x60;commandId&#x60; and a new key for each new call. - &#x60;201&#x60; means the call was accepted for approval and signing, not that it is on the ledger.

### Example

```java
// Import classes:
import com.fireblocks.sdk.ApiClient;
import com.fireblocks.sdk.ApiException;
import com.fireblocks.sdk.ApiResponse;
import com.fireblocks.sdk.BasePath;
import com.fireblocks.sdk.Fireblocks;
import com.fireblocks.sdk.ConfigurationOptions;
import com.fireblocks.sdk.model.*;
import com.fireblocks.sdk.api.CantonApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        CantonCall cantonCall = new CantonCall(); // CantonCall | 
        String idempotencyKey = "idempotencyKey_example"; // String | A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours.
        try {
            CompletableFuture<ApiResponse<CallAccepted>> response = fireblocks.canton().createCantonCall(cantonCall, idempotencyKey);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling CantonApi#createCantonCall");
            System.err.println("Status code: " + apiException.getCode());
            System.err.println("Response headers: " + apiException.getResponseHeaders());
            System.err.println("Reason: " + apiException.getResponseBody());
            e.printStackTrace();
        }
    }
}
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **cantonCall** | [**CantonCall**](CantonCall.md)|  | |
| **idempotencyKey** | **String**| A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**CallAccepted**](CallAccepted.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | The outgoing transaction that carries the call. |  * X-Request-ID -  <br>  |
| **400** | Unknown or missing type, a missing required payload field, or an invalid party id, blockchainId, or expiry. For &#x60;GENERIC_CANTON_CALL&#x60;: &#x60;payload.commands&#x60; is malformed or does not hold exactly one command; &#x60;actAs&#x60; is not the vault account&#39;s party; &#x60;readAs&#x60; holds another party; &#x60;disclosedContracts&#x60; is malformed; a field Fireblocks sets was sent; &#x60;workflowId&#x60; is not empty; or a number is not finite or is too large to be sent as a JSON number (send it as a string). No transaction is created. |  * X-Request-ID -  <br>  |
| **403** | Canton is not enabled for this workspace. This applies to every Canton call and the response has no body. For &#x60;GENERIC_CANTON_CALL&#x60;, the upstream Canton call service also answers 403 when generic calls are not enabled for the workspace. |  * X-Request-ID -  <br>  |
| **404** | No Canton wallet for this vault account and blockchainId, or an unknown end investor for this tenant. For &#x60;GENERIC_CANTON_CALL&#x60;: the vault account does not exist in this workspace. No transaction is created. |  * X-Request-ID -  <br>  |
| **409** | The target is not in a state this call can act on, or more than one candidate contract matched the wallet. For &#x60;GENERIC_CANTON_CALL&#x60;: the vault account has no Canton party on this blockchain. |  * X-Request-ID -  <br>  |
| **501** | This call type is not yet available: DTCC_END_INVESTOR_INVITE_CANCEL, DTCC_ALLOW_LIST_ADD, DTCC_ALLOW_LIST_REMOVE. For &#x60;GENERIC_CANTON_CALL&#x60;: &#x60;CreateAndExerciseCommand&#x60; and &#x60;ExerciseByKeyCommand&#x60; |  * X-Request-ID -  <br>  |
| **503** | For &#x60;GENERIC_CANTON_CALL&#x60;: the Canton service is temporarily unavailable. No transaction was created; retry later. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getCantonActiveContracts

> CompletableFuture<ApiResponse<ActiveContractsResponse>> getCantonActiveContracts getCantonActiveContracts(activeContractsRequest, idempotencyKey)

Get active Canton contracts

Reads the active contracts of a vault account&#39;s Canton wallet. The body mirrors Canton&#39;s &#x60;POST /v2/state/active-contracts&#x60; &#x60;eventFormat&#x60;, see https://cantonfoundation.mintlify.app/reference/json-api-reference/post-v2stateactive-contracts  - &#x60;filtersByParty&#x60; must hold exactly one key, and it must be the vault account&#39;s own Canton party. Get it from the vault&#39;s Canton deposit address. &#x60;filtersForAnyParty&#x60;, &#x60;activeAtOffset&#x60; and paging are not supported. - &#x60;cumulative&#x60; holds 1 to 20 filters. - Template and interface ids are in package-name form, &#x60;#package-name:Module:Entity&#x60;. - The read is at the current ledger end. No ledger offset, &#x60;hasMore&#x60; or page token is returned. - At most 1000 contracts, about 3 MiB in total, are returned. There is no paging yet. When more than 1000 contracts match, or the matching contracts are larger than about 3 MiB in total, the answer is 400: narrow the filter. - A filter that names a template or interface id the ledger does not know is a 400: check the ids. - &#x60;createArgument&#x60; is free-form and depends on the template.

### Example

```java
// Import classes:
import com.fireblocks.sdk.ApiClient;
import com.fireblocks.sdk.ApiException;
import com.fireblocks.sdk.ApiResponse;
import com.fireblocks.sdk.BasePath;
import com.fireblocks.sdk.Fireblocks;
import com.fireblocks.sdk.ConfigurationOptions;
import com.fireblocks.sdk.model.*;
import com.fireblocks.sdk.api.CantonApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        ActiveContractsRequest activeContractsRequest = new ActiveContractsRequest(); // ActiveContractsRequest | 
        String idempotencyKey = "idempotencyKey_example"; // String | A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours.
        try {
            CompletableFuture<ApiResponse<ActiveContractsResponse>> response = fireblocks.canton().getCantonActiveContracts(activeContractsRequest, idempotencyKey);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling CantonApi#getCantonActiveContracts");
            System.err.println("Status code: " + apiException.getCode());
            System.err.println("Response headers: " + apiException.getResponseHeaders());
            System.err.println("Reason: " + apiException.getResponseBody());
            e.printStackTrace();
        }
    }
}
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **activeContractsRequest** | [**ActiveContractsRequest**](ActiveContractsRequest.md)|  | |
| **idempotencyKey** | **String**| A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**ActiveContractsResponse**](ActiveContractsResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | The active contracts at the current ledger end. |  * X-Request-ID -  <br>  |
| **400** | The request was rejected. This happens when the body is invalid, the filter names a party other than the vault account&#39;s own, a filter names a template or interface id the ledger does not know, more than 1000 contracts match, or the matching contracts are larger than about 3 MiB in total. There is no paging yet: narrow the filter, or check the template and interface ids. |  * X-Request-ID -  <br>  |
| **403** | Canton is not enabled for this workspace and the response has no body. The upstream Canton call service also answers 403 when generic calls are not enabled for the workspace. |  * X-Request-ID -  <br>  |
| **404** | No Canton wallet for this vault account and blockchainId. |  * X-Request-ID -  <br>  |
| **503** | The active contracts could not be read right now, because the Canton node or the upstream Canton service is unavailable. Retry later. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## respondToCantonOffer

> CompletableFuture<ApiResponse<OfferResponseAccepted>> respondToCantonOffer respondToCantonOffer(offerResponse, offerId, idempotencyKey)

Answer an offer

Responds to an incoming Canton offer. Set &#x60;responseType&#x60; to one of the values in the offer transaction&#39;s &#x60;cantonDetails.offerResponse.availableResponses&#x60;.

### Example

```java
// Import classes:
import com.fireblocks.sdk.ApiClient;
import com.fireblocks.sdk.ApiException;
import com.fireblocks.sdk.ApiResponse;
import com.fireblocks.sdk.BasePath;
import com.fireblocks.sdk.Fireblocks;
import com.fireblocks.sdk.ConfigurationOptions;
import com.fireblocks.sdk.model.*;
import com.fireblocks.sdk.api.CantonApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        OfferResponse offerResponse = new OfferResponse(); // OfferResponse | 
        String offerId = "5a1d8b0f-2c31-4c7e-9d0a-118e7b6c4a21"; // String | The Fireblocks transaction id of the incoming offer being answered.
        String idempotencyKey = "idempotencyKey_example"; // String | A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours.
        try {
            CompletableFuture<ApiResponse<OfferResponseAccepted>> response = fireblocks.canton().respondToCantonOffer(offerResponse, offerId, idempotencyKey);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling CantonApi#respondToCantonOffer");
            System.err.println("Status code: " + apiException.getCode());
            System.err.println("Response headers: " + apiException.getResponseHeaders());
            System.err.println("Reason: " + apiException.getResponseBody());
            e.printStackTrace();
        }
    }
}
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **offerResponse** | [**OfferResponse**](OfferResponse.md)|  | |
| **offerId** | **String**| The Fireblocks transaction id of the incoming offer being answered. | |
| **idempotencyKey** | **String**| A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**OfferResponseAccepted**](OfferResponseAccepted.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | The outgoing transaction that carries the response. Its on-chain outcome arrives by webhook as a status update on this transaction. |  * X-Request-ID -  <br>  |
| **400** | Unknown or missing responseType, or a missing required payload field, or the response is not available to this workspace&#39;s side of the offer (a sender sending accept/reject, a receiver sending withdraw) |  * X-Request-ID -  <br>  |
| **404** | Unknown offer id for this tenant |  * X-Request-ID -  <br>  |
| **409** | The offer cannot take this response now. An accept or reject: the offer is already answered, expired, or a response is in flight. ALLOCATION_WITHDRAW — which is sent AFTER the accept, on the same offer: the allocation is not ALLOCATED, because the accept has not settled yet, or it was already withdrawn or settled by the venue. The message names the state. |  * X-Request-ID -  <br>  |
| **501** | This responseType is not yet available |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |

