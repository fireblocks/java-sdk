

# CreateReportRequest

Request body for creating a new asynchronous report job

## oneOf schemas
* [CreateAddressesReportRequest](CreateAddressesReportRequest.md)
* [CreateVaultAccountsReportRequest](CreateVaultAccountsReportRequest.md)

## Example
```java
// Import classes:
import com.fireblocks.sdk.model.CreateReportRequest;
import com.fireblocks.sdk.model.CreateAddressesReportRequest;
import com.fireblocks.sdk.model.CreateVaultAccountsReportRequest;

public class Example {
    public static void main(String[] args) {
        CreateReportRequest exampleCreateReportRequest = new CreateReportRequest();

        // create a new CreateAddressesReportRequest
        CreateAddressesReportRequest exampleCreateAddressesReportRequest = new CreateAddressesReportRequest();
        // set CreateReportRequest to CreateAddressesReportRequest
        exampleCreateReportRequest.setActualInstance(exampleCreateAddressesReportRequest);
        // to get back the CreateAddressesReportRequest set earlier
        CreateAddressesReportRequest testCreateAddressesReportRequest = (CreateAddressesReportRequest) exampleCreateReportRequest.getActualInstance();

        // create a new CreateVaultAccountsReportRequest
        CreateVaultAccountsReportRequest exampleCreateVaultAccountsReportRequest = new CreateVaultAccountsReportRequest();
        // set CreateReportRequest to CreateVaultAccountsReportRequest
        exampleCreateReportRequest.setActualInstance(exampleCreateVaultAccountsReportRequest);
        // to get back the CreateVaultAccountsReportRequest set earlier
        CreateVaultAccountsReportRequest testCreateVaultAccountsReportRequest = (CreateVaultAccountsReportRequest) exampleCreateReportRequest.getActualInstance();
    }
}
```


