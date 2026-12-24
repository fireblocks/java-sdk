# InvestApi

All URIs are relative to https://developers.fireblocks.com/reference/

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**getInvestEligibility**](InvestApi.md#getInvestEligibility) | **GET** /invest/eligibility | Get list of invest eligibility verdicts |
| [**getInvestPosition**](InvestApi.md#getInvestPosition) | **GET** /invest/positions/{positionId} | Get an invest position |
| [**getInvestPositions**](InvestApi.md#getInvestPositions) | **GET** /invest/positions | Get list of invest positions |
| [**getInvestProduct**](InvestApi.md#getInvestProduct) | **GET** /invest/products/{productId} | Get an invest product |
| [**getInvestProductNav**](InvestApi.md#getInvestProductNav) | **GET** /invest/products/{productId}/nav | Get the latest net asset value of an invest product |
| [**getInvestProducts**](InvestApi.md#getInvestProducts) | **GET** /invest/products | Get list of invest products |
| [**getInvestProviders**](InvestApi.md#getInvestProviders) | **GET** /invest/providers | Get list of invest providers |



## getInvestEligibility

> CompletableFuture<ApiResponse<InvestGetEligibilityResponse>> getInvestEligibility(pageCursor, pageSize, productId, vaultAddress, baseAssetId, granularity)

Get list of invest eligibility verdicts

Returns the cached verdicts on whether the workspace, or a vault account, can hold a product. The verdicts are not refreshed by this call.  The workspace must have accepted the Fireblocks Invest terms and conditions in the Fireblocks Console. Until it does, the request is refused with a 403 and error code 3149. 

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
import com.fireblocks.sdk.api.InvestApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        String pageCursor = "pageCursor_example"; // String | Opaque cursor from `next` or `prev` in a previous response. Keep the same filters when paging.
        Integer pageSize = 100; // Integer | Maximum number of verdicts to return per page.
        String productId = "productId_example"; // String | Only verdicts for this product.
        String vaultAddress = "vaultAddress_example"; // String | Only verdicts for this vault address.
        String baseAssetId = "baseAssetId_example"; // String | Only verdicts checked on this chain.
        InvestEligibilityGranularity granularity = InvestEligibilityGranularity.fromValue("WORKSPACE"); // InvestEligibilityGranularity | Only verdicts of this granularity.
        try {
            CompletableFuture<ApiResponse<InvestGetEligibilityResponse>> response = fireblocks.invest().getInvestEligibility(pageCursor, pageSize, productId, vaultAddress, baseAssetId, granularity);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling InvestApi#getInvestEligibility");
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
| **pageCursor** | **String**| Opaque cursor from &#x60;next&#x60; or &#x60;prev&#x60; in a previous response. Keep the same filters when paging. | [optional] |
| **pageSize** | **Integer**| Maximum number of verdicts to return per page. | [optional] [default to 100] |
| **productId** | **String**| Only verdicts for this product. | [optional] |
| **vaultAddress** | **String**| Only verdicts for this vault address. | [optional] |
| **baseAssetId** | **String**| Only verdicts checked on this chain. | [optional] |
| **granularity** | [**InvestEligibilityGranularity**](.md)| Only verdicts of this granularity. | [optional] [enum: WORKSPACE, VAULT] |

### Return type

CompletableFuture<ApiResponse<[**InvestGetEligibilityResponse**](InvestGetEligibilityResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  * X-Request-ID -  <br>  |
| **400** | Bad request: a query parameter is invalid. |  * X-Request-ID -  <br>  |
| **403** | Forbidden: the feature is not enabled for the workspace, or the workspace has not accepted the Invest terms. |  * X-Request-ID -  <br>  |
| **429** | Rate limit exceeded: slow down and retry later. |  * X-Request-ID -  <br>  |
| **500** | Internal error while processing the request. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getInvestPosition

> CompletableFuture<ApiResponse<InvestPosition>> getInvestPosition(positionId, asOf)

Get an invest position

Returns one position.  The workspace must have accepted the Fireblocks Invest terms and conditions in the Fireblocks Console. Until it does, the request is refused with a 403 and error code 3149. 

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
import com.fireblocks.sdk.api.InvestApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        String positionId = "positionId_example"; // String | Identifier of the position.
        OffsetDateTime asOf = OffsetDateTime.now(); // OffsetDateTime | ISO 8601 time. Describes the position as it stood at that time instead of now.
        try {
            CompletableFuture<ApiResponse<InvestPosition>> response = fireblocks.invest().getInvestPosition(positionId, asOf);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling InvestApi#getInvestPosition");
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
| **positionId** | **String**| Identifier of the position. | |
| **asOf** | **OffsetDateTime**| ISO 8601 time. Describes the position as it stood at that time instead of now. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**InvestPosition**](InvestPosition.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  * X-Request-ID -  <br>  |
| **400** | Bad request: &#x60;asOf&#x60; is not a valid ISO 8601 time. |  * X-Request-ID -  <br>  |
| **403** | Forbidden: the feature is not enabled for the workspace, or the workspace has not accepted the Invest terms. |  * X-Request-ID -  <br>  |
| **404** | Not found: the position does not exist. |  * X-Request-ID -  <br>  |
| **429** | Rate limit exceeded: slow down and retry later. |  * X-Request-ID -  <br>  |
| **500** | Internal error while processing the request. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getInvestPositions

> CompletableFuture<ApiResponse<InvestGetPositionsResponse>> getInvestPositions(pageCursor, pageSize, productId, asOf, search, hasActivity, sortBy, order)

Get list of invest positions

Returns the positions the workspace holds in invest products, with balance, value, cost basis and the orders behind each position.  The workspace must have accepted the Fireblocks Invest terms and conditions in the Fireblocks Console. Until it does, the request is refused with a 403 and error code 3149. 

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
import com.fireblocks.sdk.api.InvestApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        String pageCursor = "pageCursor_example"; // String | Cursor for the next or previous page of results. Send the `next` or `prev` value of the previous response, with the same filters and sort.
        Integer pageSize = 25; // Integer | Number of items per page.
        String productId = "productId_example"; // String | Only positions in this product.
        OffsetDateTime asOf = OffsetDateTime.now(); // OffsetDateTime | ISO 8601 time. The balance, cost basis, realized profit and yield are rebuilt as they stood at that time, and `currentValue` uses the net asset value published at or before it.
        String search = "search_example"; // String | Case-insensitive text matched against the product name and the vault account name.
        Boolean hasActivity = true; // Boolean | When true, only positions with an order, a non-zero balance, or a non-zero unreconciled quantity.
        String sortBy = "lastActivityAt"; // String | Field to sort by. Positions with no value for the field sort last in both directions. `heldSettled` ranks positions that hold a non-zero balance and are SETTLED or FAILED above all others when `order` is DESC (below them when ASC).
        String order = "ASC"; // String | Sort order.
        try {
            CompletableFuture<ApiResponse<InvestGetPositionsResponse>> response = fireblocks.invest().getInvestPositions(pageCursor, pageSize, productId, asOf, search, hasActivity, sortBy, order);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling InvestApi#getInvestPositions");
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
| **pageCursor** | **String**| Cursor for the next or previous page of results. Send the &#x60;next&#x60; or &#x60;prev&#x60; value of the previous response, with the same filters and sort. | [optional] |
| **pageSize** | **Integer**| Number of items per page. | [optional] [default to 25] |
| **productId** | **String**| Only positions in this product. | [optional] |
| **asOf** | **OffsetDateTime**| ISO 8601 time. The balance, cost basis, realized profit and yield are rebuilt as they stood at that time, and &#x60;currentValue&#x60; uses the net asset value published at or before it. | [optional] |
| **search** | **String**| Case-insensitive text matched against the product name and the vault account name. | [optional] |
| **hasActivity** | **Boolean**| When true, only positions with an order, a non-zero balance, or a non-zero unreconciled quantity. | [optional] |
| **sortBy** | **String**| Field to sort by. Positions with no value for the field sort last in both directions. &#x60;heldSettled&#x60; ranks positions that hold a non-zero balance and are SETTLED or FAILED above all others when &#x60;order&#x60; is DESC (below them when ASC). | [optional] [default to lastActivityAt] [enum: lastActivityAt, productName, currentValue, tokenBalance, totalReturn, providerName, vaultAccountName, nav, status, heldSettled] |
| **order** | **String**| Sort order. | [optional] [default to DESC] [enum: ASC, DESC] |

### Return type

CompletableFuture<ApiResponse<[**InvestGetPositionsResponse**](InvestGetPositionsResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  * X-Request-ID -  <br>  |
| **400** | Bad request: a query parameter or cursor is invalid. |  * X-Request-ID -  <br>  |
| **403** | Forbidden: the feature is not enabled for the workspace, or the workspace has not accepted the Invest terms. |  * X-Request-ID -  <br>  |
| **429** | Rate limit exceeded: slow down and retry later. |  * X-Request-ID -  <br>  |
| **500** | Internal error while processing the request. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getInvestProduct

> CompletableFuture<ApiResponse<InvestProduct>> getInvestProduct(productId, purchaseType)

Get an invest product

Returns one product, including its regulatory disclosures.  The workspace must have accepted the Fireblocks Invest terms and conditions in the Fireblocks Console. Until it does, the request is refused with a 403 and error code 3149. 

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
import com.fireblocks.sdk.api.InvestApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        String productId = "productId_example"; // String | Identifier of the product.
        InvestPurchaseType purchaseType = InvestPurchaseType.fromValue("PRIMARY"); // InvestPurchaseType | Selects the order ticket disclosures for this purchase type. Send SECONDARY for the instant trade order tickets.
        try {
            CompletableFuture<ApiResponse<InvestProduct>> response = fireblocks.invest().getInvestProduct(productId, purchaseType);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling InvestApi#getInvestProduct");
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
| **productId** | **String**| Identifier of the product. | |
| **purchaseType** | [**InvestPurchaseType**](.md)| Selects the order ticket disclosures for this purchase type. Send SECONDARY for the instant trade order tickets. | [optional] [enum: PRIMARY, SECONDARY] |

### Return type

CompletableFuture<ApiResponse<[**InvestProduct**](InvestProduct.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  * X-Request-ID -  <br>  |
| **400** | Bad request: the &#x60;purchaseType&#x60; query parameter is invalid. |  * X-Request-ID -  <br>  |
| **403** | Forbidden: the feature is not enabled for the workspace, or the workspace has not accepted the Invest terms. |  * X-Request-ID -  <br>  |
| **404** | Not found: the product does not exist, or is not offered to the workspace. |  * X-Request-ID -  <br>  |
| **429** | Rate limit exceeded: slow down and retry later. |  * X-Request-ID -  <br>  |
| **500** | Internal error while processing the request. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getInvestProductNav

> CompletableFuture<ApiResponse<InvestProductPerformance>> getInvestProductNav(productId)

Get the latest net asset value of an invest product

Returns the latest net asset value and performance snapshot of a product.  The workspace must have accepted the Fireblocks Invest terms and conditions in the Fireblocks Console. Until it does, the request is refused with a 403 and error code 3149. 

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
import com.fireblocks.sdk.api.InvestApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        String productId = "productId_example"; // String | Identifier of the product.
        try {
            CompletableFuture<ApiResponse<InvestProductPerformance>> response = fireblocks.invest().getInvestProductNav(productId);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling InvestApi#getInvestProductNav");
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
| **productId** | **String**| Identifier of the product. | |

### Return type

CompletableFuture<ApiResponse<[**InvestProductPerformance**](InvestProductPerformance.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  * X-Request-ID -  <br>  |
| **400** | Bad request: no query parameters are accepted. |  * X-Request-ID -  <br>  |
| **403** | Forbidden: the feature is not enabled for the workspace, or the workspace has not accepted the Invest terms. |  * X-Request-ID -  <br>  |
| **404** | Not found: the product does not exist, is not offered to the workspace, or has no snapshot yet. |  * X-Request-ID -  <br>  |
| **429** | Rate limit exceeded: slow down and retry later. |  * X-Request-ID -  <br>  |
| **500** | Internal error while processing the request. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getInvestProducts

> CompletableFuture<ApiResponse<InvestGetProductsResponse>> getInvestProducts(pageCursor, pageSize, providerId, assetClass, baseAssetId, paymentAssetId, eligibilityState, minimumInvestmentRange, eligibleOnly, sortBy, order)

Get list of invest products

Returns the tokenized product catalogue, including yield, performance, trading pairs and the workspace&#39;s eligibility. Products not offered in the workspace&#39;s country of incorporation are excluded. Products with trading pairs only on networks the workspace cannot use are also excluded, except that a testnet-only workspace can still see mainnet products and their trading pairs. These products cannot be traded by the workspace and return &#x60;eligibilityState: MAINNET_ONLY&#x60; and &#x60;customerEligible: false&#x60;.  The workspace must have accepted the Fireblocks Invest terms and conditions in the Fireblocks Console. Until it does, the request is refused with a 403 and error code 3149. 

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
import com.fireblocks.sdk.api.InvestApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        String pageCursor = "pageCursor_example"; // String | Cursor for the next or previous page of results. Send the `next` or `prev` value of the previous response, with the same filters and sort.
        Integer pageSize = 25; // Integer | Number of items per page.
        List<String> providerId = Arrays.asList(); // List<String> | Only products issued by these providers. Repeat the parameter to match several values.
        List<InvestAssetClass> assetClass = Arrays.asList(); // List<InvestAssetClass> | Only products of these asset classes. Repeat the parameter to match several values.
        List<String> baseAssetId = Arrays.asList(); // List<String> | Only products with an enabled BUY trading pair on these chains. Repeat the parameter to match several values.
        List<String> paymentAssetId = Arrays.asList(); // List<String> | Only products with an enabled BUY trading pair that is paid in these assets. Repeat the parameter to match several values.
        List<InvestEligibilityState> eligibilityState = Arrays.asList(); // List<InvestEligibilityState> | Only products in these eligibility states. Repeat the parameter to match several values.
        List<String> minimumInvestmentRange = Arrays.asList(); // List<String> | Only products whose minimum investment falls in these buckets. UNDER_10K is below 10,000 USD, FROM_10K up to 100,000, FROM_100K up to 1,000,000, and FROM_1M is 1,000,000 or more. Repeat the parameter to match several values.
        Boolean eligibleOnly = true; // Boolean | When true, only products the workspace is eligible for.
        String sortBy = "name"; // String | Field to sort by. Products with no value for the field sort last in both directions.
        String order = "ASC"; // String | Sort order. If omitted, products are sorted in ascending order.
        try {
            CompletableFuture<ApiResponse<InvestGetProductsResponse>> response = fireblocks.invest().getInvestProducts(pageCursor, pageSize, providerId, assetClass, baseAssetId, paymentAssetId, eligibilityState, minimumInvestmentRange, eligibleOnly, sortBy, order);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling InvestApi#getInvestProducts");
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
| **pageCursor** | **String**| Cursor for the next or previous page of results. Send the &#x60;next&#x60; or &#x60;prev&#x60; value of the previous response, with the same filters and sort. | [optional] |
| **pageSize** | **Integer**| Number of items per page. | [optional] [default to 25] |
| **providerId** | [**List&lt;String&gt;**](String.md)| Only products issued by these providers. Repeat the parameter to match several values. | [optional] |
| **assetClass** | [**List&lt;InvestAssetClass&gt;**](InvestAssetClass.md)| Only products of these asset classes. Repeat the parameter to match several values. | [optional] |
| **baseAssetId** | [**List&lt;String&gt;**](String.md)| Only products with an enabled BUY trading pair on these chains. Repeat the parameter to match several values. | [optional] |
| **paymentAssetId** | [**List&lt;String&gt;**](String.md)| Only products with an enabled BUY trading pair that is paid in these assets. Repeat the parameter to match several values. | [optional] |
| **eligibilityState** | [**List&lt;InvestEligibilityState&gt;**](InvestEligibilityState.md)| Only products in these eligibility states. Repeat the parameter to match several values. | [optional] |
| **minimumInvestmentRange** | [**List&lt;String&gt;**](String.md)| Only products whose minimum investment falls in these buckets. UNDER_10K is below 10,000 USD, FROM_10K up to 100,000, FROM_100K up to 1,000,000, and FROM_1M is 1,000,000 or more. Repeat the parameter to match several values. | [optional] [enum: UNDER_10K, FROM_10K, FROM_100K, FROM_1M] |
| **eligibleOnly** | **Boolean**| When true, only products the workspace is eligible for. | [optional] |
| **sortBy** | **String**| Field to sort by. Products with no value for the field sort last in both directions. | [optional] [default to name] [enum: name, eligibilityState, minimumInvestment, currentYield, providerName, subscriptionSettlement, redemptionSettlement] |
| **order** | **String**| Sort order. If omitted, products are sorted in ascending order. | [optional] [default to ASC] [enum: ASC, DESC] |

### Return type

CompletableFuture<ApiResponse<[**InvestGetProductsResponse**](InvestGetProductsResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  * X-Request-ID -  <br>  |
| **400** | Bad request: a query parameter or cursor is invalid. |  * X-Request-ID -  <br>  |
| **403** | Forbidden: the feature is not enabled for the workspace, or the workspace has not accepted the Invest terms. |  * X-Request-ID -  <br>  |
| **429** | Rate limit exceeded: slow down and retry later. |  * X-Request-ID -  <br>  |
| **500** | Internal error while processing the request. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getInvestProviders

> CompletableFuture<ApiResponse<InvestGetProvidersResponse>> getInvestProviders(pageCursor, pageSize)

Get list of invest providers

Returns the providers whose tokenized products are offered through Invest, with their onboarding and legal details.  The workspace must have accepted the Fireblocks Invest terms and conditions in the Fireblocks Console. Until it does, the request is refused with a 403 and error code 3149. 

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
import com.fireblocks.sdk.api.InvestApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        String pageCursor = "pageCursor_example"; // String | Cursor for the next page of results. Send the `next` value from the previous response.
        Integer pageSize = 25; // Integer | Number of items per page.
        try {
            CompletableFuture<ApiResponse<InvestGetProvidersResponse>> response = fireblocks.invest().getInvestProviders(pageCursor, pageSize);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling InvestApi#getInvestProviders");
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
| **pageCursor** | **String**| Cursor for the next page of results. Send the &#x60;next&#x60; value from the previous response. | [optional] |
| **pageSize** | **Integer**| Number of items per page. | [optional] [default to 25] |

### Return type

CompletableFuture<ApiResponse<[**InvestGetProvidersResponse**](InvestGetProvidersResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | OK |  * X-Request-ID -  <br>  |
| **400** | Bad request: a query parameter or cursor is invalid. |  * X-Request-ID -  <br>  |
| **403** | Forbidden: the feature is not enabled for the workspace, or the workspace has not accepted the Invest terms. |  * X-Request-ID -  <br>  |
| **429** | Rate limit exceeded: slow down and retry later. |  * X-Request-ID -  <br>  |
| **500** | Internal error while processing the request. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |

