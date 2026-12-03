# CantonBetaApi

All URIs are relative to https://developers.fireblocks.com/reference/

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**getCantonActiveContracts**](CantonBetaApi.md#getCantonActiveContracts) | **POST** /operations/canton/active_contracts | Get active Canton contracts |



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
import com.fireblocks.sdk.api.CantonBetaApi;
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
            CompletableFuture<ApiResponse<ActiveContractsResponse>> response = fireblocks.cantonBeta().getCantonActiveContracts(activeContractsRequest, idempotencyKey);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling CantonBetaApi#getCantonActiveContracts");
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

