# TransferOrchestratorApi

All URIs are relative to https://developers.fireblocks.com/reference/

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**cancelBulkTransfer**](TransferOrchestratorApi.md#cancelBulkTransfer) | **POST** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/cancel | Cancel a bulk transfer |
| [**createBulkTransfer**](TransferOrchestratorApi.md#createBulkTransfer) | **POST** /transfer_orchestrator/bulk_transfers | Create a bulk transfer |
| [**deleteBulkTransfer**](TransferOrchestratorApi.md#deleteBulkTransfer) | **DELETE** /transfer_orchestrator/bulk_transfers/{bulkTransferId} | Delete a draft bulk transfer |
| [**deleteInvalidTransferRequest**](TransferOrchestratorApi.md#deleteInvalidTransferRequest) | **DELETE** /transfer_orchestrator/invalid_transfer_requests/{transferRequestId} | Delete an invalid transfer request |
| [**deleteTransferRequest**](TransferOrchestratorApi.md#deleteTransferRequest) | **DELETE** /transfer_orchestrator/transfer_requests/{transferRequestId} | Delete a transfer request from a draft bulk transfer |
| [**getBulkTransfer**](TransferOrchestratorApi.md#getBulkTransfer) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId} | Get a bulk transfer |
| [**getBulkTransferAssets**](TransferOrchestratorApi.md#getBulkTransferAssets) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/assets | List the assets of a bulk transfer |
| [**getBulkTransferBatches**](TransferOrchestratorApi.md#getBulkTransferBatches) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/batches | List the batches of a bulk transfer |
| [**getBulkTransferRequests**](TransferOrchestratorApi.md#getBulkTransferRequests) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/transfer_requests | List the transfer requests of a bulk transfer |
| [**getBulkTransfers**](TransferOrchestratorApi.md#getBulkTransfers) | **GET** /transfer_orchestrator/bulk_transfers | List bulk transfers |
| [**getInvalidBulkTransferRequests**](TransferOrchestratorApi.md#getInvalidBulkTransferRequests) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/invalid_transfer_requests | List invalid transfer requests of a bulk transfer |
| [**submitBulkTransfer**](TransferOrchestratorApi.md#submitBulkTransfer) | **POST** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/submit | Submit a bulk transfer |
| [**updateBulkTransfer**](TransferOrchestratorApi.md#updateBulkTransfer) | **PATCH** /transfer_orchestrator/bulk_transfers/{bulkTransferId} | Change the source of a draft bulk transfer |
| [**updateInvalidTransferRequest**](TransferOrchestratorApi.md#updateInvalidTransferRequest) | **PATCH** /transfer_orchestrator/invalid_transfer_requests/{transferRequestId} | Fix an invalid transfer request |
| [**updateTransferRequest**](TransferOrchestratorApi.md#updateTransferRequest) | **PATCH** /transfer_orchestrator/transfer_requests/{transferRequestId} | Update a transfer request |
| [**validateBulkTransfer**](TransferOrchestratorApi.md#validateBulkTransfer) | **POST** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/validate | Validate a bulk transfer |



## cancelBulkTransfer

> CompletableFuture<ApiResponse<BulkTransfer>> cancelBulkTransfer(bulkTransferId, idempotencyKey)

Cancel a bulk transfer

Cancels a bulk transfer. Transfer requests not yet sent are canceled; batches already sent run to their final outcome. Returns 202 with the bulk transfer in phase CANCELING while sent batches are still in flight, otherwise 200 with it TERMINAL. Canceling a bulk transfer that is already canceling or terminal returns its current state. Poll the get endpoint for the final status. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer to cancel.
        String idempotencyKey = "idempotencyKey_example"; // String | A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours.
        try {
            CompletableFuture<ApiResponse<BulkTransfer>> response = fireblocks.transferOrchestrator().cancelBulkTransfer(bulkTransferId, idempotencyKey);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#cancelBulkTransfer");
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
| **bulkTransferId** | **UUID**| The ID of the bulk transfer to cancel. | |
| **idempotencyKey** | **String**| A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**BulkTransfer**](BulkTransfer.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | The bulk transfer, already terminal |  * X-Request-ID -  <br>  |
| **202** | The bulk transfer, still canceling |  * Location -  <br>  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## createBulkTransfer

> CompletableFuture<ApiResponse<BulkTransfer>> createBulkTransfer(createBulkTransferRequest, idempotencyKey)

Create a bulk transfer

Creates a bulk transfer from a declaration and its transfer request rows, sent in one JSON body. The bulk transfer is created as a draft; poll Get a bulk transfer for its validation result. Nonfatal row errors are retained as invalid rows in the draft. If row validation or the source prevents creation, or the request is invalid (including a missing, invalid or unsupported &#x60;schemaVersion&#x60;), the endpoint returns HTTP 400 and nothing is created. Reusing a &#x60;clientRequestId&#x60; with the same content returns the existing bulk transfer; reusing it with different content returns HTTP 409. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        CreateBulkTransferRequest createBulkTransferRequest = new CreateBulkTransferRequest(); // CreateBulkTransferRequest | 
        String idempotencyKey = "idempotencyKey_example"; // String | A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours.
        try {
            CompletableFuture<ApiResponse<BulkTransfer>> response = fireblocks.transferOrchestrator().createBulkTransfer(createBulkTransferRequest, idempotencyKey);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#createBulkTransfer");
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
| **createBulkTransferRequest** | [**CreateBulkTransferRequest**](CreateBulkTransferRequest.md)|  | |
| **idempotencyKey** | **String**| A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**BulkTransfer**](BulkTransfer.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | The created bulk transfer |  * X-Request-ID -  <br>  |
| **400** | Invalid request, unsupported row format version, or row or source validation failure that prevents creation. No bulk transfer is created. |  * X-Request-ID -  <br>  |
| **409** | The &#x60;clientRequestId&#x60; was already used with different content. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## deleteBulkTransfer

> CompletableFuture<ApiResponse<Void>> deleteBulkTransfer(bulkTransferId)

Delete a draft bulk transfer

Permanently deletes a bulk transfer in the DRAFT phase, together with its transfer requests. A bulk transfer past DRAFT cannot be deleted; cancel it instead. Deleting an already deleted bulk transfer returns 404. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer.
        try {
            CompletableFuture<ApiResponse<Void>> response = fireblocks.transferOrchestrator().deleteBulkTransfer(bulkTransferId);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#deleteBulkTransfer");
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
| **bulkTransferId** | **UUID**| The ID of the bulk transfer. | |

### Return type


CompletableFuture<ApiResponse<Void>>

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | The bulk transfer was deleted |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## deleteInvalidTransferRequest

> CompletableFuture<ApiResponse<Void>> deleteInvalidTransferRequest(transferRequestId, expectedVersion)

Delete an invalid transfer request

Removes one transfer request that failed validation from a draft bulk transfer. Invalid transfer requests never block validate or submit; deleting them is cleanup. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UUID transferRequestId = UUID.randomUUID(); // UUID | The ID of the invalid transfer request, as returned by the invalid transfer requests list.
        Integer expectedVersion = 56; // Integer | The version of the invalid transfer request, as returned by the invalid transfer requests list. When sent and it does not match, the request fails with VERSION_MISMATCH.
        try {
            CompletableFuture<ApiResponse<Void>> response = fireblocks.transferOrchestrator().deleteInvalidTransferRequest(transferRequestId, expectedVersion);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#deleteInvalidTransferRequest");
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
| **transferRequestId** | **UUID**| The ID of the invalid transfer request, as returned by the invalid transfer requests list. | |
| **expectedVersion** | **Integer**| The version of the invalid transfer request, as returned by the invalid transfer requests list. When sent and it does not match, the request fails with VERSION_MISMATCH. | [optional] |

### Return type


CompletableFuture<ApiResponse<Void>>

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | The invalid transfer request was removed |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## deleteTransferRequest

> CompletableFuture<ApiResponse<Void>> deleteTransferRequest(transferRequestId, expectedVersion)

Delete a transfer request from a draft bulk transfer

Removes one valid transfer request from a bulk transfer in the DRAFT phase. The draft&#39;s validation result is cleared, so validate the bulk transfer again before submitting it. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UUID transferRequestId = UUID.randomUUID(); // UUID | The ID of the transfer request to delete.
        Integer expectedVersion = 56; // Integer | The transfer request's current version. When provided, the delete fails with 409 if the transfer request has changed since.
        try {
            CompletableFuture<ApiResponse<Void>> response = fireblocks.transferOrchestrator().deleteTransferRequest(transferRequestId, expectedVersion);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#deleteTransferRequest");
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
| **transferRequestId** | **UUID**| The ID of the transfer request to delete. | |
| **expectedVersion** | **Integer**| The transfer request&#39;s current version. When provided, the delete fails with 409 if the transfer request has changed since. | [optional] |

### Return type


CompletableFuture<ApiResponse<Void>>

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **204** | The transfer request was deleted. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getBulkTransfer

> CompletableFuture<ApiResponse<BulkTransfer>> getBulkTransfer(bulkTransferId)

Get a bulk transfer

Returns the current state of a bulk transfer: its live phase and status, counts, totals and latest validation run. Endpoint Permissions: any workspace role.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer.
        try {
            CompletableFuture<ApiResponse<BulkTransfer>> response = fireblocks.transferOrchestrator().getBulkTransfer(bulkTransferId);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#getBulkTransfer");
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
| **bulkTransferId** | **UUID**| The ID of the bulk transfer. | |

### Return type

CompletableFuture<ApiResponse<[**BulkTransfer**](BulkTransfer.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | The bulk transfer |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getBulkTransferAssets

> CompletableFuture<ApiResponse<ListBulkTransferAssetsResponse>> getBulkTransferAssets(bulkTransferId, pageSize, pageCursor)

List the assets of a bulk transfer

Returns the per-asset totals of a bulk transfer&#39;s valid transfer requests, ordered by USD value descending, then by asset ID. Assets without a USD value come last. Endpoint Permissions: any workspace role.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer.
        Integer pageSize = 100; // Integer | Number of results per page. Maximum 100. Defaults to 100.
        String pageCursor = "pageCursor_example"; // String | Cursor returned from the previous response (the `next` field) to fetch the next page.
        try {
            CompletableFuture<ApiResponse<ListBulkTransferAssetsResponse>> response = fireblocks.transferOrchestrator().getBulkTransferAssets(bulkTransferId, pageSize, pageCursor);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#getBulkTransferAssets");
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
| **bulkTransferId** | **UUID**| The ID of the bulk transfer. | |
| **pageSize** | **Integer**| Number of results per page. Maximum 100. Defaults to 100. | [optional] [default to 100] |
| **pageCursor** | **String**| Cursor returned from the previous response (the &#x60;next&#x60; field) to fetch the next page. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**ListBulkTransferAssetsResponse**](ListBulkTransferAssetsResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | A page of the bulk transfer&#39;s assets |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getBulkTransferBatches

> CompletableFuture<ApiResponse<BulkTransferBatchesPagedResponse>> getBulkTransferBatches(bulkTransferId, destinationPrefix, batchId, transactionId, states, pageSize, pageCursor)

List the batches of a bulk transfer

Returns a page of the bulk transfer&#39;s on-chain batches, ordered by batch position. Each batch is one transaction. Empty until the bulk transfer is submitted. Endpoint Permissions: any workspace role.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer.
        String destinationPrefix = "destinationPrefix_example"; // String | Case-insensitive prefix match on any member transfer request's destination.
        UUID batchId = UUID.randomUUID(); // UUID | Return only the batch with this ID.
        UUID transactionId = UUID.randomUUID(); // UUID | Return only the batch with this transaction ID.
        List<TransferRequestStateFilter> states = Arrays.asList(); // List<TransferRequestStateFilter> | Return only the batches in one of these states.
        Integer pageSize = 100; // Integer | Number of results per page.
        String pageCursor = "pageCursor_example"; // String | The `next` value from the previous page. Omit to fetch the first page. Bound to the filters it was issued with.
        try {
            CompletableFuture<ApiResponse<BulkTransferBatchesPagedResponse>> response = fireblocks.transferOrchestrator().getBulkTransferBatches(bulkTransferId, destinationPrefix, batchId, transactionId, states, pageSize, pageCursor);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#getBulkTransferBatches");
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
| **bulkTransferId** | **UUID**| The ID of the bulk transfer. | |
| **destinationPrefix** | **String**| Case-insensitive prefix match on any member transfer request&#39;s destination. | [optional] |
| **batchId** | **UUID**| Return only the batch with this ID. | [optional] |
| **transactionId** | **UUID**| Return only the batch with this transaction ID. | [optional] |
| **states** | [**List&lt;TransferRequestStateFilter&gt;**](TransferRequestStateFilter.md)| Return only the batches in one of these states. | [optional] |
| **pageSize** | **Integer**| Number of results per page. | [optional] [default to 100] |
| **pageCursor** | **String**| The &#x60;next&#x60; value from the previous page. Omit to fetch the first page. Bound to the filters it was issued with. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**BulkTransferBatchesPagedResponse**](BulkTransferBatchesPagedResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | A page of batches |  * X-Request-ID -  <br>  |
| **400** | Bad request: &#x60;bulkTransferId&#x60; is not a UUID, a query parameter is invalid, or &#x60;pageCursor&#x60; was not issued for these filters. |  * X-Request-ID -  <br>  |
| **404** | The bulk transfer does not exist in this workspace. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getBulkTransferRequests

> CompletableFuture<ApiResponse<TransferRequestsPagedResponse>> getBulkTransferRequests(bulkTransferId, batchId, states, assetIds, destinationPrefix, sortBy, order, pageSize, pageCursor)

List the transfer requests of a bulk transfer

Returns a page of the bulk transfer&#39;s valid transfer requests with their live state. Invalid rows are not included. Endpoint Permissions: any workspace role.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer.
        UUID batchId = UUID.randomUUID(); // UUID | Return only the transfer requests in this batch.
        List<TransferRequestStateFilter> states = Arrays.asList(); // List<TransferRequestStateFilter> | Return only the transfer requests in one of these states. Repeat the parameter for several states.
        List<String> assetIds = Arrays.asList(); // List<String> | Return only the transfer requests for one of these assets. Exact, case-sensitive match. Repeat the parameter for several assets.
        String destinationPrefix = "destinationPrefix_example"; // String | Case-insensitive prefix match on the destination.
        String sortBy = "sourceRowNumber"; // String | Sort key. Defaults to source row order.
        String order = "ASC"; // String | Sort direction for every sort key. Defaults to ascending.
        Integer pageSize = 100; // Integer | Number of results per page.
        String pageCursor = "pageCursor_example"; // String | The `next` value from the previous page. Omit to fetch the first page. Bound to the filters and sort it was issued with.
        try {
            CompletableFuture<ApiResponse<TransferRequestsPagedResponse>> response = fireblocks.transferOrchestrator().getBulkTransferRequests(bulkTransferId, batchId, states, assetIds, destinationPrefix, sortBy, order, pageSize, pageCursor);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#getBulkTransferRequests");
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
| **bulkTransferId** | **UUID**| The ID of the bulk transfer. | |
| **batchId** | **UUID**| Return only the transfer requests in this batch. | [optional] |
| **states** | [**List&lt;TransferRequestStateFilter&gt;**](TransferRequestStateFilter.md)| Return only the transfer requests in one of these states. Repeat the parameter for several states. | [optional] |
| **assetIds** | [**List&lt;String&gt;**](String.md)| Return only the transfer requests for one of these assets. Exact, case-sensitive match. Repeat the parameter for several assets. | [optional] |
| **destinationPrefix** | **String**| Case-insensitive prefix match on the destination. | [optional] |
| **sortBy** | **String**| Sort key. Defaults to source row order. | [optional] [enum: sourceRowNumber, assetId] |
| **order** | **String**| Sort direction for every sort key. Defaults to ascending. | [optional] [enum: ASC, DESC] |
| **pageSize** | **Integer**| Number of results per page. | [optional] [default to 100] |
| **pageCursor** | **String**| The &#x60;next&#x60; value from the previous page. Omit to fetch the first page. Bound to the filters and sort it was issued with. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**TransferRequestsPagedResponse**](TransferRequestsPagedResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | A page of transfer requests |  * X-Request-ID -  <br>  |
| **400** | Bad request: &#x60;bulkTransferId&#x60; is not a UUID, a query parameter is invalid, or &#x60;pageCursor&#x60; was not issued for these filters. |  * X-Request-ID -  <br>  |
| **404** | The bulk transfer does not exist in this workspace. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getBulkTransfers

> CompletableFuture<ApiResponse<BulkTransfersPagedResponse>> getBulkTransfers(pageSize, pageCursor, statuses, excludeStatuses, displayNamePrefix, sortBy, order)

List bulk transfers

Returns a paginated list of the workspace&#39;s bulk transfers, newest first unless &#x60;sortBy&#x60;/&#x60;order&#x60; say otherwise. A &#x60;pageCursor&#x60; must be replayed with the same filters and sort it was issued with. Endpoint Permissions: any workspace role.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        Integer pageSize = 100; // Integer | Number of results per page.
        String pageCursor = "pageCursor_example"; // String | The `next` cursor from the previous page. Omit to fetch the first page.
        Set<BulkTransferListStatusFilter> statuses = new LinkedHashSet<>(); // Set<BulkTransferListStatusFilter> | Return only bulk transfers in any of these list statuses.
        Set<BulkTransferListStatusFilter> excludeStatuses = new LinkedHashSet<>(); // Set<BulkTransferListStatusFilter> | Exclude bulk transfers in any of these list statuses. A status cannot appear in both `statuses` and `excludeStatuses`.
        String displayNamePrefix = "payroll"; // String | Case-insensitive prefix match on the display name.
        String sortBy = "createdAt"; // String | Sort field. Defaults to creation time.
        String order = "ASC"; // String | Sort direction. Defaults to descending for creation time and ascending for display name.
        try {
            CompletableFuture<ApiResponse<BulkTransfersPagedResponse>> response = fireblocks.transferOrchestrator().getBulkTransfers(pageSize, pageCursor, statuses, excludeStatuses, displayNamePrefix, sortBy, order);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#getBulkTransfers");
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
| **pageSize** | **Integer**| Number of results per page. | [optional] [default to 100] |
| **pageCursor** | **String**| The &#x60;next&#x60; cursor from the previous page. Omit to fetch the first page. | [optional] |
| **statuses** | [**Set&lt;BulkTransferListStatusFilter&gt;**](BulkTransferListStatusFilter.md)| Return only bulk transfers in any of these list statuses. | [optional] |
| **excludeStatuses** | [**Set&lt;BulkTransferListStatusFilter&gt;**](BulkTransferListStatusFilter.md)| Exclude bulk transfers in any of these list statuses. A status cannot appear in both &#x60;statuses&#x60; and &#x60;excludeStatuses&#x60;. | [optional] |
| **displayNamePrefix** | **String**| Case-insensitive prefix match on the display name. | [optional] |
| **sortBy** | **String**| Sort field. Defaults to creation time. | [optional] [enum: createdAt, displayName] |
| **order** | **String**| Sort direction. Defaults to descending for creation time and ascending for display name. | [optional] [enum: ASC, DESC] |

### Return type

CompletableFuture<ApiResponse<[**BulkTransfersPagedResponse**](BulkTransfersPagedResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | A page of bulk transfers |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## getInvalidBulkTransferRequests

> CompletableFuture<ApiResponse<InvalidTransferRequestsPagedResponse>> getInvalidBulkTransferRequests(bulkTransferId, assetIds, destinationPrefix, sortBy, order, pageSize, pageCursor)

List invalid transfer requests of a bulk transfer

Returns the rows of a bulk transfer that failed validation, so they can be fixed or deleted. Endpoint Permissions: any workspace role.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer.
        List<String> assetIds = Arrays.asList(); // List<String> | Only return rows with one of these asset IDs.
        String destinationPrefix = "destinationPrefix_example"; // String | Case-insensitive prefix match on the destination.
        String sortBy = "sourceRowNumber"; // String | Field to sort by.
        String order = "ASC"; // String | Sort direction.
        Integer pageSize = 100; // Integer | Number of rows per page.
        String pageCursor = "pageCursor_example"; // String | The `next` value of the previous page.
        try {
            CompletableFuture<ApiResponse<InvalidTransferRequestsPagedResponse>> response = fireblocks.transferOrchestrator().getInvalidBulkTransferRequests(bulkTransferId, assetIds, destinationPrefix, sortBy, order, pageSize, pageCursor);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#getInvalidBulkTransferRequests");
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
| **bulkTransferId** | **UUID**| The ID of the bulk transfer. | |
| **assetIds** | [**List&lt;String&gt;**](String.md)| Only return rows with one of these asset IDs. | [optional] |
| **destinationPrefix** | **String**| Case-insensitive prefix match on the destination. | [optional] |
| **sortBy** | **String**| Field to sort by. | [optional] [default to sourceRowNumber] [enum: sourceRowNumber, assetId] |
| **order** | **String**| Sort direction. | [optional] [default to ASC] [enum: ASC, DESC] |
| **pageSize** | **Integer**| Number of rows per page. | [optional] [default to 100] |
| **pageCursor** | **String**| The &#x60;next&#x60; value of the previous page. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**InvalidTransferRequestsPagedResponse**](InvalidTransferRequestsPagedResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | A page of invalid transfer requests |  * X-Request-ID -  <br>  |
| **404** | The bulk transfer was not found. |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## submitBulkTransfer

> CompletableFuture<ApiResponse<BulkTransfer>> submitBulkTransfer(submitBulkTransferRequest, bulkTransferId, idempotencyKey)

Submit a bulk transfer

Submits a draft bulk transfer for execution. &#x60;expectedSimulationId&#x60; must be the ID of the bulk transfer&#39;s latest completed validation run, and the bulk transfer must not have changed since that run. Only the user who created the bulk transfer can submit it. Execution continues asynchronously; poll Get a bulk transfer for its progress. Reusing a &#x60;clientRequestId&#x60; with the same &#x60;expectedSimulationId&#x60; returns the current bulk transfer; reusing it with a different one returns HTTP 409. An incompatible bulk transfer state or stale validation run also returns HTTP 409. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        SubmitBulkTransferRequest submitBulkTransferRequest = new SubmitBulkTransferRequest(); // SubmitBulkTransferRequest | 
        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer.
        String idempotencyKey = "idempotencyKey_example"; // String | A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours.
        try {
            CompletableFuture<ApiResponse<BulkTransfer>> response = fireblocks.transferOrchestrator().submitBulkTransfer(submitBulkTransferRequest, bulkTransferId, idempotencyKey);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#submitBulkTransfer");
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
| **submitBulkTransferRequest** | [**SubmitBulkTransferRequest**](SubmitBulkTransferRequest.md)|  | |
| **bulkTransferId** | **UUID**| The ID of the bulk transfer. | |
| **idempotencyKey** | **String**| A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**BulkTransfer**](BulkTransfer.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **202** | The submitted bulk transfer |  * Location -  <br>  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## updateBulkTransfer

> CompletableFuture<ApiResponse<BulkTransfer>> updateBulkTransfer(updateBulkTransferRequest, bulkTransferId)

Change the source of a draft bulk transfer

Replaces the source (vault account or wallet pool) of a bulk transfer in the DRAFT phase and returns the updated bulk transfer. Sending the current source is a no-op. A different source clears the simulation, so the bulk transfer must be validated again before submit, and bumps the version of every valid transfer request. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UpdateBulkTransferRequest updateBulkTransferRequest = new UpdateBulkTransferRequest(); // UpdateBulkTransferRequest | 
        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer.
        try {
            CompletableFuture<ApiResponse<BulkTransfer>> response = fireblocks.transferOrchestrator().updateBulkTransfer(updateBulkTransferRequest, bulkTransferId);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#updateBulkTransfer");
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
| **updateBulkTransferRequest** | [**UpdateBulkTransferRequest**](UpdateBulkTransferRequest.md)|  | |
| **bulkTransferId** | **UUID**| The ID of the bulk transfer. | |

### Return type

CompletableFuture<ApiResponse<[**BulkTransfer**](BulkTransfer.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | The updated bulk transfer |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## updateInvalidTransferRequest

> CompletableFuture<ApiResponse<UpdateTransferRequestResponse>> updateInvalidTransferRequest(updateTransferRequestRequest, transferRequestId)

Fix an invalid transfer request

Edits one invalid row of a draft bulk transfer and validates it again. Omitted fields keep their current values. If the row now passes, it moves to the valid transfer requests with the same ID and the bulk transfer&#39;s validation run is cleared; edit it afterwards with the transfer request endpoint, as this one then returns 404 for it. If it still fails, it stays invalid with its new validation issues and the call still succeeds. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UpdateTransferRequestRequest updateTransferRequestRequest = new UpdateTransferRequestRequest(); // UpdateTransferRequestRequest | 
        UUID transferRequestId = UUID.randomUUID(); // UUID | The ID of the invalid transfer request.
        try {
            CompletableFuture<ApiResponse<UpdateTransferRequestResponse>> response = fireblocks.transferOrchestrator().updateInvalidTransferRequest(updateTransferRequestRequest, transferRequestId);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#updateInvalidTransferRequest");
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
| **updateTransferRequestRequest** | [**UpdateTransferRequestRequest**](UpdateTransferRequestRequest.md)|  | |
| **transferRequestId** | **UUID**| The ID of the invalid transfer request. | |

### Return type

CompletableFuture<ApiResponse<[**UpdateTransferRequestResponse**](UpdateTransferRequestResponse.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | The edited row, now valid or still invalid |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## updateTransferRequest

> CompletableFuture<ApiResponse<TransferRequest>> updateTransferRequest(updateTransferRequestRequest, transferRequestId)

Update a transfer request

Updates a valid transfer request of a draft bulk transfer. Fields that are not sent keep their current values, and the merged transfer request is validated again with the same rules as create. An update that would make the transfer request invalid is rejected and nothing is written. A successful update clears the bulk transfer&#39;s validation result, so validate the bulk transfer again before submitting it. The customer reference cannot be updated. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        UpdateTransferRequestRequest updateTransferRequestRequest = new UpdateTransferRequestRequest(); // UpdateTransferRequestRequest | 
        UUID transferRequestId = UUID.randomUUID(); // UUID | The ID of the transfer request.
        try {
            CompletableFuture<ApiResponse<TransferRequest>> response = fireblocks.transferOrchestrator().updateTransferRequest(updateTransferRequestRequest, transferRequestId);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#updateTransferRequest");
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
| **updateTransferRequestRequest** | [**UpdateTransferRequestRequest**](UpdateTransferRequestRequest.md)|  | |
| **transferRequestId** | **UUID**| The ID of the transfer request. | |

### Return type

CompletableFuture<ApiResponse<[**TransferRequest**](TransferRequest.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | The updated transfer request |  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |


## validateBulkTransfer

> CompletableFuture<ApiResponse<BulkTransferSimulation>> validateBulkTransfer(validateBulkTransferRequest, bulkTransferId, idempotencyKey)

Validate a bulk transfer

Starts an asynchronous validation run on a DRAFT bulk transfer: a funds and fee check and a USD valuation. Poll the bulk transfer until &#x60;simulation.state&#x60; leaves &#x60;RUNNING&#x60;. If it is &#x60;COMPLETED&#x60;, pass &#x60;simulation.simulationId&#x60; to submit. If it is &#x60;FAILED&#x60; or &#x60;CANCELED&#x60;, resolve the cause and validate again. Endpoint Permissions: Owner, Admin, Signer, Non-Signing Admin, Editor. Only the user who created the bulk transfer can validate it.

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
import com.fireblocks.sdk.api.TransferOrchestratorApi;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class Example {
    public static void main(String[] args) {
        ConfigurationOptions configurationOptions = new ConfigurationOptions()
            .basePath(BasePath.Sandbox)
            .apiKey("my-api-key")
            .secretKey("my-secret-key");
        Fireblocks fireblocks = new Fireblocks(configurationOptions);

        ValidateBulkTransferRequest validateBulkTransferRequest = new ValidateBulkTransferRequest(); // ValidateBulkTransferRequest | 
        UUID bulkTransferId = UUID.randomUUID(); // UUID | The ID of the bulk transfer.
        String idempotencyKey = "idempotencyKey_example"; // String | A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours.
        try {
            CompletableFuture<ApiResponse<BulkTransferSimulation>> response = fireblocks.transferOrchestrator().validateBulkTransfer(validateBulkTransferRequest, bulkTransferId, idempotencyKey);
            System.out.println("Status code: " + response.get().getStatusCode());
            System.out.println("Response headers: " + response.get().getHeaders());
            System.out.println("Response body: " + response.get().getData());
        } catch (InterruptedException | ExecutionException e) {
            ApiException apiException = (ApiException)e.getCause();
            System.err.println("Exception when calling TransferOrchestratorApi#validateBulkTransfer");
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
| **validateBulkTransferRequest** | [**ValidateBulkTransferRequest**](ValidateBulkTransferRequest.md)|  | |
| **bulkTransferId** | **UUID**| The ID of the bulk transfer. | |
| **idempotencyKey** | **String**| A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours. | [optional] |

### Return type

CompletableFuture<ApiResponse<[**BulkTransferSimulation**](BulkTransferSimulation.md)>>


### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json

### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **202** | Validation run started; the current run is returned on replay |  * Location -  <br>  * X-Request-ID -  <br>  |
| **0** | Error Response |  * X-Request-ID -  <br>  |

