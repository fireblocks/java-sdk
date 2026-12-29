# Official Fireblocks Java SDK
<!--[![Maven version](https://badge.fury.io/java/fireblocks.svg)](https://badge.fury.io/java/fireblocks)-->

For detailed API documentation please refer to the [Fireblocks API Reference](https://developers.fireblocks.com/reference/).

Building the API client library requires:

1. Java 11+
2. Maven/Gradle

## Installation

To install the API client library to your local Maven repository, simply execute:

```shell
mvn clean install
```

To deploy it to a remote Maven repository instead, configure the settings of the repository and execute:

```shell
mvn clean deploy
```

Refer to the [OSSRH Guide](http://central.sonatype.org/pages/ossrh-guide.html) for more information.

### Maven users

Add this dependency to your project's POM:

```xml
<dependency>
  <groupId>com.fireblocks.sdk</groupId>
  <artifactId>fireblocks-sdk</artifactId>
  <version>39.1.0</version>
  <scope>compile</scope>
</dependency>
```

### Gradle users

Add this dependency to your project's build file:

```groovy
compile "com.fireblocks.sdk:fireblocks-sdk:39.1.0"
```

### Others

At first generate the JAR by executing:

```shell
mvn clean package
```

Then manually install the following JARs:

- `target/fireblocks-sdk-39.1.0.jar`
- `target/lib/*.jar`

## Versioning

This SDK follows [semantic versioning](https://semver.org), with one exception: operations in the `ea` (Early Availability, EA) lifecycle state. EA operations are not generally available and may not be accessible to all customers. They can change or break before they reach GA.

## Getting Started
### Initiate Fireblocks Client
You can initialize the Fireblocks SDK in two ways, either by setting environment variables or providing the parameters directly:

<p><strong>Using Environment Variables</strong><br>
    You can initialize the SDK using environment variables from your .env file or by setting them programmatically:</p>

use bash commands to set environment variables:
```bash
export FIREBLOCKS_BASE_PATH="https://sandbox-api.fireblocks.io/v1"
export FIREBLOCKS_API_KEY="my-api-key"
export FIREBLOCKS_SECRET_KEY="my-secret-key"
```

execute the following java code:
```java
import com.fireblocks.sdk.Fireblocks;
import com.fireblocks.sdk.ConfigurationOptions;

ConfigurationOptions configurationOptions = new ConfigurationOptions();
Fireblocks fireblocks = new Fireblocks(configurationOptions);
```

<p><strong>Providing Local Variables</strong><br>
    Alternatively, you can directly pass the required parameters when initializing the Fireblocks API instance:</p>

```java
import com.fireblocks.sdk.BasePath;
import com.fireblocks.sdk.Fireblocks;
import com.fireblocks.sdk.ConfigurationOptions;

ConfigurationOptions configurationOptions = new ConfigurationOptions()
    .basePath(BasePath.Sandbox)
    .apiKey("my-api-key")
    .secretKey("my-secret-key");
Fireblocks fireblocks = new Fireblocks(configurationOptions);
```


### Signing with an external key (AWS KMS)
If your RSA key is held in AWS KMS (or another service that never exports the private key), pass an `apiAuthJwtSigner` instead of `secretKey`. The two options are mutually exclusive, and when `apiAuthJwtSigner` is set the SDK does not read `FIREBLOCKS_SECRET_KEY`.

The SDK builds the JWT signing input and hands it to your `ApiAuthJwtSigner` as a `byte[]`. The signer must return the **raw** RSASSA-PKCS1-v1_5 SHA-256 signature (512 bytes for an RSA-4096 key). Never return an empty signature: the SDK rejects anything that is not 512 bytes with a `FireblocksSigningException`, and signer failures are wrapped in the same exception with the original as the cause.

KMS setup:
- Key spec `RSA_4096`, key usage `SIGN_VERIFY`.
- The application role needs only `kms:Sign` on the key.
- Call `Sign` with `MessageType.DIGEST` over a local SHA-256 of the message, and `SigningAlgorithmSpec.RSASSA_PKCS1_V1_5_SHA_256`.

Creating the API user from an external key: the Console creates an API user from a CSR, and the CSR must be signed with the API user's private key. When that key is held in a KMS or HSM (AWS KMS, Google Cloud KMS, Azure Key Vault, and so on), the CSR has to be built from the key's public key and signed by that service. Upload it in the Console as usual, and use the API key you get back with the signer below.

```java
import java.security.MessageDigest;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.model.MessageType;
import software.amazon.awssdk.services.kms.model.SignRequest;
import software.amazon.awssdk.services.kms.model.SigningAlgorithmSpec;
import com.fireblocks.sdk.BasePath;
import com.fireblocks.sdk.ConfigurationOptions;
import com.fireblocks.sdk.Fireblocks;

KmsClient kms = KmsClient.create();
String keyId = "arn:aws:kms:us-east-1:111122223333:key/my-key-id";

ConfigurationOptions configurationOptions = new ConfigurationOptions()
    .basePath(BasePath.Sandbox)
    .apiKey("my-api-key")
    .apiAuthJwtSigner(message -> kms.sign(SignRequest.builder()
            .keyId(keyId)
            .message(SdkBytes.fromByteArray(MessageDigest.getInstance("SHA-256").digest(message)))
            .messageType(MessageType.DIGEST)
            .signingAlgorithm(SigningAlgorithmSpec.RSASSA_PKCS1_V1_5_SHA_256)
            .build())
        .signature()
        .asByteArray());
Fireblocks fireblocks = new Fireblocks(configurationOptions);
```

The signer is called once per request, so each request adds one KMS round trip. The SDK calls it on a background thread, so the API method returns its `CompletableFuture` without waiting for the signature. It may be called concurrently from parallel requests, so it must be thread-safe.



## Examples
### **Creating a Vault Account**
```java
CreateVaultAccountRequest request = new CreateVaultAccountRequest().name("My Vault Account");
String idempotencyKey = Integer.toString(new Random().nextInt()); // String | A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours.
// Async request
CompletableFuture<VaultAccount> response = fireblocks.vaults().createVaultAccount(request, idempotencyKey);
// Waiting for the request
VaultAccount vaultAccount = response.get();
```

### **Retrieving Vault Accounts**
```java
BigDecimal limit = new BigDecimal(10);
CompletableFuture<VaultAccountsPagedResponse> response = fireblocks.vaults().getPagedVaultAccounts(null, null, null, null, null, null, null, limit);
VaultAccountsPagedResponse vaultAccountsPagedResponse = response.get();
```

### **Creating a Transaction**
```java
TransactionRequest transactionRequest = new TransactionRequest()
    .operation(TransactionOperation.TRANSFER)
    .source(new TransferPeerPath()
        .type(TransferPeerPath.TypeEnum.VAULT_ACCOUNT)
        .id("0"))
    .destination(new DestinationTransferPeerPath()
        .type(DestinationTransferPeerPath.TypeEnum.VAULT_ACCOUNT)
        .id("1"))
    .amount(new TransactionRequestAmount("0.001"))
    .assetId("ETH_TEST3"); // Ethereum Goerli testnet
    .note("My first Java transaction!");
String idempotencyKey = Integer.toString(new Random().nextInt()); // String | A unique identifier for the request. If the request is sent multiple times with the same idempotency key, the server will return the same response as the first request. The idempotency key is valid for 24 hours.
CompletableFuture<CreateTransactionResponse> response = fireblocks.transactions().createTransaction(transactionRequest, null, idempotencyKey);
CreateTransactionResponse transactionResponse = response.get();
String txId = transactionResponse.getId();
```

## API Lifecycle Warnings

When you call an operation that is not generally available, the SDK logs a warning
naming the operation and its lifecycle state. The state is read from a response
header, so it is always current - it does not depend on the SDK version you have
installed.

```
Operation 'createTransaction' is in EA (Early Availability) and is not generally available. It may change or break before it reaches GA.
```

Deprecated operations report their sunset date, and the replacement and migration
guide when the API provides them.

An operation that has been closed answers `410 Gone` to most callers and logs nothing.
If your account still has temporary access to it, calls that are served log a warning
saying so.

Warnings are emitted through `java.util.logging` at `WARNING` level under their own
logger, `com.fireblocks.sdk.lifecycle`, so you can silence them without also
silencing genuine SDK errors:

```java
Logger.getLogger("com.fireblocks.sdk.lifecycle").setLevel(Level.SEVERE);
```

or in `logging.properties`:

```properties
com.fireblocks.sdk.lifecycle.level = SEVERE
```

If your application bridges JUL to SLF4J (Spring Boot does this by default), the
same logger name works in your Logback or Log4j configuration.

Or suppress them entirely with an environment variable:

```shell
export FIREBLOCKS_SDK_SUPPRESS_LIFECYCLE_WARNING=1
```

## Documentation for API Endpoints

All URIs are relative to *https://api.fireblocks.io/v1*

Class | Method | HTTP request | Description
------------ | ------------- | ------------- | -------------
*ApiUserApi* | [**createApiUser**](docs/ApiUserApi.md#createApiUser) | **POST** /management/api_users | Create API Key
*ApiUserApi* | [**getApiUsers**](docs/ApiUserApi.md#getApiUsers) | **GET** /management/api_users | Get API Keys
*ApiUserApi* | [**issueApiUserPairingToken**](docs/ApiUserApi.md#issueApiUserPairingToken) | **POST** /management/api_users/{userId}/pairing_token | Issue API user pairing token
*ApprovalsApi* | [**approveApproval**](docs/ApprovalsApi.md#approveApproval) | **POST** /approvals/{requestId}/approve | Approve an approval request
*ApprovalsApi* | [**createApprovalKey**](docs/ApprovalsApi.md#createApprovalKey) | **POST** /management/api_users/{userId}/approval_keys | Register an approval key
*ApprovalsApi* | [**deleteApprovalKey**](docs/ApprovalsApi.md#deleteApprovalKey) | **DELETE** /management/api_users/{userId}/approval_keys/{keyId} | Delete an approval key
*ApprovalsApi* | [**getApprovalById**](docs/ApprovalsApi.md#getApprovalById) | **GET** /approvals/{requestId} | Get a single approval request
*ApprovalsApi* | [**getApprovalKeys**](docs/ApprovalsApi.md#getApprovalKeys) | **GET** /management/api_users/{userId}/approval_keys | List approval keys
*ApprovalsApi* | [**getApprovals**](docs/ApprovalsApi.md#getApprovals) | **GET** /approvals | List approval requests
*ApprovalsApi* | [**rejectApproval**](docs/ApprovalsApi.md#rejectApproval) | **POST** /approvals/{requestId}/reject | Reject an approval request
*AuditLogsApi* | [**getAuditLogs**](docs/AuditLogsApi.md#getAuditLogs) | **GET** /management/audit_logs | Get audit logs
*BlockchainLinkApi* | [**activateBlockchainLinkChain**](docs/BlockchainLinkApi.md#activateBlockchainLinkChain) | **POST** /blockchain_link/blockchains/{blockchainId}/activate | Activate a blockchain (triggers activation workflow)
*BlockchainLinkApi* | [**createBlockchainLinkChain**](docs/BlockchainLinkApi.md#createBlockchainLinkChain) | **POST** /blockchain_link/blockchains | Create a new blockchain
*BlockchainLinkApi* | [**deleteBlockchainLinkChain**](docs/BlockchainLinkApi.md#deleteBlockchainLinkChain) | **DELETE** /blockchain_link/blockchains/{blockchainId} | Delete a blockchain
*BlockchainLinkApi* | [**getBlockchainLinkBillingInfo**](docs/BlockchainLinkApi.md#getBlockchainLinkBillingInfo) | **GET** /blockchain_link/blockchains/billing_info | Get tenant billing info
*BlockchainLinkApi* | [**getBlockchainLinkChain**](docs/BlockchainLinkApi.md#getBlockchainLinkChain) | **GET** /blockchain_link/blockchains/{blockchainId} | Get a blockchain by ID
*BlockchainLinkApi* | [**getBlockchainLinkTestWalletAddress**](docs/BlockchainLinkApi.md#getBlockchainLinkTestWalletAddress) | **GET** /blockchain_link/blockchains/test_wallet_address | Get the test wallet address
*BlockchainLinkApi* | [**listBlockchainLinkChains**](docs/BlockchainLinkApi.md#listBlockchainLinkChains) | **GET** /blockchain_link/blockchains | List blockchains with pagination and filtering
*BlockchainLinkApi* | [**triggerBlockchainLinkValidation**](docs/BlockchainLinkApi.md#triggerBlockchainLinkValidation) | **POST** /blockchain_link/blockchains/{blockchainId}/validate | Trigger validation workflow
*BlockchainLinkApi* | [**updateBlockchainLinkChain**](docs/BlockchainLinkApi.md#updateBlockchainLinkChain) | **PUT** /blockchain_link/blockchains/{blockchainId} | Update a blockchain
*BlockchainsAssetsApi* | [**getAsset**](docs/BlockchainsAssetsApi.md#getAsset) | **GET** /assets/{id} | Get an asset
*BlockchainsAssetsApi* | [**getBlockchain**](docs/BlockchainsAssetsApi.md#getBlockchain) | **GET** /blockchains/{id} | Get a Blockchain by ID
*BlockchainsAssetsApi* | [**getSupportedAssets**](docs/BlockchainsAssetsApi.md#getSupportedAssets) | **GET** /supported_assets | List assets (Legacy)
*BlockchainsAssetsApi* | [**listAssets**](docs/BlockchainsAssetsApi.md#listAssets) | **GET** /assets | List assets
*BlockchainsAssetsApi* | [**listBlockchains**](docs/BlockchainsAssetsApi.md#listBlockchains) | **GET** /blockchains | List blockchains
*BlockchainsAssetsApi* | [**registerNewAsset**](docs/BlockchainsAssetsApi.md#registerNewAsset) | **POST** /assets | Register an asset
*BlockchainsAssetsApi* | [**setAssetPrice**](docs/BlockchainsAssetsApi.md#setAssetPrice) | **POST** /assets/prices/{id} | Set asset price
*BlockchainsAssetsApi* | [**updateAssetUserMetadata**](docs/BlockchainsAssetsApi.md#updateAssetUserMetadata) | **PATCH** /assets/{id} | Update the user’s metadata for an asset
*CantonApi* | [**createCantonCall**](docs/CantonApi.md#createCantonCall) | **POST** /operations/canton/calls | Make a Canton call
*CantonApi* | [**getCantonActiveContracts**](docs/CantonApi.md#getCantonActiveContracts) | **POST** /operations/canton/active_contracts | Get active Canton contracts
*CantonApi* | [**respondToCantonOffer**](docs/CantonApi.md#respondToCantonOffer) | **POST** /operations/canton/offers/{offerId}/responses | Answer an offer
*ComplianceApi* | [**activateArsConfig**](docs/ComplianceApi.md#activateArsConfig) | **POST** /screening/ars/config/activate | Activate ARS (Address Registry Screening)
*ComplianceApi* | [**activateByorkConfig**](docs/ComplianceApi.md#activateByorkConfig) | **POST** /screening/byork/config/activate | Activate BYORK Light
*ComplianceApi* | [**addAddressRegistryVaultOptOuts**](docs/ComplianceApi.md#addAddressRegistryVaultOptOuts) | **POST** /address_registry/vaults | Add vault accounts to the address registry opt-out list
*ComplianceApi* | [**assignVaultsToLegalEntity**](docs/ComplianceApi.md#assignVaultsToLegalEntity) | **POST** /legal_entities/{legalEntityId}/vaults | Assign vault accounts to a legal entity
*ComplianceApi* | [**createAddressRegistryProofOfOwnership**](docs/ComplianceApi.md#createAddressRegistryProofOfOwnership) | **POST** /address_registry/proof_of_ownership_exports | Create a Proof of Ownership PDF for an address
*ComplianceApi* | [**createCounterpartyGroup**](docs/ComplianceApi.md#createCounterpartyGroup) | **POST** /counterparty_groups | Create a counterparty group
*ComplianceApi* | [**deactivateArsConfig**](docs/ComplianceApi.md#deactivateArsConfig) | **POST** /screening/ars/config/deactivate | Deactivate ARS (Address Registry Screening)
*ComplianceApi* | [**deactivateByorkConfig**](docs/ComplianceApi.md#deactivateByorkConfig) | **POST** /screening/byork/config/deactivate | Deactivate BYORK Light
*ComplianceApi* | [**deleteCounterpartyGroup**](docs/ComplianceApi.md#deleteCounterpartyGroup) | **DELETE** /counterparty_groups/{groupId} | Delete a counterparty group
*ComplianceApi* | [**deleteLegalEntity**](docs/ComplianceApi.md#deleteLegalEntity) | **DELETE** /legal_entities/{legalEntityId} | Delete a legal entity
*ComplianceApi* | [**getAddressRegistryCustomerParticipationStatus**](docs/ComplianceApi.md#getAddressRegistryCustomerParticipationStatus) | **GET** /address_registry/customer | Get your customer&#39;s address registry default
*ComplianceApi* | [**getAddressRegistryTenantParticipationStatus**](docs/ComplianceApi.md#getAddressRegistryTenantParticipationStatus) | **GET** /address_registry/tenant | Get address registry status for this workspace
*ComplianceApi* | [**getAddressRegistryVaultOptOut**](docs/ComplianceApi.md#getAddressRegistryVaultOptOut) | **GET** /address_registry/vaults/{vaultAccountId} | Get whether a vault account is opted out of the address registry
*ComplianceApi* | [**getAmlPostScreeningPolicy**](docs/ComplianceApi.md#getAmlPostScreeningPolicy) | **GET** /screening/aml/post_screening_policy | AML - View Post-Screening Policy
*ComplianceApi* | [**getAmlScreeningPolicy**](docs/ComplianceApi.md#getAmlScreeningPolicy) | **GET** /screening/aml/screening_policy | AML - View Screening Policy
*ComplianceApi* | [**getByorkConfig**](docs/ComplianceApi.md#getByorkConfig) | **GET** /screening/byork/config | Get BYORK Light configuration
*ComplianceApi* | [**getByorkVerdict**](docs/ComplianceApi.md#getByorkVerdict) | **GET** /screening/byork/verdict | Get BYORK Light verdict
*ComplianceApi* | [**getCounterpartyGroup**](docs/ComplianceApi.md#getCounterpartyGroup) | **GET** /counterparty_groups/{groupId} | Get a counterparty group
*ComplianceApi* | [**getLegalEntity**](docs/ComplianceApi.md#getLegalEntity) | **GET** /legal_entities/{legalEntityId} | Get a legal entity
*ComplianceApi* | [**getLegalEntityForAddress**](docs/ComplianceApi.md#getLegalEntityForAddress) | **GET** /address_registry/legal_entities/{address} | Look up legal entity by blockchain address
*ComplianceApi* | [**getPostScreeningPolicy**](docs/ComplianceApi.md#getPostScreeningPolicy) | **GET** /screening/travel_rule/post_screening_policy | Travel Rule - View Post-Screening Policy
*ComplianceApi* | [**getScreeningFullDetails**](docs/ComplianceApi.md#getScreeningFullDetails) | **GET** /screening/transaction/{txId} | Provides all the compliance details for the given screened transaction.
*ComplianceApi* | [**getScreeningPolicy**](docs/ComplianceApi.md#getScreeningPolicy) | **GET** /screening/travel_rule/screening_policy | Travel Rule - View Screening Policy
*ComplianceApi* | [**listAddressRegistryVaultOptOuts**](docs/ComplianceApi.md#listAddressRegistryVaultOptOuts) | **GET** /address_registry/vaults | List vault-level address registry opt-outs (paginated)
*ComplianceApi* | [**listCounterpartyGroups**](docs/ComplianceApi.md#listCounterpartyGroups) | **GET** /counterparty_groups | List counterparty groups
*ComplianceApi* | [**listLegalEntities**](docs/ComplianceApi.md#listLegalEntities) | **GET** /legal_entities | List legal entities (Paginated)
*ComplianceApi* | [**listVaultsForLegalEntity**](docs/ComplianceApi.md#listVaultsForLegalEntity) | **GET** /legal_entities/{legalEntityId}/vaults | List vault accounts for a legal entity (Paginated)
*ComplianceApi* | [**optInAddressRegistryCustomer**](docs/ComplianceApi.md#optInAddressRegistryCustomer) | **POST** /address_registry/customer | Opt your customer in to the address registry
*ComplianceApi* | [**optInAddressRegistryTenant**](docs/ComplianceApi.md#optInAddressRegistryTenant) | **POST** /address_registry/tenant | Opt this workspace in to the address registry
*ComplianceApi* | [**optOutAddressRegistryCustomer**](docs/ComplianceApi.md#optOutAddressRegistryCustomer) | **DELETE** /address_registry/customer | Opt your customer out of the address registry
*ComplianceApi* | [**optOutAddressRegistryTenant**](docs/ComplianceApi.md#optOutAddressRegistryTenant) | **DELETE** /address_registry/tenant | Opt this workspace out of the address registry
*ComplianceApi* | [**registerLegalEntity**](docs/ComplianceApi.md#registerLegalEntity) | **POST** /legal_entities | Register a new legal entity
*ComplianceApi* | [**removeAddressRegistryVaultOptOut**](docs/ComplianceApi.md#removeAddressRegistryVaultOptOut) | **DELETE** /address_registry/vaults/{vaultAccountId} | Remove a single vault account from the address registry opt-out list
*ComplianceApi* | [**removeAllAddressRegistryVaultOptOuts**](docs/ComplianceApi.md#removeAllAddressRegistryVaultOptOuts) | **DELETE** /address_registry/vaults | Remove all vault-level address registry opt-outs for the workspace
*ComplianceApi* | [**rescreenRejectedTransaction**](docs/ComplianceApi.md#rescreenRejectedTransaction) | **POST** /screening/transaction/{txId}/rescreen | Rescreen a rejected transaction
*ComplianceApi* | [**retryRejectedTransactionBypassScreeningChecks**](docs/ComplianceApi.md#retryRejectedTransactionBypassScreeningChecks) | **POST** /screening/transaction/{txId}/bypass_screening_policy | Bypass Screening Policy
*ComplianceApi* | [**setAmlVerdict**](docs/ComplianceApi.md#setAmlVerdict) | **POST** /screening/aml/verdict/manual | Set AML Verdict (BYORK Super Light)
*ComplianceApi* | [**setByorkTimeouts**](docs/ComplianceApi.md#setByorkTimeouts) | **PUT** /screening/byork/config/timeouts | Set BYORK Light timeouts
*ComplianceApi* | [**setByorkVerdict**](docs/ComplianceApi.md#setByorkVerdict) | **POST** /screening/byork/verdict | Set BYORK Light verdict
*ComplianceApi* | [**updateAmlScreeningConfiguration**](docs/ComplianceApi.md#updateAmlScreeningConfiguration) | **PUT** /screening/aml/policy_configuration | Update AML Configuration
*ComplianceApi* | [**updateCounterpartyGroup**](docs/ComplianceApi.md#updateCounterpartyGroup) | **PATCH** /counterparty_groups/{groupId} | Update a counterparty group
*ComplianceApi* | [**updateLegalEntity**](docs/ComplianceApi.md#updateLegalEntity) | **PUT** /legal_entities/{legalEntityId} | Update legal entity
*ComplianceApi* | [**updateScreeningConfiguration**](docs/ComplianceApi.md#updateScreeningConfiguration) | **PUT** /screening/configurations | Tenant - Screening Configuration
*ComplianceApi* | [**updateTravelRuleConfig**](docs/ComplianceApi.md#updateTravelRuleConfig) | **PUT** /screening/travel_rule/policy_configuration | Update Travel Rule Configuration
*ComplianceApi* | [**verifyAddressRegistryProofOfOwnership**](docs/ComplianceApi.md#verifyAddressRegistryProofOfOwnership) | **POST** /address_registry/proof_of_ownership_exports/verify | Verify a Proof of Ownership export
*ComplianceOrchestratorApi* | [**getScreeningResult**](docs/ComplianceOrchestratorApi.md#getScreeningResult) | **GET** /compliance/orchestrator/screenings/{screeningId} | Get a Compliance Orchestrator screening&#39;s result
*ComplianceOrchestratorApi* | [**getWorkflow**](docs/ComplianceOrchestratorApi.md#getWorkflow) | **GET** /compliance/orchestrator/workflows/{workflowId} | Get a Compliance Orchestrator workflow
*ComplianceOrchestratorApi* | [**triggerScreening**](docs/ComplianceOrchestratorApi.md#triggerScreening) | **POST** /compliance/orchestrator/screenings | Trigger a Compliance Orchestrator screening
*ComplianceOrchestratorApi* | [**updateWorkflowStatus**](docs/ComplianceOrchestratorApi.md#updateWorkflowStatus) | **PATCH** /compliance/orchestrator/workflows/{workflowId}/status | Update a Compliance Orchestrator workflow&#39;s status
*ComplianceScreeningConfigurationApi* | [**getAmlScreeningConfiguration**](docs/ComplianceScreeningConfigurationApi.md#getAmlScreeningConfiguration) | **GET** /screening/aml/policy_configuration | Get AML Screening Policy Configuration
*ComplianceScreeningConfigurationApi* | [**getScreeningConfiguration**](docs/ComplianceScreeningConfigurationApi.md#getScreeningConfiguration) | **GET** /screening/travel_rule/policy_configuration | Get Travel Rule Screening Policy Configuration
*ConnectedAccountsApi* | [**addConnectedAccount**](docs/ConnectedAccountsApi.md#addConnectedAccount) | **POST** /connected_accounts | Add a connected account
*ConnectedAccountsApi* | [**disconnectConnectedAccount**](docs/ConnectedAccountsApi.md#disconnectConnectedAccount) | **DELETE** /connected_accounts/{accountId} | Disconnect connected account
*ConnectedAccountsApi* | [**getConnectedAccount**](docs/ConnectedAccountsApi.md#getConnectedAccount) | **GET** /connected_accounts/{accountId} | Get connected account
*ConnectedAccountsApi* | [**getConnectedAccountAllowlist**](docs/ConnectedAccountsApi.md#getConnectedAccountAllowlist) | **GET** /connected_accounts/{accountId}/allowlist | Get allowlist for connected account
*ConnectedAccountsApi* | [**getConnectedAccountAllowlistEntry**](docs/ConnectedAccountsApi.md#getConnectedAccountAllowlistEntry) | **GET** /connected_accounts/{accountId}/allowlist/{allowlistId} | Get a single allowlist entry for a connected account
*ConnectedAccountsApi* | [**getConnectedAccountBalances**](docs/ConnectedAccountsApi.md#getConnectedAccountBalances) | **GET** /connected_accounts/{accountId}/balances | Get balances for an account
*ConnectedAccountsApi* | [**getConnectedAccountRates**](docs/ConnectedAccountsApi.md#getConnectedAccountRates) | **GET** /connected_accounts/{accountId}/rates | Get exchange rates for an account
*ConnectedAccountsApi* | [**getConnectedAccountTradingPairs**](docs/ConnectedAccountsApi.md#getConnectedAccountTradingPairs) | **GET** /connected_accounts/{accountId}/manifest/capabilities/trading/pairs | Get supported trading pairs for an account
*ConnectedAccountsApi* | [**getConnectedAccounts**](docs/ConnectedAccountsApi.md#getConnectedAccounts) | **GET** /connected_accounts | Get connected accounts
*ConnectedAccountsApi* | [**getConnectedAccountsCredentialsPublicKey**](docs/ConnectedAccountsApi.md#getConnectedAccountsCredentialsPublicKey) | **GET** /connected_accounts/credentials/public_key | Get public key to encrypt connected account credentials
*ConnectedAccountsApi* | [**renameConnectedAccount**](docs/ConnectedAccountsApi.md#renameConnectedAccount) | **POST** /connected_accounts/{accountId}/rename | Rename Connected Account
*ConnectedAccountsApi* | [**syncConnectedAccountAllowlist**](docs/ConnectedAccountsApi.md#syncConnectedAccountAllowlist) | **POST** /connected_accounts/{accountId}/allowlist/sync | Sync allowlist for connected account
*ConnectedAccountsApi* | [**updateConnectedAccountCredentials**](docs/ConnectedAccountsApi.md#updateConnectedAccountCredentials) | **POST** /connected_accounts/{accountId}/credentials | Update connected account credentials
*ConsoleUserApi* | [**createConsoleUser**](docs/ConsoleUserApi.md#createConsoleUser) | **POST** /management/users | Create console user
*ConsoleUserApi* | [**deleteConsoleUser**](docs/ConsoleUserApi.md#deleteConsoleUser) | **DELETE** /management/users/{id} | Request deletion of a console user
*ConsoleUserApi* | [**getConsoleUsers**](docs/ConsoleUserApi.md#getConsoleUsers) | **GET** /management/users | Get console users
*ContactsApi* | [**getContacts**](docs/ContactsApi.md#getContacts) | **GET** /contacts | List contacts
*ContractInteractionsApi* | [**decodeContractData**](docs/ContractInteractionsApi.md#decodeContractData) | **POST** /contract_interactions/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/decode | Decode a function call data, error, or event log
*ContractInteractionsApi* | [**getContractAddress**](docs/ContractInteractionsApi.md#getContractAddress) | **GET** /contract_interactions/base_asset_id/{baseAssetId}/tx_hash/{txHash} | Get contract address by transaction hash
*ContractInteractionsApi* | [**getDeployedContractAbi**](docs/ContractInteractionsApi.md#getDeployedContractAbi) | **GET** /contract_interactions/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/functions | Return deployed contract&#39;s ABI
*ContractInteractionsApi* | [**getTransactionReceipt**](docs/ContractInteractionsApi.md#getTransactionReceipt) | **GET** /contract_interactions/base_asset_id/{baseAssetId}/tx_hash/{txHash}/receipt | Get transaction receipt
*ContractInteractionsApi* | [**readCallFunction**](docs/ContractInteractionsApi.md#readCallFunction) | **POST** /contract_interactions/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/functions/read | Call a read function on a deployed contract
*ContractInteractionsApi* | [**writeCallFunction**](docs/ContractInteractionsApi.md#writeCallFunction) | **POST** /contract_interactions/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/functions/write | Call a write function on a deployed contract
*ContractTemplatesApi* | [**deleteContractTemplateById**](docs/ContractTemplatesApi.md#deleteContractTemplateById) | **DELETE** /tokenization/templates/{contractTemplateId} | Delete a contract template by id
*ContractTemplatesApi* | [**deployContract**](docs/ContractTemplatesApi.md#deployContract) | **POST** /tokenization/templates/{contractTemplateId}/deploy | Deploy contract
*ContractTemplatesApi* | [**getConstructorByContractTemplateId**](docs/ContractTemplatesApi.md#getConstructorByContractTemplateId) | **GET** /tokenization/templates/{contractTemplateId}/constructor | Return contract template&#39;s constructor
*ContractTemplatesApi* | [**getContractTemplateById**](docs/ContractTemplatesApi.md#getContractTemplateById) | **GET** /tokenization/templates/{contractTemplateId} | Return contract template by id
*ContractTemplatesApi* | [**getContractTemplates**](docs/ContractTemplatesApi.md#getContractTemplates) | **GET** /tokenization/templates | List all contract templates
*ContractTemplatesApi* | [**getFunctionAbiByContractTemplateId**](docs/ContractTemplatesApi.md#getFunctionAbiByContractTemplateId) | **GET** /tokenization/templates/{contractTemplateId}/function | Return contract template&#39;s function
*ContractTemplatesApi* | [**getSupportedBlockchainsByTemplateId**](docs/ContractTemplatesApi.md#getSupportedBlockchainsByTemplateId) | **GET** /tokenization/templates/{contractTemplateId}/supported_blockchains | Get supported blockchains for the template
*ContractTemplatesApi* | [**uploadContractTemplate**](docs/ContractTemplatesApi.md#uploadContractTemplate) | **POST** /tokenization/templates | Upload contract template
*ContractsApi* | [**addContractAsset**](docs/ContractsApi.md#addContractAsset) | **POST** /contracts/{contractId}/{assetId} | Add an asset to a whitelisted contract
*ContractsApi* | [**createContract**](docs/ContractsApi.md#createContract) | **POST** /contracts | Add a contract
*ContractsApi* | [**deleteContract**](docs/ContractsApi.md#deleteContract) | **DELETE** /contracts/{contractId} | Delete a contract
*ContractsApi* | [**deleteContractAsset**](docs/ContractsApi.md#deleteContractAsset) | **DELETE** /contracts/{contractId}/{assetId} | Delete an asset from a whitelisted contract
*ContractsApi* | [**getContract**](docs/ContractsApi.md#getContract) | **GET** /contracts/{contractId} | Find a Specific Whitelisted Contract
*ContractsApi* | [**getContractAsset**](docs/ContractsApi.md#getContractAsset) | **GET** /contracts/{contractId}/{assetId} | Find a whitelisted contract&#39;s asset
*ContractsApi* | [**getContracts**](docs/ContractsApi.md#getContracts) | **GET** /contracts | List Whitelisted Contracts
*CosignersApi* | [**addCosigner**](docs/CosignersApi.md#addCosigner) | **POST** /cosigners | Add cosigner
*CosignersApi* | [**getCosigner**](docs/CosignersApi.md#getCosigner) | **GET** /cosigners/{cosignerId} | Get cosigner
*CosignersApi* | [**getCosignerApiUser**](docs/CosignersApi.md#getCosignerApiUser) | **GET** /cosigners/{cosignerId}/api_users/{apiUserId} | Get API user
*CosignersApi* | [**getCosignerApiUserRequestStatus**](docs/CosignersApi.md#getCosignerApiUserRequestStatus) | **GET** /cosigners/{cosignerId}/api_users/{apiUserId}/{requestId} | Get API user request status
*CosignersApi* | [**getCosignerApiUsers**](docs/CosignersApi.md#getCosignerApiUsers) | **GET** /cosigners/{cosignerId}/api_users | Get all API users
*CosignersApi* | [**getCosignerVersion**](docs/CosignersApi.md#getCosignerVersion) | **GET** /cosigners/{cosignerId}/version | Get cosigner version
*CosignersApi* | [**getCosigners**](docs/CosignersApi.md#getCosigners) | **GET** /cosigners | Get all cosigners
*CosignersApi* | [**pairCosignerApiUser**](docs/CosignersApi.md#pairCosignerApiUser) | **PUT** /cosigners/{cosignerId}/api_users/{apiUserId} | Pair API user
*CosignersApi* | [**renameCosigner**](docs/CosignersApi.md#renameCosigner) | **PATCH** /cosigners/{cosignerId} | Rename cosigner
*CosignersApi* | [**unpairCosignerApiUser**](docs/CosignersApi.md#unpairCosignerApiUser) | **DELETE** /cosigners/{cosignerId}/api_users/{apiUserId} | Unpair API user
*CosignersApi* | [**updateCosignerApiUserCallbackHandler**](docs/CosignersApi.md#updateCosignerApiUserCallbackHandler) | **PATCH** /cosigners/{cosignerId}/api_users/{apiUserId} | Update API user callback handler
*DeployedContractsApi* | [**addContractABI**](docs/DeployedContractsApi.md#addContractABI) | **POST** /tokenization/contracts/abi | Save contract ABI
*DeployedContractsApi* | [**fetchContractAbi**](docs/DeployedContractsApi.md#fetchContractAbi) | **POST** /tokenization/contracts/fetch_abi | Fetch the contract ABI
*DeployedContractsApi* | [**getDeployedContractByAddress**](docs/DeployedContractsApi.md#getDeployedContractByAddress) | **GET** /tokenization/contracts/{assetId}/{contractAddress} | Return deployed contract data
*DeployedContractsApi* | [**getDeployedContractById**](docs/DeployedContractsApi.md#getDeployedContractById) | **GET** /tokenization/contracts/{id} | Return deployed contract data by id
*DeployedContractsApi* | [**getDeployedContracts**](docs/DeployedContractsApi.md#getDeployedContracts) | **GET** /tokenization/contracts | List deployed contracts data
*EarnApi* | [**approveTermsOfService**](docs/EarnApi.md#approveTermsOfService) | **POST** /earn/providers/approve_terms_of_service | Approve earn provider terms of service
*EarnApi* | [**createEarnAction**](docs/EarnApi.md#createEarnAction) | **POST** /earn/actions | Create and execute a lending action (deposit or withdraw)
*EarnApi* | [**getEarnAction**](docs/EarnApi.md#getEarnAction) | **GET** /earn/actions/{id} | Get a single earn lending action
*EarnApi* | [**getEarnActions**](docs/EarnApi.md#getEarnActions) | **GET** /earn/actions | List earn lending actions
*EarnApi* | [**getEarnOpportunities**](docs/EarnApi.md#getEarnOpportunities) | **GET** /earn/opportunities | Get list of earn opportunities
*EarnApi* | [**getEarnPositions**](docs/EarnApi.md#getEarnPositions) | **GET** /earn/positions | Get list of earn positions
*EarnApi* | [**getEarnProviders**](docs/EarnApi.md#getEarnProviders) | **GET** /earn/providers | Get list of earn providers
*EmbeddedWalletsApi* | [**addEmbeddedWalletAsset**](docs/EmbeddedWalletsApi.md#addEmbeddedWalletAsset) | **POST** /ncw/wallets/{walletId}/accounts/{accountId}/assets/{assetId} | Add asset to account
*EmbeddedWalletsApi* | [**assignEmbeddedWallet**](docs/EmbeddedWalletsApi.md#assignEmbeddedWallet) | **POST** /ncw/wallets/{walletId}/assign | Assign a wallet
*EmbeddedWalletsApi* | [**createEmbeddedWallet**](docs/EmbeddedWalletsApi.md#createEmbeddedWallet) | **POST** /ncw/wallets | Create a new wallet
*EmbeddedWalletsApi* | [**createEmbeddedWalletAccount**](docs/EmbeddedWalletsApi.md#createEmbeddedWalletAccount) | **POST** /ncw/wallets/{walletId}/accounts | Create a new account
*EmbeddedWalletsApi* | [**getEmbeddedWallet**](docs/EmbeddedWalletsApi.md#getEmbeddedWallet) | **GET** /ncw/wallets/{walletId} | Get a wallet
*EmbeddedWalletsApi* | [**getEmbeddedWalletAccount**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletAccount) | **GET** /ncw/wallets/{walletId}/accounts/{accountId} | Get a account
*EmbeddedWalletsApi* | [**getEmbeddedWalletAddresses**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletAddresses) | **GET** /ncw/wallets/{walletId}/accounts/{accountId}/assets/{assetId}/addresses | Retrieve asset addresses
*EmbeddedWalletsApi* | [**getEmbeddedWalletAsset**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletAsset) | **GET** /ncw/wallets/{walletId}/accounts/{accountId}/assets/{assetId} | Retrieve asset
*EmbeddedWalletsApi* | [**getEmbeddedWalletAssetBalance**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletAssetBalance) | **GET** /ncw/wallets/{walletId}/accounts/{accountId}/assets/{assetId}/balance | Retrieve asset balance
*EmbeddedWalletsApi* | [**getEmbeddedWalletAssets**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletAssets) | **GET** /ncw/wallets/{walletId}/accounts/{accountId}/assets | Retrieve assets
*EmbeddedWalletsApi* | [**getEmbeddedWalletDevice**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletDevice) | **GET** /ncw/wallets/{walletId}/devices/{deviceId} | Get Embedded Wallet Device
*EmbeddedWalletsApi* | [**getEmbeddedWalletDeviceSetupState**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletDeviceSetupState) | **GET** /ncw/wallets/{walletId}/devices/{deviceId}/setup_status | Get device key setup state
*EmbeddedWalletsApi* | [**getEmbeddedWalletDevicesPaginated**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletDevicesPaginated) | **GET** /ncw/wallets/{walletId}/devices_paginated | Get registered devices - paginated
*EmbeddedWalletsApi* | [**getEmbeddedWalletLatestBackup**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletLatestBackup) | **GET** /ncw/wallets/{walletId}/backup/latest | Get wallet Latest Backup details
*EmbeddedWalletsApi* | [**getEmbeddedWalletPublicKeyInfoForAddress**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletPublicKeyInfoForAddress) | **GET** /ncw/wallets/{walletId}/accounts/{accountId}/assets/{assetId}/{change}/{addressIndex}/public_key_info | Get the public key of an asset
*EmbeddedWalletsApi* | [**getEmbeddedWalletSetupStatus**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletSetupStatus) | **GET** /ncw/wallets/{walletId}/setup_status | Get wallet key setup state
*EmbeddedWalletsApi* | [**getEmbeddedWalletSupportedAssets**](docs/EmbeddedWalletsApi.md#getEmbeddedWalletSupportedAssets) | **GET** /ncw/wallets/supported_assets | Retrieve supported assets
*EmbeddedWalletsApi* | [**getEmbeddedWallets**](docs/EmbeddedWalletsApi.md#getEmbeddedWallets) | **GET** /ncw/wallets | List wallets
*EmbeddedWalletsApi* | [**getPublicKeyInfoForAddressNcw**](docs/EmbeddedWalletsApi.md#getPublicKeyInfoForAddressNcw) | **GET** /ncw/{walletId}/accounts/{accountId}/{assetId}/{change}/{addressIndex}/public_key_info | Get the public key of an asset
*EmbeddedWalletsApi* | [**getPublicKeyInfoNcw**](docs/EmbeddedWalletsApi.md#getPublicKeyInfoNcw) | **GET** /ncw/wallets/{walletId}/public_key_info | Get the public key for a derivation path
*EmbeddedWalletsApi* | [**refreshEmbeddedWalletAssetBalance**](docs/EmbeddedWalletsApi.md#refreshEmbeddedWalletAssetBalance) | **PUT** /ncw/wallets/{walletId}/accounts/{accountId}/assets/{assetId}/balance | Refresh asset balance
*EmbeddedWalletsApi* | [**updateEmbeddedWalletDeviceStatus**](docs/EmbeddedWalletsApi.md#updateEmbeddedWalletDeviceStatus) | **PATCH** /ncw/wallets/{walletId}/devices/{deviceId}/status | Update device status
*EmbeddedWalletsApi* | [**updateEmbeddedWalletStatus**](docs/EmbeddedWalletsApi.md#updateEmbeddedWalletStatus) | **PATCH** /ncw/wallets/{walletId}/status | Update wallet status
*ExchangeAccountsApi* | [**addExchangeAccount**](docs/ExchangeAccountsApi.md#addExchangeAccount) | **POST** /exchange_accounts | Add an exchange account
*ExchangeAccountsApi* | [**convertAssets**](docs/ExchangeAccountsApi.md#convertAssets) | **POST** /exchange_accounts/{exchangeAccountId}/convert | Convert exchange account funds
*ExchangeAccountsApi* | [**getExchangeAccount**](docs/ExchangeAccountsApi.md#getExchangeAccount) | **GET** /exchange_accounts/{exchangeAccountId} | Get a specific exchange account
*ExchangeAccountsApi* | [**getExchangeAccountAsset**](docs/ExchangeAccountsApi.md#getExchangeAccountAsset) | **GET** /exchange_accounts/{exchangeAccountId}/{assetId} | Get an asset for an exchange account
*ExchangeAccountsApi* | [**getExchangeAccountsCredentialsPublicKey**](docs/ExchangeAccountsApi.md#getExchangeAccountsCredentialsPublicKey) | **GET** /exchange_accounts/credentials_public_key | Get public key to encrypt exchange credentials
*ExchangeAccountsApi* | [**getPagedExchangeAccounts**](docs/ExchangeAccountsApi.md#getPagedExchangeAccounts) | **GET** /exchange_accounts/paged | List connected exchange accounts
*ExchangeAccountsApi* | [**internalTransfer**](docs/ExchangeAccountsApi.md#internalTransfer) | **POST** /exchange_accounts/{exchangeAccountId}/internal_transfer | Internal transfer for exchange accounts
*ExternalWalletsApi* | [**addAssetToExternalWallet**](docs/ExternalWalletsApi.md#addAssetToExternalWallet) | **POST** /external_wallets/{walletId}/{assetId} | Add an asset to an external wallet.
*ExternalWalletsApi* | [**createExternalWallet**](docs/ExternalWalletsApi.md#createExternalWallet) | **POST** /external_wallets | Create an external wallet
*ExternalWalletsApi* | [**deleteExternalWallet**](docs/ExternalWalletsApi.md#deleteExternalWallet) | **DELETE** /external_wallets/{walletId} | Delete an external wallet
*ExternalWalletsApi* | [**getExternalWallet**](docs/ExternalWalletsApi.md#getExternalWallet) | **GET** /external_wallets/{walletId} | Find an external wallet
*ExternalWalletsApi* | [**getExternalWalletAsset**](docs/ExternalWalletsApi.md#getExternalWalletAsset) | **GET** /external_wallets/{walletId}/{assetId} | Get an asset from an external wallet
*ExternalWalletsApi* | [**getExternalWallets**](docs/ExternalWalletsApi.md#getExternalWallets) | **GET** /external_wallets | List external wallets
*ExternalWalletsApi* | [**removeAssetFromExternalWallet**](docs/ExternalWalletsApi.md#removeAssetFromExternalWallet) | **DELETE** /external_wallets/{walletId}/{assetId} | Delete an asset from an external wallet
*ExternalWalletsApi* | [**setExternalWalletCustomerRefId**](docs/ExternalWalletsApi.md#setExternalWalletCustomerRefId) | **POST** /external_wallets/{walletId}/set_customer_ref_id | Set an AML customer reference ID for an external wallet
*FiatAccountsApi* | [**depositFundsFromLinkedDDA**](docs/FiatAccountsApi.md#depositFundsFromLinkedDDA) | **POST** /fiat_accounts/{accountId}/deposit_from_linked_dda | Deposit funds from DDA
*FiatAccountsApi* | [**getFiatAccount**](docs/FiatAccountsApi.md#getFiatAccount) | **GET** /fiat_accounts/{accountId} | Find a specific fiat account
*FiatAccountsApi* | [**getFiatAccounts**](docs/FiatAccountsApi.md#getFiatAccounts) | **GET** /fiat_accounts | List fiat accounts
*FiatAccountsApi* | [**redeemFundsToLinkedDDA**](docs/FiatAccountsApi.md#redeemFundsToLinkedDDA) | **POST** /fiat_accounts/{accountId}/redeem_to_linked_dda | Redeem funds to DDA
*GasStationsApi* | [**getGasStationByAssetId**](docs/GasStationsApi.md#getGasStationByAssetId) | **GET** /gas_station/{assetId} | Get gas station settings by asset
*GasStationsApi* | [**getGasStationInfo**](docs/GasStationsApi.md#getGasStationInfo) | **GET** /gas_station | Get gas station settings
*GasStationsApi* | [**updateGasStationConfiguration**](docs/GasStationsApi.md#updateGasStationConfiguration) | **PUT** /gas_station/configuration | Edit gas station settings
*GasStationsApi* | [**updateGasStationConfigurationByAssetId**](docs/GasStationsApi.md#updateGasStationConfigurationByAssetId) | **PUT** /gas_station/configuration/{assetId} | Edit gas station settings for an asset
*GenieApi* | [**createGenieSession**](docs/GenieApi.md#createGenieSession) | **POST** /genie/sessions | Create a Genie session
*GenieApi* | [**sendGenieMessage**](docs/GenieApi.md#sendGenieMessage) | **POST** /genie/sessions/{sessionId}/messages | Send a message to a Genie session
*InternalWalletsApi* | [**createInternalWallet**](docs/InternalWalletsApi.md#createInternalWallet) | **POST** /internal_wallets | Create an internal wallet
*InternalWalletsApi* | [**createInternalWalletAsset**](docs/InternalWalletsApi.md#createInternalWalletAsset) | **POST** /internal_wallets/{walletId}/{assetId} | Add an asset to an internal wallet
*InternalWalletsApi* | [**deleteInternalWallet**](docs/InternalWalletsApi.md#deleteInternalWallet) | **DELETE** /internal_wallets/{walletId} | Delete an internal wallet
*InternalWalletsApi* | [**deleteInternalWalletAsset**](docs/InternalWalletsApi.md#deleteInternalWalletAsset) | **DELETE** /internal_wallets/{walletId}/{assetId} | Delete a whitelisted address
*InternalWalletsApi* | [**getInternalWallet**](docs/InternalWalletsApi.md#getInternalWallet) | **GET** /internal_wallets/{walletId} | Get assets for internal wallet
*InternalWalletsApi* | [**getInternalWalletAsset**](docs/InternalWalletsApi.md#getInternalWalletAsset) | **GET** /internal_wallets/{walletId}/{assetId} | Get an asset from an internal wallet
*InternalWalletsApi* | [**getInternalWalletAssetsPaginated**](docs/InternalWalletsApi.md#getInternalWalletAssetsPaginated) | **GET** /internal_wallets/{walletId}/assets | List assets in an internal wallet (Paginated)
*InternalWalletsApi* | [**getInternalWallets**](docs/InternalWalletsApi.md#getInternalWallets) | **GET** /internal_wallets | List internal wallets
*InternalWalletsApi* | [**setCustomerRefIdForInternalWallet**](docs/InternalWalletsApi.md#setCustomerRefIdForInternalWallet) | **POST** /internal_wallets/{walletId}/set_customer_ref_id | Set an AML/KYT customer reference ID for internal wallet
*InvestApi* | [**getInvestEligibility**](docs/InvestApi.md#getInvestEligibility) | **GET** /invest/eligibility | Get list of invest eligibility verdicts
*InvestApi* | [**getInvestPosition**](docs/InvestApi.md#getInvestPosition) | **GET** /invest/positions/{positionId} | Get an invest position
*InvestApi* | [**getInvestPositions**](docs/InvestApi.md#getInvestPositions) | **GET** /invest/positions | Get list of invest positions
*InvestApi* | [**getInvestProduct**](docs/InvestApi.md#getInvestProduct) | **GET** /invest/products/{productId} | Get an invest product
*InvestApi* | [**getInvestProductNav**](docs/InvestApi.md#getInvestProductNav) | **GET** /invest/products/{productId}/nav | Get the latest net asset value of an invest product
*InvestApi* | [**getInvestProducts**](docs/InvestApi.md#getInvestProducts) | **GET** /invest/products | Get list of invest products
*InvestApi* | [**getInvestProviders**](docs/InvestApi.md#getInvestProviders) | **GET** /invest/providers | Get list of invest providers
*KeyLinkApi* | [**createBulkSigningKeys**](docs/KeyLinkApi.md#createBulkSigningKeys) | **POST** /key_link/signing_keys/bulk | Register signing keys in bulk
*KeyLinkApi* | [**createSigningKey**](docs/KeyLinkApi.md#createSigningKey) | **POST** /key_link/signing_keys | Add a new signing key
*KeyLinkApi* | [**createValidationKey**](docs/KeyLinkApi.md#createValidationKey) | **POST** /key_link/validation_keys | Add a new validation key
*KeyLinkApi* | [**disableValidationKey**](docs/KeyLinkApi.md#disableValidationKey) | **PATCH** /key_link/validation_keys/{keyId} | Disables a validation key
*KeyLinkApi* | [**getBulkSigningKeysJob**](docs/KeyLinkApi.md#getBulkSigningKeysJob) | **GET** /key_link/signing_keys/bulk/jobs/{jobId} | Get a bulk registration job
*KeyLinkApi* | [**getBulkSigningKeysJobs**](docs/KeyLinkApi.md#getBulkSigningKeysJobs) | **GET** /key_link/signing_keys/bulk/jobs | Get bulk registration jobs
*KeyLinkApi* | [**getSigningKey**](docs/KeyLinkApi.md#getSigningKey) | **GET** /key_link/signing_keys/{keyId} | Get a signing key by &#x60;keyId&#x60;
*KeyLinkApi* | [**getSigningKeysList**](docs/KeyLinkApi.md#getSigningKeysList) | **GET** /key_link/signing_keys | Get list of signing keys
*KeyLinkApi* | [**getValidationKey**](docs/KeyLinkApi.md#getValidationKey) | **GET** /key_link/validation_keys/{keyId} | Get a validation key by &#x60;keyId&#x60;
*KeyLinkApi* | [**getValidationKeysList**](docs/KeyLinkApi.md#getValidationKeysList) | **GET** /key_link/validation_keys | Get list of registered validation keys
*KeyLinkApi* | [**revokeValidationKey**](docs/KeyLinkApi.md#revokeValidationKey) | **POST** /key_link/validation_keys/{keyId}/revoke | Revokes a validation key
*KeyLinkApi* | [**setAgentId**](docs/KeyLinkApi.md#setAgentId) | **PATCH** /key_link/signing_keys/{keyId}/agent_user_id | Set agent user id
*KeyLinkApi* | [**updateSigningKey**](docs/KeyLinkApi.md#updateSigningKey) | **PATCH** /key_link/signing_keys/{keyId} | Modify the signing keyId
*KeysApi* | [**getMpcKeysList**](docs/KeysApi.md#getMpcKeysList) | **GET** /keys/mpc/list | Get list of mpc keys
*KeysApi* | [**getMpcKeysListByUser**](docs/KeysApi.md#getMpcKeysListByUser) | **GET** /keys/mpc/list/{userId} | Get list of mpc keys by &#x60;userId&#x60;
*NetworkConnectionsApi* | [**checkThirdPartyRouting**](docs/NetworkConnectionsApi.md#checkThirdPartyRouting) | **GET** /network_connections/{connectionId}/is_third_party_routing/{assetType} | Retrieve third-party network routing validation
*NetworkConnectionsApi* | [**createNetworkConnection**](docs/NetworkConnectionsApi.md#createNetworkConnection) | **POST** /network_connections | Create a new network connection
*NetworkConnectionsApi* | [**createNetworkId**](docs/NetworkConnectionsApi.md#createNetworkId) | **POST** /network_ids | Creates a new Network ID
*NetworkConnectionsApi* | [**deleteNetworkConnection**](docs/NetworkConnectionsApi.md#deleteNetworkConnection) | **DELETE** /network_connections/{connectionId} | Delete a network connection by ID
*NetworkConnectionsApi* | [**deleteNetworkId**](docs/NetworkConnectionsApi.md#deleteNetworkId) | **DELETE** /network_ids/{networkId} | Delete specific network ID.
*NetworkConnectionsApi* | [**getNetwork**](docs/NetworkConnectionsApi.md#getNetwork) | **GET** /network_connections/{connectionId} | Get a network connection
*NetworkConnectionsApi* | [**getNetworkConnections**](docs/NetworkConnectionsApi.md#getNetworkConnections) | **GET** /network_connections | List network connections
*NetworkConnectionsApi* | [**getNetworkId**](docs/NetworkConnectionsApi.md#getNetworkId) | **GET** /network_ids/{networkId} | Return specific network ID.
*NetworkConnectionsApi* | [**getNetworkIds**](docs/NetworkConnectionsApi.md#getNetworkIds) | **GET** /network_ids | Get all network IDs
*NetworkConnectionsApi* | [**getRoutingPolicyAssetGroups**](docs/NetworkConnectionsApi.md#getRoutingPolicyAssetGroups) | **GET** /network_ids/routing_policy_asset_groups | Return all enabled routing policy asset groups
*NetworkConnectionsApi* | [**searchNetworkIds**](docs/NetworkConnectionsApi.md#searchNetworkIds) | **GET** /network_ids/search | Get both local IDs and discoverable remote IDs
*NetworkConnectionsApi* | [**setNetworkIdDiscoverability**](docs/NetworkConnectionsApi.md#setNetworkIdDiscoverability) | **PATCH** /network_ids/{networkId}/set_discoverability | Update network ID&#39;s discoverability.
*NetworkConnectionsApi* | [**setNetworkIdName**](docs/NetworkConnectionsApi.md#setNetworkIdName) | **PATCH** /network_ids/{networkId}/set_name | Update network ID&#39;s name.
*NetworkConnectionsApi* | [**setNetworkIdRoutingPolicy**](docs/NetworkConnectionsApi.md#setNetworkIdRoutingPolicy) | **PATCH** /network_ids/{networkId}/set_routing_policy | Update network id routing policy.
*NetworkConnectionsApi* | [**setRoutingPolicy**](docs/NetworkConnectionsApi.md#setRoutingPolicy) | **PATCH** /network_connections/{connectionId}/set_routing_policy | Update network connection routing policy.
*NftsApi* | [**getNFT**](docs/NftsApi.md#getNFT) | **GET** /nfts/tokens/{id} | List token data by ID
*NftsApi* | [**getNFTs**](docs/NftsApi.md#getNFTs) | **GET** /nfts/tokens | List tokens by IDs
*NftsApi* | [**getOwnershipTokens**](docs/NftsApi.md#getOwnershipTokens) | **GET** /nfts/ownership/tokens | List all owned tokens (paginated)
*NftsApi* | [**listOwnedCollections**](docs/NftsApi.md#listOwnedCollections) | **GET** /nfts/ownership/collections | List owned collections (paginated)
*NftsApi* | [**listOwnedTokens**](docs/NftsApi.md#listOwnedTokens) | **GET** /nfts/ownership/assets | List all distinct owned tokens (paginated)
*NftsApi* | [**refreshNFTMetadata**](docs/NftsApi.md#refreshNFTMetadata) | **PUT** /nfts/tokens/{id} | Refresh token metadata
*NftsApi* | [**updateOwnershipTokens**](docs/NftsApi.md#updateOwnershipTokens) | **PUT** /nfts/ownership/tokens | Refresh vault account tokens
*NftsApi* | [**updateTokenOwnershipStatus**](docs/NftsApi.md#updateTokenOwnershipStatus) | **PUT** /nfts/ownership/tokens/{id}/status | Update token ownership status
*NftsApi* | [**updateTokensOwnershipSpam**](docs/NftsApi.md#updateTokensOwnershipSpam) | **PUT** /nfts/ownership/tokens/spam | Update tokens ownership spam property
*NftsApi* | [**updateTokensOwnershipStatus**](docs/NftsApi.md#updateTokensOwnershipStatus) | **PUT** /nfts/ownership/tokens/status | Update tokens ownership status
*OffExchangesApi* | [**addOffExchange**](docs/OffExchangesApi.md#addOffExchange) | **POST** /off_exchange/add | Add Collateral
*OffExchangesApi* | [**getOffExchangeCollateralAccounts**](docs/OffExchangesApi.md#getOffExchangeCollateralAccounts) | **GET** /off_exchange/collateral_accounts/{mainExchangeAccountId} | Find a specific collateral exchange account
*OffExchangesApi* | [**getOffExchangeSettlementTransactions**](docs/OffExchangesApi.md#getOffExchangeSettlementTransactions) | **GET** /off_exchange/settlements/transactions | Get Settlements Transactions
*OffExchangesApi* | [**removeOffExchange**](docs/OffExchangesApi.md#removeOffExchange) | **POST** /off_exchange/remove | Remove Collateral
*OffExchangesApi* | [**settleOffExchangeTrades**](docs/OffExchangesApi.md#settleOffExchangeTrades) | **POST** /off_exchange/settlements/trader | Create Settlement for a Trader
*OnchainDataApi* | [**getAccessRegistryCurrentState**](docs/OnchainDataApi.md#getAccessRegistryCurrentState) | **GET** /onchain_data/base_asset_id/{baseAssetId}/access_registry_address/{accessRegistryAddress}/list | Get the current state of addresses in an access registry
*OnchainDataApi* | [**getAccessRegistrySummary**](docs/OnchainDataApi.md#getAccessRegistrySummary) | **GET** /onchain_data/base_asset_id/{baseAssetId}/access_registry_address/{accessRegistryAddress}/summary | Summary of access registry state
*OnchainDataApi* | [**getActiveRolesForContract**](docs/OnchainDataApi.md#getActiveRolesForContract) | **GET** /onchain_data/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/roles | List of active roles for a given contract address and base asset ID
*OnchainDataApi* | [**getContractBalanceHistory**](docs/OnchainDataApi.md#getContractBalanceHistory) | **GET** /onchain_data/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/account_address/{accountAddress}/balance_history | Get historical balance data for a specific account in a contract
*OnchainDataApi* | [**getContractBalancesSummary**](docs/OnchainDataApi.md#getContractBalancesSummary) | **GET** /onchain_data/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/summary | Get summary for the token contract
*OnchainDataApi* | [**getContractTotalSupply**](docs/OnchainDataApi.md#getContractTotalSupply) | **GET** /onchain_data/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/total_supply | Get historical total supply data for a contract
*OnchainDataApi* | [**getLatestBalancesForContract**](docs/OnchainDataApi.md#getLatestBalancesForContract) | **GET** /onchain_data/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/balances | Get latest balances for all addresses holding tokens from a contract
*OnchainDataApi* | [**getOnchainTransactions**](docs/OnchainDataApi.md#getOnchainTransactions) | **GET** /onchain_data/base_asset_id/{baseAssetId}/contract_address/{contractAddress}/transactions | Fetch onchain transactions for a contract
*OtaApi* | [**getOtaStatus**](docs/OtaApi.md#getOtaStatus) | **GET** /management/ota | Returns current OTA status
*OtaApi* | [**setOtaStatus**](docs/OtaApi.md#setOtaStatus) | **PUT** /management/ota | Enable or disable transactions to OTA
*PaymentsPayoutApi* | [**createPayout**](docs/PaymentsPayoutApi.md#createPayout) | **POST** /payments/payout | Create a payout instruction set
*PaymentsPayoutApi* | [**executePayoutAction**](docs/PaymentsPayoutApi.md#executePayoutAction) | **POST** /payments/payout/{payoutId}/actions/execute | Execute a payout instruction set
*PaymentsPayoutApi* | [**getPayout**](docs/PaymentsPayoutApi.md#getPayout) | **GET** /payments/payout/{payoutId} | Get the status of a payout instruction set
*PolicyEditorV2Api* | [**getActivePolicy**](docs/PolicyEditorV2Api.md#getActivePolicy) | **GET** /policy/active_policy | Get the active policy and its validation by policy type
*PolicyEditorV2Api* | [**getDraft**](docs/PolicyEditorV2Api.md#getDraft) | **GET** /policy/draft | Get the active draft by policy type
*PolicyEditorV2Api* | [**getDraftReadOnly**](docs/PolicyEditorV2Api.md#getDraftReadOnly) | **GET** /policy/draft/read_only | Get the current draft without starting an edit session
*PolicyEditorV2Api* | [**getPolicyRuleQuota**](docs/PolicyEditorV2Api.md#getPolicyRuleQuota) | **POST** /policy/rules/quota | Calculate the AOT quota for a policy rule
*PolicyEditorV2Api* | [**publishDraft**](docs/PolicyEditorV2Api.md#publishDraft) | **POST** /policy/draft | Send publish request for a certain draft id
*PolicyEditorV2Api* | [**updateDraft**](docs/PolicyEditorV2Api.md#updateDraft) | **PUT** /policy/draft | Update the draft with a new set of rules by policy types
*ReportsApi* | [**createReport**](docs/ReportsApi.md#createReport) | **POST** /reports | Create a report
*ReportsApi* | [**getReport**](docs/ReportsApi.md#getReport) | **GET** /reports/{reportId} | Get report status
*ReportsApi* | [**listReports**](docs/ReportsApi.md#listReports) | **GET** /reports | List reports
*ResetDeviceApi* | [**resetDevice**](docs/ResetDeviceApi.md#resetDevice) | **POST** /management/users/{id}/reset_device | Resets device
*SecurityPostureManagementApi* | [**getSecurityFindingById**](docs/SecurityPostureManagementApi.md#getSecurityFindingById) | **GET** /security/fspm/findings/{id} | Get a FSPM security finding by ID
*SecurityPostureManagementApi* | [**getSecurityFindings**](docs/SecurityPostureManagementApi.md#getSecurityFindings) | **GET** /security/fspm/findings | Get FSPM security findings
*SecurityPostureManagementApi* | [**updateSecurityFindingById**](docs/SecurityPostureManagementApi.md#updateSecurityFindingById) | **PATCH** /security/fspm/findings/{id} | Update a FSPM security finding by ID
*SmartTransferApi* | [**approveDvPTicketTerm**](docs/SmartTransferApi.md#approveDvPTicketTerm) | **PUT** /smart_transfers/{ticketId}/terms/{termId}/dvp/approve | Set funding source and approval
*SmartTransferApi* | [**cancelTicket**](docs/SmartTransferApi.md#cancelTicket) | **PUT** /smart-transfers/{ticketId}/cancel | Cancel Ticket
*SmartTransferApi* | [**createTicket**](docs/SmartTransferApi.md#createTicket) | **POST** /smart-transfers | Create Ticket
*SmartTransferApi* | [**createTicketTerm**](docs/SmartTransferApi.md#createTicketTerm) | **POST** /smart-transfers/{ticketId}/terms | Create leg (term)
*SmartTransferApi* | [**findTicketById**](docs/SmartTransferApi.md#findTicketById) | **GET** /smart-transfers/{ticketId} | Search Ticket by ID
*SmartTransferApi* | [**findTicketTermById**](docs/SmartTransferApi.md#findTicketTermById) | **GET** /smart-transfers/{ticketId}/terms/{termId} | Get Smart Transfer ticket term
*SmartTransferApi* | [**fulfillTicket**](docs/SmartTransferApi.md#fulfillTicket) | **PUT** /smart-transfers/{ticketId}/fulfill | Fund ticket manually
*SmartTransferApi* | [**fundDvpTicket**](docs/SmartTransferApi.md#fundDvpTicket) | **PUT** /smart_transfers/{ticketId}/dvp/fund | Fund dvp ticket
*SmartTransferApi* | [**fundTicketTerm**](docs/SmartTransferApi.md#fundTicketTerm) | **PUT** /smart-transfers/{ticketId}/terms/{termId}/fund | Define funding source
*SmartTransferApi* | [**getSmartTransferStatistic**](docs/SmartTransferApi.md#getSmartTransferStatistic) | **GET** /smart_transfers/statistic | Get smart transfers statistic
*SmartTransferApi* | [**getSmartTransferUserGroups**](docs/SmartTransferApi.md#getSmartTransferUserGroups) | **GET** /smart-transfers/settings/user-groups | Get user group
*SmartTransferApi* | [**manuallyFundTicketTerm**](docs/SmartTransferApi.md#manuallyFundTicketTerm) | **PUT** /smart-transfers/{ticketId}/terms/{termId}/manually-fund | Manually add term transaction
*SmartTransferApi* | [**removeTicketTerm**](docs/SmartTransferApi.md#removeTicketTerm) | **DELETE** /smart-transfers/{ticketId}/terms/{termId} | Delete ticket leg (term)
*SmartTransferApi* | [**searchTickets**](docs/SmartTransferApi.md#searchTickets) | **GET** /smart-transfers | Find Ticket
*SmartTransferApi* | [**setExternalRefId**](docs/SmartTransferApi.md#setExternalRefId) | **PUT** /smart-transfers/{ticketId}/external-id | Add external ref. ID
*SmartTransferApi* | [**setTicketExpiration**](docs/SmartTransferApi.md#setTicketExpiration) | **PUT** /smart-transfers/{ticketId}/expires-in | Set expiration
*SmartTransferApi* | [**setUserGroups**](docs/SmartTransferApi.md#setUserGroups) | **POST** /smart-transfers/settings/user-groups | Set user group
*SmartTransferApi* | [**submitTicket**](docs/SmartTransferApi.md#submitTicket) | **PUT** /smart-transfers/{ticketId}/submit | Submit ticket
*SmartTransferApi* | [**updateTicketTerm**](docs/SmartTransferApi.md#updateTicketTerm) | **PUT** /smart-transfers/{ticketId}/terms/{termId} | Update ticket leg (term)
*StakingApi* | [**approveTermsOfServiceByProviderId**](docs/StakingApi.md#approveTermsOfServiceByProviderId) | **POST** /staking/providers/{providerId}/approveTermsOfService | Approve provider terms of service
*StakingApi* | [**claimRewards**](docs/StakingApi.md#claimRewards) | **POST** /staking/chains/{chainDescriptor}/claim_rewards | Claim accrued rewards
*StakingApi* | [**consolidate**](docs/StakingApi.md#consolidate) | **POST** /staking/chains/{chainDescriptor}/consolidate | Consolidate staking positions (ETH validator consolidation)
*StakingApi* | [**getAllDelegations**](docs/StakingApi.md#getAllDelegations) | **GET** /staking/positions | List staking positions
*StakingApi* | [**getChainInfo**](docs/StakingApi.md#getChainInfo) | **GET** /staking/chains/{chainDescriptor}/chainInfo | Get chain-level staking parameters
*StakingApi* | [**getChains**](docs/StakingApi.md#getChains) | **GET** /staking/chains | List supported staking chains
*StakingApi* | [**getDelegationById**](docs/StakingApi.md#getDelegationById) | **GET** /staking/positions/{id} | Get position details
*StakingApi* | [**getPositionRelatedTransactions**](docs/StakingApi.md#getPositionRelatedTransactions) | **GET** /staking/positions/{id}/related_transactions | List related transactions for a position
*StakingApi* | [**getPositions**](docs/StakingApi.md#getPositions) | **GET** /staking/positions_paginated | List staking positions (Paginated)
*StakingApi* | [**getProviders**](docs/StakingApi.md#getProviders) | **GET** /staking/providers | List staking providers
*StakingApi* | [**getSummary**](docs/StakingApi.md#getSummary) | **GET** /staking/positions/summary | Get positions summary
*StakingApi* | [**getSummaryByVault**](docs/StakingApi.md#getSummaryByVault) | **GET** /staking/positions/summary/vaults | Get positions summary by vault
*StakingApi* | [**mergeStakeAccounts**](docs/StakingApi.md#mergeStakeAccounts) | **POST** /staking/chains/{chainDescriptor}/merge | Merge staking positions
*StakingApi* | [**split**](docs/StakingApi.md#split) | **POST** /staking/chains/{chainDescriptor}/split | Split a staking position
*StakingApi* | [**stake**](docs/StakingApi.md#stake) | **POST** /staking/chains/{chainDescriptor}/stake | Initiate or add to existing stake
*StakingApi* | [**unstake**](docs/StakingApi.md#unstake) | **POST** /staking/chains/{chainDescriptor}/unstake | Initiate unstake
*StakingApi* | [**withdraw**](docs/StakingApi.md#withdraw) | **POST** /staking/chains/{chainDescriptor}/withdraw | Withdraw staked funds
*TagsApi* | [**createTag**](docs/TagsApi.md#createTag) | **POST** /tags | Create a new tag
*TagsApi* | [**deleteTag**](docs/TagsApi.md#deleteTag) | **DELETE** /tags/{tagId} | Delete a tag
*TagsApi* | [**getApprovalRequest**](docs/TagsApi.md#getApprovalRequest) | **GET** /tags/approval_requests/{id} | Get an approval request by id
*TagsApi* | [**getTag**](docs/TagsApi.md#getTag) | **GET** /tags/{tagId} | Get a tag
*TagsApi* | [**getTags**](docs/TagsApi.md#getTags) | **GET** /tags | Get list of tags
*TagsApi* | [**getTagsSettings**](docs/TagsApi.md#getTagsSettings) | **GET** /tags_settings | Get workspace tag settings
*TagsApi* | [**updateAutoApproveProtectedTagsOnVaultCreation**](docs/TagsApi.md#updateAutoApproveProtectedTagsOnVaultCreation) | **PUT** /tags_settings/auto_approve_protected_tags_on_vault_creation | Update automatic approval of protected tags
*TagsApi* | [**updateTag**](docs/TagsApi.md#updateTag) | **PATCH** /tags/{tagId} | Update a tag
*TempoApi* | [**createTempoTransfer**](docs/TempoApi.md#createTempoTransfer) | **POST** /operations/tempo/transfer | Create a Tempo transfer transaction
*TokenizationApi* | [**burnCollectionToken**](docs/TokenizationApi.md#burnCollectionToken) | **POST** /tokenization/collections/{id}/tokens/burn | Burn tokens
*TokenizationApi* | [**createNewCollection**](docs/TokenizationApi.md#createNewCollection) | **POST** /tokenization/collections | Create a new collection
*TokenizationApi* | [**deactivateAndUnlinkAdapters**](docs/TokenizationApi.md#deactivateAndUnlinkAdapters) | **DELETE** /tokenization/multichain/bridge/layerzero | Remove LayerZero adapters
*TokenizationApi* | [**deployAndLinkAdapters**](docs/TokenizationApi.md#deployAndLinkAdapters) | **POST** /tokenization/multichain/bridge/layerzero | Deploy LayerZero adapters
*TokenizationApi* | [**fetchCollectionTokenDetails**](docs/TokenizationApi.md#fetchCollectionTokenDetails) | **GET** /tokenization/collections/{id}/tokens/{tokenId} | Get collection token details
*TokenizationApi* | [**getCollectionById**](docs/TokenizationApi.md#getCollectionById) | **GET** /tokenization/collections/{id} | Get a collection by id
*TokenizationApi* | [**getDeployableAddress**](docs/TokenizationApi.md#getDeployableAddress) | **POST** /tokenization/multichain/deterministic_address | Get deterministic address for contract deployment
*TokenizationApi* | [**getLayerZeroDvnConfig**](docs/TokenizationApi.md#getLayerZeroDvnConfig) | **GET** /tokenization/multichain/bridge/layerzero/config/{adapterTokenLinkId}/dvns | Get LayerZero DVN configuration
*TokenizationApi* | [**getLayerZeroPeers**](docs/TokenizationApi.md#getLayerZeroPeers) | **GET** /tokenization/multichain/bridge/layerzero/config/{adapterTokenLinkId}/peers | Get LayerZero peers
*TokenizationApi* | [**getLinkedCollections**](docs/TokenizationApi.md#getLinkedCollections) | **GET** /tokenization/collections | Get collections
*TokenizationApi* | [**getLinkedToken**](docs/TokenizationApi.md#getLinkedToken) | **GET** /tokenization/tokens/{id} | Return a linked token
*TokenizationApi* | [**getLinkedTokens**](docs/TokenizationApi.md#getLinkedTokens) | **GET** /tokenization/tokens | List all linked tokens
*TokenizationApi* | [**getLinkedTokensCount**](docs/TokenizationApi.md#getLinkedTokensCount) | **GET** /tokenization/tokens/count | Get the total count of linked tokens
*TokenizationApi* | [**getTokenAccessRegistryAddresses**](docs/TokenizationApi.md#getTokenAccessRegistryAddresses) | **GET** /tokenization/access_registries/{id}/addresses | Get current state of addresses in an access registry
*TokenizationApi* | [**getTokenAccessRegistrySummary**](docs/TokenizationApi.md#getTokenAccessRegistrySummary) | **GET** /tokenization/access_registries/{id}/summary | Get summary of an access registry
*TokenizationApi* | [**getTokenBalanceForAccount**](docs/TokenizationApi.md#getTokenBalanceForAccount) | **GET** /tokenization/tokens/{id}/balances/{accountAddress} | Get the latest balance for a specific account
*TokenizationApi* | [**getTokenBalanceHistory**](docs/TokenizationApi.md#getTokenBalanceHistory) | **GET** /tokenization/tokens/{id}/balances/{accountAddress}/history | Get balance history for a specific account
*TokenizationApi* | [**getTokenBalances**](docs/TokenizationApi.md#getTokenBalances) | **GET** /tokenization/tokens/{id}/balances | Get latest balances for all holders of a token
*TokenizationApi* | [**getTokenContractSummary**](docs/TokenizationApi.md#getTokenContractSummary) | **GET** /tokenization/tokens/{id}/summary | Get onchain summary for a token
*TokenizationApi* | [**getTokenEvents**](docs/TokenizationApi.md#getTokenEvents) | **GET** /tokenization/tokens/{id}/events | Get onchain events for a token
*TokenizationApi* | [**getTokenRbac**](docs/TokenizationApi.md#getTokenRbac) | **GET** /tokenization/tokens/{id}/rbac | Get active RBAC roles for a token
*TokenizationApi* | [**getTokenTotalSupply**](docs/TokenizationApi.md#getTokenTotalSupply) | **GET** /tokenization/tokens/{id}/total_supply | Get historical total supply for a token
*TokenizationApi* | [**getTokenTransactions**](docs/TokenizationApi.md#getTokenTransactions) | **GET** /tokenization/tokens/{id}/transactions | Get onchain transactions for a token
*TokenizationApi* | [**getTokenTransfers**](docs/TokenizationApi.md#getTokenTransfers) | **GET** /tokenization/tokens/{id}/transfers | Get onchain transfers for a token
*TokenizationApi* | [**issueNewToken**](docs/TokenizationApi.md#issueNewToken) | **POST** /tokenization/tokens | Issue a new token
*TokenizationApi* | [**issueTokenMultiChain**](docs/TokenizationApi.md#issueTokenMultiChain) | **POST** /tokenization/multichain/tokens | Issue a token on one or more blockchains
*TokenizationApi* | [**link**](docs/TokenizationApi.md#link) | **POST** /tokenization/tokens/link | Link a contract
*TokenizationApi* | [**mintCollectionToken**](docs/TokenizationApi.md#mintCollectionToken) | **POST** /tokenization/collections/{id}/tokens/mint | Mint tokens
*TokenizationApi* | [**reIssueTokenMultiChain**](docs/TokenizationApi.md#reIssueTokenMultiChain) | **POST** /tokenization/multichain/reissue/token/{tokenLinkId} | Reissue a multichain token
*TokenizationApi* | [**removeLayerZeroPeers**](docs/TokenizationApi.md#removeLayerZeroPeers) | **DELETE** /tokenization/multichain/bridge/layerzero/config/peers | Remove LayerZero peers
*TokenizationApi* | [**setLayerZeroDvnConfig**](docs/TokenizationApi.md#setLayerZeroDvnConfig) | **POST** /tokenization/multichain/bridge/layerzero/config/dvns | Set LayerZero DVN configuration
*TokenizationApi* | [**setLayerZeroPeers**](docs/TokenizationApi.md#setLayerZeroPeers) | **POST** /tokenization/multichain/bridge/layerzero/config/peers | Set LayerZero peers
*TokenizationApi* | [**unlink**](docs/TokenizationApi.md#unlink) | **DELETE** /tokenization/tokens/{id} | Unlink a token
*TokenizationApi* | [**unlinkCollection**](docs/TokenizationApi.md#unlinkCollection) | **DELETE** /tokenization/collections/{id} | Delete a collection link
*TokenizationApi* | [**validateLayerZeroChannelConfig**](docs/TokenizationApi.md#validateLayerZeroChannelConfig) | **GET** /tokenization/multichain/bridge/layerzero/validate | Validate LayerZero channel configuration
*TrLinkApi* | [**assessTRLinkTravelRuleRequirement**](docs/TrLinkApi.md#assessTRLinkTravelRuleRequirement) | **POST** /screening/trlink/customers/integration/{customerIntegrationId}/trm/assess | Assess Travel Rule requirement
*TrLinkApi* | [**cancelTRLinkTrm**](docs/TrLinkApi.md#cancelTRLinkTrm) | **POST** /screening/trlink/customers/integration/{customerIntegrationId}/trm/{trmId}/cancel | Cancel Travel Rule Message
*TrLinkApi* | [**connectTRLinkIntegration**](docs/TrLinkApi.md#connectTRLinkIntegration) | **PUT** /screening/trlink/customers/integration/{customerIntegrationId} | Connect customer integration
*TrLinkApi* | [**createTRLinkCustomer**](docs/TrLinkApi.md#createTRLinkCustomer) | **POST** /screening/trlink/customers | Create customer
*TrLinkApi* | [**createTRLinkIntegration**](docs/TrLinkApi.md#createTRLinkIntegration) | **POST** /screening/trlink/customers/integration | Create customer integration
*TrLinkApi* | [**createTRLinkManualDecision**](docs/TrLinkApi.md#createTRLinkManualDecision) | **POST** /screening/trlink/customers/integration/{customerIntegrationId}/transactions/{txId}/manual_decision | Manual decision for missing TRM
*TrLinkApi* | [**createTRLinkTrm**](docs/TrLinkApi.md#createTRLinkTrm) | **POST** /screening/trlink/customers/integration/{customerIntegrationId}/trm | Create Travel Rule Message
*TrLinkApi* | [**deleteTRLinkCustomer**](docs/TrLinkApi.md#deleteTRLinkCustomer) | **DELETE** /screening/trlink/customers/{customerId} | Delete customer
*TrLinkApi* | [**disconnectTRLinkIntegration**](docs/TrLinkApi.md#disconnectTRLinkIntegration) | **DELETE** /screening/trlink/customers/integration/{customerIntegrationId} | Disconnect customer integration
*TrLinkApi* | [**getTRLinkCustomerById**](docs/TrLinkApi.md#getTRLinkCustomerById) | **GET** /screening/trlink/customers/{customerId} | Get customer by ID
*TrLinkApi* | [**getTRLinkCustomerIntegrationById**](docs/TrLinkApi.md#getTRLinkCustomerIntegrationById) | **GET** /screening/trlink/customers/{customerId}/integrations/{customerIntegrationId} | Get customer integration by ID
*TrLinkApi* | [**getTRLinkCustomerIntegrations**](docs/TrLinkApi.md#getTRLinkCustomerIntegrations) | **GET** /screening/trlink/customers/{customerId}/integrations | Get customer integrations
*TrLinkApi* | [**getTRLinkCustomers**](docs/TrLinkApi.md#getTRLinkCustomers) | **GET** /screening/trlink/customers | Get all customers
*TrLinkApi* | [**getTRLinkIntegrationPublicKey**](docs/TrLinkApi.md#getTRLinkIntegrationPublicKey) | **GET** /screening/trlink/customers/integration/{customerIntegrationId}/public_key | Get public key for PII encryption
*TrLinkApi* | [**getTRLinkManualDecision**](docs/TrLinkApi.md#getTRLinkManualDecision) | **GET** /screening/trlink/customers/integration/{customerIntegrationId}/transactions/{txId}/manual_decision | Get manual decision for missing TRM
*TrLinkApi* | [**getTRLinkPartners**](docs/TrLinkApi.md#getTRLinkPartners) | **GET** /screening/trlink/partners | List available TRSupport partners
*TrLinkApi* | [**getTRLinkPolicy**](docs/TrLinkApi.md#getTRLinkPolicy) | **GET** /screening/trlink/policy | Get TRLink policy
*TrLinkApi* | [**getTRLinkSupportedAsset**](docs/TrLinkApi.md#getTRLinkSupportedAsset) | **GET** /screening/trlink/customers/integration/{customerIntegrationId}/assets/{assetId} | Get supported asset by ID
*TrLinkApi* | [**getTRLinkTrmById**](docs/TrLinkApi.md#getTRLinkTrmById) | **GET** /screening/trlink/customers/integration/{customerIntegrationId}/trm/{trmId} | Get TRM by ID
*TrLinkApi* | [**getTRLinkTrmRequiredActions**](docs/TrLinkApi.md#getTRLinkTrmRequiredActions) | **GET** /screening/trlink/customers/integration/{customerIntegrationId}/trm/{trmId}/required_actions | Get required actions for a TRM
*TrLinkApi* | [**getTRLinkVaspById**](docs/TrLinkApi.md#getTRLinkVaspById) | **GET** /screening/trlink/customers/integration/{customerIntegrationId}/vasps/{vaspId} | Get VASP by ID
*TrLinkApi* | [**listTRLinkSupportedAssets**](docs/TrLinkApi.md#listTRLinkSupportedAssets) | **GET** /screening/trlink/customers/integration/{customerIntegrationId}/assets | List supported assets
*TrLinkApi* | [**listTRLinkVasps**](docs/TrLinkApi.md#listTRLinkVasps) | **GET** /screening/trlink/customers/integration/{customerIntegrationId}/vasps | List VASPs
*TrLinkApi* | [**redirectTRLinkTrm**](docs/TrLinkApi.md#redirectTRLinkTrm) | **POST** /screening/trlink/customers/integration/{customerIntegrationId}/trm/{trmId}/redirect | Redirect Travel Rule Message
*TrLinkApi* | [**resolveActionTRLinkTrm**](docs/TrLinkApi.md#resolveActionTRLinkTrm) | **POST** /screening/trlink/customers/integration/{customerIntegrationId}/trm/{trmId}/resolve_action | Resolve action for a TRM
*TrLinkApi* | [**setTRLinkDestinationTravelRuleMessageId**](docs/TrLinkApi.md#setTRLinkDestinationTravelRuleMessageId) | **POST** /screening/trlink/transaction/{txId}/destination/travel_rule_message_id | Set destination travel rule message ID
*TrLinkApi* | [**setTRLinkTransactionTravelRuleMessageId**](docs/TrLinkApi.md#setTRLinkTransactionTravelRuleMessageId) | **POST** /screening/trlink/transaction/{txId}/travel_rule_message_id | Set transaction travel rule message ID
*TrLinkApi* | [**testTRLinkIntegrationConnection**](docs/TrLinkApi.md#testTRLinkIntegrationConnection) | **POST** /screening/trlink/customers/integration/{customerIntegrationId}/test_connection | Test connection
*TrLinkApi* | [**updateTRLinkCustomer**](docs/TrLinkApi.md#updateTRLinkCustomer) | **PUT** /screening/trlink/customers/{customerId} | Update customer
*TradingApi* | [**createOrder**](docs/TradingApi.md#createOrder) | **POST** /trading/orders | Create an order
*TradingApi* | [**createQuote**](docs/TradingApi.md#createQuote) | **POST** /trading/quotes | Create a quote
*TradingApi* | [**fetchAllOffers**](docs/TradingApi.md#fetchAllOffers) | **POST** /trading/offers | Get all offers
*TradingApi* | [**fetchRates**](docs/TradingApi.md#fetchRates) | **POST** /trading/rates | Get rates
*TradingApi* | [**getOrder**](docs/TradingApi.md#getOrder) | **GET** /trading/orders/{orderId} | Get order details
*TradingApi* | [**getOrderRequirements**](docs/TradingApi.md#getOrderRequirements) | **GET** /trading/orders/{orderId}/requirement | Get order requirement details for an order
*TradingApi* | [**getOrders**](docs/TradingApi.md#getOrders) | **GET** /trading/orders | Get orders
*TradingApi* | [**getTradingPairs**](docs/TradingApi.md#getTradingPairs) | **GET** /trading/pairs | Get trading pairs
*TradingApi* | [**getTradingProviderById**](docs/TradingApi.md#getTradingProviderById) | **GET** /trading/providers/{providerId} | Get trading provider by ID
*TradingApi* | [**getTradingProviders**](docs/TradingApi.md#getTradingProviders) | **GET** /trading/providers | Get providers
*TradingApi* | [**submitOrderRequirements**](docs/TradingApi.md#submitOrderRequirements) | **POST** /trading/orders/{orderId}/requirement/data | Submit a response to an order requirement
*TradingApi* | [**uploadOrderRequirementFile**](docs/TradingApi.md#uploadOrderRequirementFile) | **POST** /trading/orders/{orderId}/requirement/file | Upload a file for an order requirement
*TransactionsApi* | [**cancelTransaction**](docs/TransactionsApi.md#cancelTransaction) | **POST** /transactions/{txId}/cancel | Cancel a transaction
*TransactionsApi* | [**createTransaction**](docs/TransactionsApi.md#createTransaction) | **POST** /transactions | Create a new transaction
*TransactionsApi* | [**dropTransaction**](docs/TransactionsApi.md#dropTransaction) | **POST** /transactions/{txId}/drop | Drop ETH (EVM) transaction by ID
*TransactionsApi* | [**estimateNetworkFee**](docs/TransactionsApi.md#estimateNetworkFee) | **GET** /estimate_network_fee | Estimate the required fee for an asset
*TransactionsApi* | [**estimateTransactionFee**](docs/TransactionsApi.md#estimateTransactionFee) | **POST** /transactions/estimate_fee | Estimate transaction fee
*TransactionsApi* | [**freezeTransaction**](docs/TransactionsApi.md#freezeTransaction) | **POST** /transactions/{txId}/freeze | Freeze a transaction
*TransactionsApi* | [**getTransaction**](docs/TransactionsApi.md#getTransaction) | **GET** /transactions/{txId} | Get a specific transaction by Fireblocks transaction ID
*TransactionsApi* | [**getTransactionByExternalId**](docs/TransactionsApi.md#getTransactionByExternalId) | **GET** /transactions/external_tx_id/{externalTxId} | Get a specific transaction by external transaction ID
*TransactionsApi* | [**getTransactions**](docs/TransactionsApi.md#getTransactions) | **GET** /transactions | Get transaction history
*TransactionsApi* | [**setConfirmationThresholdByTransactionHash**](docs/TransactionsApi.md#setConfirmationThresholdByTransactionHash) | **POST** /txHash/{txHash}/set_confirmation_threshold | Set confirmation threshold by transaction hash
*TransactionsApi* | [**setTransactionConfirmationThreshold**](docs/TransactionsApi.md#setTransactionConfirmationThreshold) | **POST** /transactions/{txId}/set_confirmation_threshold | Set confirmation threshold by Fireblocks Transaction ID
*TransactionsApi* | [**unfreezeTransaction**](docs/TransactionsApi.md#unfreezeTransaction) | **POST** /transactions/{txId}/unfreeze | Unfreeze a transaction
*TransactionsApi* | [**utxoBoostTransaction**](docs/TransactionsApi.md#utxoBoostTransaction) | **POST** /transactions/{txId}/utxo/boost | Boost a stuck UTXO transaction
*TransactionsApi* | [**validateAddress**](docs/TransactionsApi.md#validateAddress) | **GET** /transactions/validate_address/{assetId}/{address} | Validate destination address
*TransferOrchestratorApi* | [**cancelBulkTransfer**](docs/TransferOrchestratorApi.md#cancelBulkTransfer) | **POST** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/cancel | Cancel a bulk transfer
*TransferOrchestratorApi* | [**createBulkTransfer**](docs/TransferOrchestratorApi.md#createBulkTransfer) | **POST** /transfer_orchestrator/bulk_transfers | Create a bulk transfer
*TransferOrchestratorApi* | [**deleteBulkTransfer**](docs/TransferOrchestratorApi.md#deleteBulkTransfer) | **DELETE** /transfer_orchestrator/bulk_transfers/{bulkTransferId} | Delete a draft bulk transfer
*TransferOrchestratorApi* | [**deleteInvalidTransferRequest**](docs/TransferOrchestratorApi.md#deleteInvalidTransferRequest) | **DELETE** /transfer_orchestrator/invalid_transfer_requests/{transferRequestId} | Delete an invalid transfer request
*TransferOrchestratorApi* | [**deleteTransferRequest**](docs/TransferOrchestratorApi.md#deleteTransferRequest) | **DELETE** /transfer_orchestrator/transfer_requests/{transferRequestId} | Delete a transfer request from a draft bulk transfer
*TransferOrchestratorApi* | [**getBulkTransfer**](docs/TransferOrchestratorApi.md#getBulkTransfer) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId} | Get a bulk transfer
*TransferOrchestratorApi* | [**getBulkTransferAssets**](docs/TransferOrchestratorApi.md#getBulkTransferAssets) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/assets | List the assets of a bulk transfer
*TransferOrchestratorApi* | [**getBulkTransferBatches**](docs/TransferOrchestratorApi.md#getBulkTransferBatches) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/batches | List the batches of a bulk transfer
*TransferOrchestratorApi* | [**getBulkTransferRequests**](docs/TransferOrchestratorApi.md#getBulkTransferRequests) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/transfer_requests | List the transfer requests of a bulk transfer
*TransferOrchestratorApi* | [**getBulkTransfers**](docs/TransferOrchestratorApi.md#getBulkTransfers) | **GET** /transfer_orchestrator/bulk_transfers | List bulk transfers
*TransferOrchestratorApi* | [**getInvalidBulkTransferRequests**](docs/TransferOrchestratorApi.md#getInvalidBulkTransferRequests) | **GET** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/invalid_transfer_requests | List invalid transfer requests of a bulk transfer
*TransferOrchestratorApi* | [**submitBulkTransfer**](docs/TransferOrchestratorApi.md#submitBulkTransfer) | **POST** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/submit | Submit a bulk transfer
*TransferOrchestratorApi* | [**updateBulkTransfer**](docs/TransferOrchestratorApi.md#updateBulkTransfer) | **PATCH** /transfer_orchestrator/bulk_transfers/{bulkTransferId} | Change the source of a draft bulk transfer
*TransferOrchestratorApi* | [**updateInvalidTransferRequest**](docs/TransferOrchestratorApi.md#updateInvalidTransferRequest) | **PATCH** /transfer_orchestrator/invalid_transfer_requests/{transferRequestId} | Fix an invalid transfer request
*TransferOrchestratorApi* | [**updateTransferRequest**](docs/TransferOrchestratorApi.md#updateTransferRequest) | **PATCH** /transfer_orchestrator/transfer_requests/{transferRequestId} | Update a transfer request
*TransferOrchestratorApi* | [**validateBulkTransfer**](docs/TransferOrchestratorApi.md#validateBulkTransfer) | **POST** /transfer_orchestrator/bulk_transfers/{bulkTransferId}/validate | Validate a bulk transfer
*TravelRuleApi* | [**createTrustProofOfAddress**](docs/TravelRuleApi.md#createTrustProofOfAddress) | **POST** /screening/travel_rule/providers/trust/proof_of_address | Create Trust Network Proof of Address
*TravelRuleApi* | [**getTrustProofOfAddress**](docs/TravelRuleApi.md#getTrustProofOfAddress) | **GET** /screening/travel_rule/providers/trust/proof_of_address/{transactionId} | Retrieve Trust Network Proof of Address Signature
*TravelRuleApi* | [**getVASPByDID**](docs/TravelRuleApi.md#getVASPByDID) | **GET** /screening/travel_rule/vasp/{did} | Get VASP details
*TravelRuleApi* | [**getVASPs**](docs/TravelRuleApi.md#getVASPs) | **GET** /screening/travel_rule/vasp | Get All VASPs
*TravelRuleApi* | [**getVaspForVault**](docs/TravelRuleApi.md#getVaspForVault) | **GET** /screening/travel_rule/vault/{vaultAccountId}/vasp | Get assigned VASP to vault
*TravelRuleApi* | [**setVaspForVault**](docs/TravelRuleApi.md#setVaspForVault) | **POST** /screening/travel_rule/vault/{vaultAccountId}/vasp | Assign VASP to vault
*TravelRuleApi* | [**updateVasp**](docs/TravelRuleApi.md#updateVasp) | **PUT** /screening/travel_rule/vasp/update | Add jsonDidKey to VASP details
*TravelRuleApi* | [**validateFullTravelRuleTransaction**](docs/TravelRuleApi.md#validateFullTravelRuleTransaction) | **POST** /screening/travel_rule/transaction/validate/full | Validate Full Travel Rule Transaction
*TravelRuleApi* | [**validateTravelRuleTransaction**](docs/TravelRuleApi.md#validateTravelRuleTransaction) | **POST** /screening/travel_rule/transaction/validate | Validate Travel Rule Transaction
*UserGroupsApi* | [**createUserGroup**](docs/UserGroupsApi.md#createUserGroup) | **POST** /management/user_groups | Create user group
*UserGroupsApi* | [**deleteUserGroup**](docs/UserGroupsApi.md#deleteUserGroup) | **DELETE** /management/user_groups/{groupId} | Delete user group
*UserGroupsApi* | [**getUserGroup**](docs/UserGroupsApi.md#getUserGroup) | **GET** /management/user_groups/{groupId} | Get user group
*UserGroupsApi* | [**getUserGroups**](docs/UserGroupsApi.md#getUserGroups) | **GET** /management/user_groups | List user groups
*UserGroupsApi* | [**updateUserGroup**](docs/UserGroupsApi.md#updateUserGroup) | **PUT** /management/user_groups/{groupId} | Update user group
*UsersApi* | [**getUsers**](docs/UsersApi.md#getUsers) | **GET** /users | List users
*UtxoManagementApi* | [**getUtxoSelectionConfig**](docs/UtxoManagementApi.md#getUtxoSelectionConfig) | **GET** /utxo_management/selection_config | Get UTXO selection config
*UtxoManagementApi* | [**getUtxos**](docs/UtxoManagementApi.md#getUtxos) | **GET** /utxo_management/{vaultAccountId}/{assetId}/unspent_outputs | List unspent outputs (UTXOs)
*UtxoManagementApi* | [**getVaultAssetUtxoSelectionConfig**](docs/UtxoManagementApi.md#getVaultAssetUtxoSelectionConfig) | **GET** /utxo_management/{vaultAccountId}/{assetId}/selection_config | Get vault and asset UTXO selection config
*UtxoManagementApi* | [**updateUtxoLabels**](docs/UtxoManagementApi.md#updateUtxoLabels) | **PATCH** /utxo_management/{vaultAccountId}/{assetId}/labels | Attach or detach labels to/from UTXOs
*UtxoManagementApi* | [**upsertUtxoSelectionConfig**](docs/UtxoManagementApi.md#upsertUtxoSelectionConfig) | **PUT** /utxo_management/selection_config | Upsert UTXO selection config
*UtxoManagementApi* | [**upsertVaultAssetUtxoSelectionConfig**](docs/UtxoManagementApi.md#upsertVaultAssetUtxoSelectionConfig) | **PUT** /utxo_management/{vaultAccountId}/{assetId}/selection_config | Upsert vault and asset UTXO selection config
*VaultsApi* | [**activateAssetForVaultAccount**](docs/VaultsApi.md#activateAssetForVaultAccount) | **POST** /vault/accounts/{vaultAccountId}/{assetId}/activate | Activate a wallet in a vault account
*VaultsApi* | [**activateUsdcGatewayWallet**](docs/VaultsApi.md#activateUsdcGatewayWallet) | **POST** /vault/accounts/{vaultAccountId}/usdc_gateway/activate | Activate a USDC Gateway wallet
*VaultsApi* | [**attachOrDetachTagsFromVaultAccounts**](docs/VaultsApi.md#attachOrDetachTagsFromVaultAccounts) | **POST** /vault/accounts/attached_tags | Attach or detach tags from vault accounts
*VaultsApi* | [**createLegacyAddress**](docs/VaultsApi.md#createLegacyAddress) | **POST** /vault/accounts/{vaultAccountId}/{assetId}/addresses/{addressId}/create_legacy | Convert a segwit address to legacy format
*VaultsApi* | [**createMultipleAccounts**](docs/VaultsApi.md#createMultipleAccounts) | **POST** /vault/accounts/bulk | Bulk creation of new vault accounts
*VaultsApi* | [**createMultipleDepositAddresses**](docs/VaultsApi.md#createMultipleDepositAddresses) | **POST** /vault/accounts/addresses/bulk | Bulk creation of new deposit addresses
*VaultsApi* | [**createOmnibusAddresses**](docs/VaultsApi.md#createOmnibusAddresses) | **POST** /vault/accounts/{vaultAccountId}/omnibus/{protocol}/{assetId}/addresses/bulk | Create omnibus deposit addresses
*VaultsApi* | [**createVaultAccount**](docs/VaultsApi.md#createVaultAccount) | **POST** /vault/accounts | Create a new vault account
*VaultsApi* | [**createVaultAccountAsset**](docs/VaultsApi.md#createVaultAccountAsset) | **POST** /vault/accounts/{vaultAccountId}/{assetId} | Create a new vault wallet
*VaultsApi* | [**createVaultAccountAssetAddress**](docs/VaultsApi.md#createVaultAccountAssetAddress) | **POST** /vault/accounts/{vaultAccountId}/{assetId}/addresses | Create new asset deposit address
*VaultsApi* | [**deactivateUsdcGatewayWallet**](docs/VaultsApi.md#deactivateUsdcGatewayWallet) | **POST** /vault/accounts/{vaultAccountId}/usdc_gateway/deactivate | Deactivate a USDC Gateway wallet
*VaultsApi* | [**disableUsdcGatewayDepositAutomationSchedule**](docs/VaultsApi.md#disableUsdcGatewayDepositAutomationSchedule) | **DELETE** /vault/accounts/{vaultAccountId}/virtual_asset_wallet/usdc_gateway/deposit_automation/{automationId} | Stop a USDC Gateway deposit automation&#39;s schedule
*VaultsApi* | [**getAssetWallets**](docs/VaultsApi.md#getAssetWallets) | **GET** /vault/asset_wallets | Get vault wallets (Paginated)
*VaultsApi* | [**getCreateMultipleDepositAddressesJobStatus**](docs/VaultsApi.md#getCreateMultipleDepositAddressesJobStatus) | **GET** /vault/accounts/addresses/bulk/{jobId} | Get the job status of the bulk deposit address creation
*VaultsApi* | [**getCreateMultipleVaultAccountsJobStatus**](docs/VaultsApi.md#getCreateMultipleVaultAccountsJobStatus) | **GET** /vault/accounts/bulk/{jobId} | Get job status of bulk creation of new vault accounts
*VaultsApi* | [**getMaxBipIndexUsed**](docs/VaultsApi.md#getMaxBipIndexUsed) | **GET** /vault/accounts/{vaultAccountId}/{assetId}/max_bip44_index_used | Get maximum BIP44 index used
*VaultsApi* | [**getMaxSpendableAmount**](docs/VaultsApi.md#getMaxSpendableAmount) | **GET** /vault/accounts/{vaultAccountId}/{assetId}/max_spendable_amount | Get max spendable amount in a transaction
*VaultsApi* | [**getOmnibusAddresses**](docs/VaultsApi.md#getOmnibusAddresses) | **GET** /vault/accounts/{vaultAccountId}/omnibus/{protocol}/{assetId}/addresses | List omnibus deposit addresses
*VaultsApi* | [**getOmnibusBalances**](docs/VaultsApi.md#getOmnibusBalances) | **GET** /vault/accounts/{vaultAccountId}/omnibus/EVM/{assetId}/balances | List omnibus deposit address balances
*VaultsApi* | [**getPagedVaultAccounts**](docs/VaultsApi.md#getPagedVaultAccounts) | **GET** /vault/accounts_paged | Get vault accounts (Paginated)
*VaultsApi* | [**getPublicKeyInfo**](docs/VaultsApi.md#getPublicKeyInfo) | **GET** /vault/public_key_info | Get the public key for a derivation path
*VaultsApi* | [**getPublicKeyInfoForAddress**](docs/VaultsApi.md#getPublicKeyInfoForAddress) | **GET** /vault/accounts/{vaultAccountId}/{assetId}/{change}/{addressIndex}/public_key_info | Get an asset&#39;s public key
*VaultsApi* | [**getUnspentInputs**](docs/VaultsApi.md#getUnspentInputs) | **GET** /vault/accounts/{vaultAccountId}/{assetId}/unspent_inputs | Get UTXO unspent inputs information
*VaultsApi* | [**getUsdcGatewayDepositAutomation**](docs/VaultsApi.md#getUsdcGatewayDepositAutomation) | **GET** /vault/accounts/{vaultAccountId}/virtual_asset_wallet/usdc_gateway/deposit_automation | Read the USDC Gateway deposit automations for a vault account
*VaultsApi* | [**getUsdcGatewayWalletInfo**](docs/VaultsApi.md#getUsdcGatewayWalletInfo) | **GET** /vault/accounts/{vaultAccountId}/usdc_gateway | Get USDC Gateway wallet info
*VaultsApi* | [**getVaultAccount**](docs/VaultsApi.md#getVaultAccount) | **GET** /vault/accounts/{vaultAccountId} | Get a vault account by ID
*VaultsApi* | [**getVaultAccountAsset**](docs/VaultsApi.md#getVaultAccountAsset) | **GET** /vault/accounts/{vaultAccountId}/{assetId} | Get the asset balance for a vault account
*VaultsApi* | [**getVaultAccountAssetAddresses**](docs/VaultsApi.md#getVaultAccountAssetAddresses) | **GET** /vault/accounts/{vaultAccountId}/{assetId}/addresses | Get asset addresses
*VaultsApi* | [**getVaultAccountAssetAddressesPaginated**](docs/VaultsApi.md#getVaultAccountAssetAddressesPaginated) | **GET** /vault/accounts/{vaultAccountId}/{assetId}/addresses_paginated | Get addresses (Paginated)
*VaultsApi* | [**getVaultAccounts**](docs/VaultsApi.md#getVaultAccounts) | **GET** /vault/accounts | Get vault accounts
*VaultsApi* | [**getVaultAssets**](docs/VaultsApi.md#getVaultAssets) | **GET** /vault/assets | Get asset balance for chosen assets
*VaultsApi* | [**getVaultBalanceByAsset**](docs/VaultsApi.md#getVaultBalanceByAsset) | **GET** /vault/assets/{assetId} | Get vault balance by an asset
*VaultsApi* | [**hideVaultAccount**](docs/VaultsApi.md#hideVaultAccount) | **POST** /vault/accounts/{vaultAccountId}/hide | Hide a vault account in the console
*VaultsApi* | [**lookupVaultByAddress**](docs/VaultsApi.md#lookupVaultByAddress) | **GET** /vault/lookup_by_address | Look up a vault account by blockchain address
*VaultsApi* | [**registerTempoOmnibusWallet**](docs/VaultsApi.md#registerTempoOmnibusWallet) | **POST** /vault/accounts/{vaultAccountId}/omnibus/TEMPO/{assetId}/register | Register a Tempo omnibus wallet
*VaultsApi* | [**setCustomerRefIdForAddress**](docs/VaultsApi.md#setCustomerRefIdForAddress) | **POST** /vault/accounts/{vaultAccountId}/{assetId}/addresses/{addressId}/set_customer_ref_id | Assign AML customer reference ID
*VaultsApi* | [**setUsdcGatewayDepositAutomation**](docs/VaultsApi.md#setUsdcGatewayDepositAutomation) | **POST** /vault/accounts/{vaultAccountId}/virtual_asset_wallet/usdc_gateway/deposit_automation | Set up a USDC Gateway deposit automation for a vault account
*VaultsApi* | [**setVaultAccountAutoFuel**](docs/VaultsApi.md#setVaultAccountAutoFuel) | **POST** /vault/accounts/{vaultAccountId}/set_auto_fuel | Set auto fueling to on or off
*VaultsApi* | [**setVaultAccountCustomerRefId**](docs/VaultsApi.md#setVaultAccountCustomerRefId) | **POST** /vault/accounts/{vaultAccountId}/set_customer_ref_id | Set an AML/KYT ID for a vault account
*VaultsApi* | [**triggerOmnibusSweep**](docs/VaultsApi.md#triggerOmnibusSweep) | **POST** /vault/accounts/{vaultAccountId}/omnibus/EVM/{assetId}/sweep | Sweep omnibus deposit addresses
*VaultsApi* | [**unhideVaultAccount**](docs/VaultsApi.md#unhideVaultAccount) | **POST** /vault/accounts/{vaultAccountId}/unhide | Unhide a vault account in the console
*VaultsApi* | [**updateOmnibusAddressDescription**](docs/VaultsApi.md#updateOmnibusAddressDescription) | **PATCH** /vault/accounts/{vaultAccountId}/omnibus/{protocol}/{assetId}/addresses/{addressIndex} | Update an omnibus deposit address description
*VaultsApi* | [**updateUsdcGatewayDepositAutomation**](docs/VaultsApi.md#updateUsdcGatewayDepositAutomation) | **PATCH** /vault/accounts/{vaultAccountId}/virtual_asset_wallet/usdc_gateway/deposit_automation/{automationId} | Change a USDC Gateway deposit automation
*VaultsApi* | [**updateVaultAccount**](docs/VaultsApi.md#updateVaultAccount) | **PUT** /vault/accounts/{vaultAccountId} | Rename a vault account
*VaultsApi* | [**updateVaultAccountAssetAddress**](docs/VaultsApi.md#updateVaultAccountAssetAddress) | **PUT** /vault/accounts/{vaultAccountId}/{assetId}/addresses/{addressId} | Update address description
*VaultsApi* | [**updateVaultAccountAssetBalance**](docs/VaultsApi.md#updateVaultAccountAssetBalance) | **POST** /vault/accounts/{vaultAccountId}/{assetId}/balance | Refresh asset balance data
*Web3ConnectionsApi* | [**create**](docs/Web3ConnectionsApi.md#create) | **POST** /connections/wc | Create a new Web3 connection.
*Web3ConnectionsApi* | [**get**](docs/Web3ConnectionsApi.md#get) | **GET** /connections | List all open Web3 connections.
*Web3ConnectionsApi* | [**remove**](docs/Web3ConnectionsApi.md#remove) | **DELETE** /connections/wc/{id} | Remove an existing Web3 connection.
*Web3ConnectionsApi* | [**submit**](docs/Web3ConnectionsApi.md#submit) | **PUT** /connections/wc/{id} | Respond to a pending Web3 connection request.
*WebhooksApi* | [**resendTransactionWebhooks**](docs/WebhooksApi.md#resendTransactionWebhooks) | **POST** /webhooks/resend/{txId} | Resend webhooks for a transaction by ID
*WebhooksApi* | [**resendWebhooks**](docs/WebhooksApi.md#resendWebhooks) | **POST** /webhooks/resend | Resend failed webhooks
*WebhooksV2Api* | [**createWebhook**](docs/WebhooksV2Api.md#createWebhook) | **POST** /webhooks | Create a new webhook
*WebhooksV2Api* | [**createWebhookCustomHeaders**](docs/WebhooksV2Api.md#createWebhookCustomHeaders) | **POST** /webhooks_settings/custom_headers | Create a custom headers set
*WebhooksV2Api* | [**createWebhookMtlsConfig**](docs/WebhooksV2Api.md#createWebhookMtlsConfig) | **POST** /webhooks_settings/mtls | Create an mTLS configuration
*WebhooksV2Api* | [**createWebhookOauth**](docs/WebhooksV2Api.md#createWebhookOauth) | **POST** /webhooks_settings/oauth | Create OAuth credentials
*WebhooksV2Api* | [**deleteWebhook**](docs/WebhooksV2Api.md#deleteWebhook) | **DELETE** /webhooks/{webhookId} | Delete webhook
*WebhooksV2Api* | [**deleteWebhookCustomHeaders**](docs/WebhooksV2Api.md#deleteWebhookCustomHeaders) | **DELETE** /webhooks_settings/custom_headers/{webhookCustomHeadersId} | Delete a custom headers set
*WebhooksV2Api* | [**deleteWebhookMtlsConfig**](docs/WebhooksV2Api.md#deleteWebhookMtlsConfig) | **DELETE** /webhooks_settings/mtls/{webhookMtlsId} | Delete an mTLS configuration
*WebhooksV2Api* | [**deleteWebhookOauth**](docs/WebhooksV2Api.md#deleteWebhookOauth) | **DELETE** /webhooks_settings/oauth/{webhookOauthId} | Delete OAuth credentials
*WebhooksV2Api* | [**getMetrics**](docs/WebhooksV2Api.md#getMetrics) | **GET** /webhooks/{webhookId}/metrics/{metricName} | Get webhook metrics
*WebhooksV2Api* | [**getMtlsCsr**](docs/WebhooksV2Api.md#getMtlsCsr) | **GET** /webhooks_settings/mtls_csr | Get mTLS CSR
*WebhooksV2Api* | [**getNotification**](docs/WebhooksV2Api.md#getNotification) | **GET** /webhooks/{webhookId}/notifications/{notificationId} | Get notification by id
*WebhooksV2Api* | [**getNotificationAttempts**](docs/WebhooksV2Api.md#getNotificationAttempts) | **GET** /webhooks/{webhookId}/notifications/{notificationId}/attempts | Get notification attempts
*WebhooksV2Api* | [**getNotifications**](docs/WebhooksV2Api.md#getNotifications) | **GET** /webhooks/{webhookId}/notifications | Get all notifications by webhook id
*WebhooksV2Api* | [**getResendByQueryJobStatus**](docs/WebhooksV2Api.md#getResendByQueryJobStatus) | **GET** /webhooks/{webhookId}/notifications/resend_by_query/jobs/{jobId} | Get resend by query job status
*WebhooksV2Api* | [**getResendJobStatus**](docs/WebhooksV2Api.md#getResendJobStatus) | **GET** /webhooks/{webhookId}/notifications/resend_failed/jobs/{jobId} | Get resend job status
*WebhooksV2Api* | [**getWebhook**](docs/WebhooksV2Api.md#getWebhook) | **GET** /webhooks/{webhookId} | Get webhook by id
*WebhooksV2Api* | [**getWebhookCustomHeaders**](docs/WebhooksV2Api.md#getWebhookCustomHeaders) | **GET** /webhooks_settings/custom_headers/{webhookCustomHeadersId} | Get a custom headers set by id
*WebhooksV2Api* | [**getWebhookCustomHeadersList**](docs/WebhooksV2Api.md#getWebhookCustomHeadersList) | **GET** /webhooks_settings/custom_headers | Get all custom headers sets
*WebhooksV2Api* | [**getWebhookMtlsConfig**](docs/WebhooksV2Api.md#getWebhookMtlsConfig) | **GET** /webhooks_settings/mtls/{webhookMtlsId} | Get an mTLS configuration by id
*WebhooksV2Api* | [**getWebhookMtlsConfigs**](docs/WebhooksV2Api.md#getWebhookMtlsConfigs) | **GET** /webhooks_settings/mtls | List the uploaded mTLS configurations
*WebhooksV2Api* | [**getWebhookOauth**](docs/WebhooksV2Api.md#getWebhookOauth) | **GET** /webhooks_settings/oauth/{webhookOauthId} | Get OAuth credentials by id
*WebhooksV2Api* | [**getWebhookOauths**](docs/WebhooksV2Api.md#getWebhookOauths) | **GET** /webhooks_settings/oauth | Get all OAuth credentials
*WebhooksV2Api* | [**getWebhooks**](docs/WebhooksV2Api.md#getWebhooks) | **GET** /webhooks | Get all webhooks
*WebhooksV2Api* | [**resendFailedNotifications**](docs/WebhooksV2Api.md#resendFailedNotifications) | **POST** /webhooks/{webhookId}/notifications/resend_failed | Resend failed notifications
*WebhooksV2Api* | [**resendNotificationById**](docs/WebhooksV2Api.md#resendNotificationById) | **POST** /webhooks/{webhookId}/notifications/{notificationId}/resend | Resend notification by id
*WebhooksV2Api* | [**resendNotificationsByQuery**](docs/WebhooksV2Api.md#resendNotificationsByQuery) | **POST** /webhooks/{webhookId}/notifications/resend_by_query | Resend notifications by query
*WebhooksV2Api* | [**resendNotificationsByResourceId**](docs/WebhooksV2Api.md#resendNotificationsByResourceId) | **POST** /webhooks/{webhookId}/notifications/resend_by_resource | Resend notifications by resource Id
*WebhooksV2Api* | [**revokeWebhookOauthKey**](docs/WebhooksV2Api.md#revokeWebhookOauthKey) | **POST** /webhooks_settings/oauth/{webhookOauthId}/revoke_key | Revoke a signing key of OAuth credentials
*WebhooksV2Api* | [**rotateWebhookOauthKey**](docs/WebhooksV2Api.md#rotateWebhookOauthKey) | **POST** /webhooks_settings/oauth/{webhookOauthId}/rotate_key | Rotate the signing key of OAuth credentials
*WebhooksV2Api* | [**updateWebhook**](docs/WebhooksV2Api.md#updateWebhook) | **PATCH** /webhooks/{webhookId} | Update webhook
*WebhooksV2Api* | [**updateWebhookCustomHeaders**](docs/WebhooksV2Api.md#updateWebhookCustomHeaders) | **PATCH** /webhooks_settings/custom_headers/{webhookCustomHeadersId} | Update a custom headers set
*WebhooksV2Api* | [**updateWebhookMtlsConfig**](docs/WebhooksV2Api.md#updateWebhookMtlsConfig) | **PATCH** /webhooks_settings/mtls/{webhookMtlsId} | Update an mTLS configuration
*WebhooksV2Api* | [**updateWebhookOauth**](docs/WebhooksV2Api.md#updateWebhookOauth) | **PATCH** /webhooks_settings/oauth/{webhookOauthId} | Update OAuth credentials
*WhitelistIpAddressesApi* | [**getWhitelistIpAddresses**](docs/WhitelistIpAddressesApi.md#getWhitelistIpAddresses) | **GET** /management/api_users/{userId}/whitelist_ip_addresses | Get whitelisted ip addresses for an API Key
*WorkspaceApi* | [**freezeWorkspace**](docs/WorkspaceApi.md#freezeWorkspace) | **POST** /workspace/freeze | Freeze
*WorkspaceApi* | [**getWorkspace**](docs/WorkspaceApi.md#getWorkspace) | **GET** /workspace | Get workspace
*WorkspaceStatusApi* | [**getWorkspaceStatus**](docs/WorkspaceStatusApi.md#getWorkspaceStatus) | **GET** /management/workspace_status | Returns current workspace status


## Documentation for Models

 - [APIUser](docs/APIUser.md)
 - [AbaPaymentInfo](docs/AbaPaymentInfo.md)
 - [AbiFunction](docs/AbiFunction.md)
 - [AcceptFindingRequest](docs/AcceptFindingRequest.md)
 - [AccessRegistryAddressItem](docs/AccessRegistryAddressItem.md)
 - [AccessRegistryCurrentStateResponse](docs/AccessRegistryCurrentStateResponse.md)
 - [AccessRegistryCurrentStateResponse2](docs/AccessRegistryCurrentStateResponse2.md)
 - [AccessRegistrySummaryResponse](docs/AccessRegistrySummaryResponse.md)
 - [AccessType](docs/AccessType.md)
 - [AccessTypeResponse](docs/AccessTypeResponse.md)
 - [Account](docs/Account.md)
 - [AccountAccess](docs/AccountAccess.md)
 - [AccountAccessResponse](docs/AccountAccessResponse.md)
 - [AccountBase](docs/AccountBase.md)
 - [AccountBasedAccessProvider](docs/AccountBasedAccessProvider.md)
 - [AccountBasedAccessProviderInfo](docs/AccountBasedAccessProviderInfo.md)
 - [AccountConfig](docs/AccountConfig.md)
 - [AccountHolderDetails](docs/AccountHolderDetails.md)
 - [AccountIdentifier](docs/AccountIdentifier.md)
 - [AccountReference](docs/AccountReference.md)
 - [AccountType](docs/AccountType.md)
 - [AccountType2](docs/AccountType2.md)
 - [AchAccountType](docs/AchAccountType.md)
 - [AchAddress](docs/AchAddress.md)
 - [AchDestination](docs/AchDestination.md)
 - [AchPaymentInfo](docs/AchPaymentInfo.md)
 - [ActionRecord](docs/ActionRecord.md)
 - [ActivateBlockchainResponse](docs/ActivateBlockchainResponse.md)
 - [ActiveContractCreatedEvent](docs/ActiveContractCreatedEvent.md)
 - [ActiveContractEntry](docs/ActiveContractEntry.md)
 - [ActiveContractEntryBody](docs/ActiveContractEntryBody.md)
 - [ActiveContractsCumulativeFilter](docs/ActiveContractsCumulativeFilter.md)
 - [ActiveContractsCumulativeFilterIdentifierFilter](docs/ActiveContractsCumulativeFilterIdentifierFilter.md)
 - [ActiveContractsEventFormat](docs/ActiveContractsEventFormat.md)
 - [ActiveContractsInterfaceFilter](docs/ActiveContractsInterfaceFilter.md)
 - [ActiveContractsInterfaceFilterBody](docs/ActiveContractsInterfaceFilterBody.md)
 - [ActiveContractsInterfaceFilterValue](docs/ActiveContractsInterfaceFilterValue.md)
 - [ActiveContractsPartyFilter](docs/ActiveContractsPartyFilter.md)
 - [ActiveContractsRequest](docs/ActiveContractsRequest.md)
 - [ActiveContractsRequestPayload](docs/ActiveContractsRequestPayload.md)
 - [ActiveContractsResponse](docs/ActiveContractsResponse.md)
 - [ActiveContractsTemplateFilter](docs/ActiveContractsTemplateFilter.md)
 - [ActiveContractsTemplateFilterBody](docs/ActiveContractsTemplateFilterBody.md)
 - [ActiveContractsTemplateFilterValue](docs/ActiveContractsTemplateFilterValue.md)
 - [ActiveContractsWildcardFilter](docs/ActiveContractsWildcardFilter.md)
 - [ActiveContractsWildcardFilterBody](docs/ActiveContractsWildcardFilterBody.md)
 - [ActiveContractsWildcardFilterValue](docs/ActiveContractsWildcardFilterValue.md)
 - [ActiveRolesResponse](docs/ActiveRolesResponse.md)
 - [AdapterProcessingResult](docs/AdapterProcessingResult.md)
 - [AddAbiRequestDto](docs/AddAbiRequestDto.md)
 - [AddAssetToExternalWalletRequest](docs/AddAssetToExternalWalletRequest.md)
 - [AddCollateralRequestBody](docs/AddCollateralRequestBody.md)
 - [AddConnectedAccountRequest](docs/AddConnectedAccountRequest.md)
 - [AddConnectedAccountResponse](docs/AddConnectedAccountResponse.md)
 - [AddContractAssetRequest](docs/AddContractAssetRequest.md)
 - [AddCosignerRequest](docs/AddCosignerRequest.md)
 - [AddCosignerResponse](docs/AddCosignerResponse.md)
 - [AddExchangeAccountRequest](docs/AddExchangeAccountRequest.md)
 - [AddExchangeAccountResponse](docs/AddExchangeAccountResponse.md)
 - [AddedConnectedAccountItem](docs/AddedConnectedAccountItem.md)
 - [AdditionalInfo](docs/AdditionalInfo.md)
 - [AdditionalInfoRequest](docs/AdditionalInfoRequest.md)
 - [AdditionalInfoRequestAdditionalInfo](docs/AdditionalInfoRequestAdditionalInfo.md)
 - [AddressBalanceItemDto](docs/AddressBalanceItemDto.md)
 - [AddressBalancePagedResponse](docs/AddressBalancePagedResponse.md)
 - [AddressBalancePagedResponse2](docs/AddressBalancePagedResponse2.md)
 - [AddressNotAvailableError](docs/AddressNotAvailableError.md)
 - [AddressRegistryAddVaultOptOutsRequest](docs/AddressRegistryAddVaultOptOutsRequest.md)
 - [AddressRegistryAddVaultOptOutsRequestVaultAccountIdsInner](docs/AddressRegistryAddVaultOptOutsRequestVaultAccountIdsInner.md)
 - [AddressRegistryAddVaultOptOutsResponse](docs/AddressRegistryAddVaultOptOutsResponse.md)
 - [AddressRegistryCreateProofOfOwnershipRequest](docs/AddressRegistryCreateProofOfOwnershipRequest.md)
 - [AddressRegistryCreateProofOfOwnershipResponse](docs/AddressRegistryCreateProofOfOwnershipResponse.md)
 - [AddressRegistryCustomerRegistryResponse](docs/AddressRegistryCustomerRegistryResponse.md)
 - [AddressRegistryGetVaultOptOutResponse](docs/AddressRegistryGetVaultOptOutResponse.md)
 - [AddressRegistryLegalEntity](docs/AddressRegistryLegalEntity.md)
 - [AddressRegistryListVaultOptOutsResponse](docs/AddressRegistryListVaultOptOutsResponse.md)
 - [AddressRegistryRemoveAllVaultOptOutsResponse](docs/AddressRegistryRemoveAllVaultOptOutsResponse.md)
 - [AddressRegistryRemoveVaultOptOutResponse](docs/AddressRegistryRemoveVaultOptOutResponse.md)
 - [AddressRegistryTenantRegistryResponse](docs/AddressRegistryTenantRegistryResponse.md)
 - [AddressRegistryVaultListOrder](docs/AddressRegistryVaultListOrder.md)
 - [AddressRegistryVaultOptOutItem](docs/AddressRegistryVaultOptOutItem.md)
 - [AddressRegistryVerifyProofOfOwnershipRequest](docs/AddressRegistryVerifyProofOfOwnershipRequest.md)
 - [AddressRegistryVerifyProofOfOwnershipResponse](docs/AddressRegistryVerifyProofOfOwnershipResponse.md)
 - [AddressReverseLookupResponse](docs/AddressReverseLookupResponse.md)
 - [AddressesFilters](docs/AddressesFilters.md)
 - [AlertExposureTypeEnum](docs/AlertExposureTypeEnum.md)
 - [AlertLevelEnum](docs/AlertLevelEnum.md)
 - [AllowListPayload](docs/AllowListPayload.md)
 - [AllowlistEntry](docs/AllowlistEntry.md)
 - [AllowlistEntryResponse](docs/AllowlistEntryResponse.md)
 - [AllowlistEntryStatus](docs/AllowlistEntryStatus.md)
 - [AllowlistMetadata](docs/AllowlistMetadata.md)
 - [AllowlistResponse](docs/AllowlistResponse.md)
 - [AmlAlert](docs/AmlAlert.md)
 - [AmlBypassReasonEnum](docs/AmlBypassReasonEnum.md)
 - [AmlMatchedRule](docs/AmlMatchedRule.md)
 - [AmlRegistrationResult](docs/AmlRegistrationResult.md)
 - [AmlRegistrationResultFullPayload](docs/AmlRegistrationResultFullPayload.md)
 - [AmlResult](docs/AmlResult.md)
 - [AmlScreeningResult](docs/AmlScreeningResult.md)
 - [AmlStatusEnum](docs/AmlStatusEnum.md)
 - [AmlVerdictManualRequest](docs/AmlVerdictManualRequest.md)
 - [AmlVerdictManualResponse](docs/AmlVerdictManualResponse.md)
 - [AmountAndChainDescriptor](docs/AmountAndChainDescriptor.md)
 - [AmountConfig](docs/AmountConfig.md)
 - [AmountConfigCurrency](docs/AmountConfigCurrency.md)
 - [AmountInfo](docs/AmountInfo.md)
 - [AmountOverTimeConfig](docs/AmountOverTimeConfig.md)
 - [AmountRange](docs/AmountRange.md)
 - [AmountRangeMinMax](docs/AmountRangeMinMax.md)
 - [AmountRangeMinMax2](docs/AmountRangeMinMax2.md)
 - [ApiUsersPaginatedResponse](docs/ApiUsersPaginatedResponse.md)
 - [ApprovalApiKey](docs/ApprovalApiKey.md)
 - [ApprovalApiPublicKey](docs/ApprovalApiPublicKey.md)
 - [ApprovalRequest](docs/ApprovalRequest.md)
 - [ApprovalRequestItem](docs/ApprovalRequestItem.md)
 - [ApproveApprovalRequest](docs/ApproveApprovalRequest.md)
 - [ApproversConfig](docs/ApproversConfig.md)
 - [ApproversConfigApprovalGroupsInner](docs/ApproversConfigApprovalGroupsInner.md)
 - [Apy](docs/Apy.md)
 - [ArsConfigResponse](docs/ArsConfigResponse.md)
 - [Asset](docs/Asset.md)
 - [AssetAlreadyExistHttpError](docs/AssetAlreadyExistHttpError.md)
 - [AssetAmount](docs/AssetAmount.md)
 - [AssetBadRequestErrorResponse](docs/AssetBadRequestErrorResponse.md)
 - [AssetClass](docs/AssetClass.md)
 - [AssetConfig](docs/AssetConfig.md)
 - [AssetConflictErrorResponse](docs/AssetConflictErrorResponse.md)
 - [AssetDetailsMetadata](docs/AssetDetailsMetadata.md)
 - [AssetDetailsOnchain](docs/AssetDetailsOnchain.md)
 - [AssetFeature](docs/AssetFeature.md)
 - [AssetForbiddenErrorResponse](docs/AssetForbiddenErrorResponse.md)
 - [AssetInternalServerErrorResponse](docs/AssetInternalServerErrorResponse.md)
 - [AssetMedia](docs/AssetMedia.md)
 - [AssetMediaAttributes](docs/AssetMediaAttributes.md)
 - [AssetMetadata](docs/AssetMetadata.md)
 - [AssetMetadataDto](docs/AssetMetadataDto.md)
 - [AssetMetadataRequest](docs/AssetMetadataRequest.md)
 - [AssetNotFoundErrorResponse](docs/AssetNotFoundErrorResponse.md)
 - [AssetNote](docs/AssetNote.md)
 - [AssetNoteRequest](docs/AssetNoteRequest.md)
 - [AssetOnchain](docs/AssetOnchain.md)
 - [AssetPriceForbiddenErrorResponse](docs/AssetPriceForbiddenErrorResponse.md)
 - [AssetPriceNotFoundErrorResponse](docs/AssetPriceNotFoundErrorResponse.md)
 - [AssetPriceResponse](docs/AssetPriceResponse.md)
 - [AssetResponse](docs/AssetResponse.md)
 - [AssetScope](docs/AssetScope.md)
 - [AssetTypeResponse](docs/AssetTypeResponse.md)
 - [AssetWallet](docs/AssetWallet.md)
 - [AssignVaultsToLegalEntityRequest](docs/AssignVaultsToLegalEntityRequest.md)
 - [AssignVaultsToLegalEntityResponse](docs/AssignVaultsToLegalEntityResponse.md)
 - [AttachDetachUtxoLabelsRequest](docs/AttachDetachUtxoLabelsRequest.md)
 - [AttachDetachUtxoLabelsResponse](docs/AttachDetachUtxoLabelsResponse.md)
 - [AuditEventTypeEnum](docs/AuditEventTypeEnum.md)
 - [AuditLogData](docs/AuditLogData.md)
 - [AuditLogEntry](docs/AuditLogEntry.md)
 - [AuditorData](docs/AuditorData.md)
 - [AuthorizationGroups](docs/AuthorizationGroups.md)
 - [AuthorizationInfo](docs/AuthorizationInfo.md)
 - [AutoApproveProtectedTagsOnVaultCreation](docs/AutoApproveProtectedTagsOnVaultCreation.md)
 - [AutomationSettingsRequest](docs/AutomationSettingsRequest.md)
 - [AutomationSettingsResponse](docs/AutomationSettingsResponse.md)
 - [BalanceHistoryItemDto](docs/BalanceHistoryItemDto.md)
 - [BalanceHistoryPagedResponse](docs/BalanceHistoryPagedResponse.md)
 - [BalanceHistoryPagedResponse2](docs/BalanceHistoryPagedResponse2.md)
 - [BankAddress](docs/BankAddress.md)
 - [BaseProvider](docs/BaseProvider.md)
 - [BasicAddressRequest](docs/BasicAddressRequest.md)
 - [BlockInfo](docs/BlockInfo.md)
 - [Blockchain](docs/Blockchain.md)
 - [BlockchainAddress](docs/BlockchainAddress.md)
 - [BlockchainDeclaredProperties](docs/BlockchainDeclaredProperties.md)
 - [BlockchainDestination](docs/BlockchainDestination.md)
 - [BlockchainEnvironment](docs/BlockchainEnvironment.md)
 - [BlockchainExplorer](docs/BlockchainExplorer.md)
 - [BlockchainMedia](docs/BlockchainMedia.md)
 - [BlockchainMetadata](docs/BlockchainMetadata.md)
 - [BlockchainNotFoundErrorResponse](docs/BlockchainNotFoundErrorResponse.md)
 - [BlockchainOnchain](docs/BlockchainOnchain.md)
 - [BlockchainResponse](docs/BlockchainResponse.md)
 - [BlockchainRpcAuth](docs/BlockchainRpcAuth.md)
 - [BlockchainSortField](docs/BlockchainSortField.md)
 - [BlockchainStateFilter](docs/BlockchainStateFilter.md)
 - [BlockchainTransfer](docs/BlockchainTransfer.md)
 - [BpsFee](docs/BpsFee.md)
 - [BulkProofOfOwnership](docs/BulkProofOfOwnership.md)
 - [BulkSigningKey](docs/BulkSigningKey.md)
 - [BulkSigningKeyJob](docs/BulkSigningKeyJob.md)
 - [BulkTransfer](docs/BulkTransfer.md)
 - [BulkTransferAsset](docs/BulkTransferAsset.md)
 - [BulkTransferBase](docs/BulkTransferBase.md)
 - [BulkTransferBatch](docs/BulkTransferBatch.md)
 - [BulkTransferBatchesPagedResponse](docs/BulkTransferBatchesPagedResponse.md)
 - [BulkTransferDetails](docs/BulkTransferDetails.md)
 - [BulkTransferListItem](docs/BulkTransferListItem.md)
 - [BulkTransferListItemDetails](docs/BulkTransferListItemDetails.md)
 - [BulkTransferListSimulation](docs/BulkTransferListSimulation.md)
 - [BulkTransferListSimulationDetails](docs/BulkTransferListSimulationDetails.md)
 - [BulkTransferListStatus](docs/BulkTransferListStatus.md)
 - [BulkTransferListStatusFilter](docs/BulkTransferListStatusFilter.md)
 - [BulkTransferSimulation](docs/BulkTransferSimulation.md)
 - [BulkTransferSimulationBase](docs/BulkTransferSimulationBase.md)
 - [BulkTransferSimulationDetails](docs/BulkTransferSimulationDetails.md)
 - [BulkTransferValidationSummary](docs/BulkTransferValidationSummary.md)
 - [BulkTransfersPagedResponse](docs/BulkTransfersPagedResponse.md)
 - [BusinessEntityTypeEnum](docs/BusinessEntityTypeEnum.md)
 - [BusinessIdentification](docs/BusinessIdentification.md)
 - [ByorkConfigResponse](docs/ByorkConfigResponse.md)
 - [ByorkSetTimeoutsRequest](docs/ByorkSetTimeoutsRequest.md)
 - [ByorkSetVerdictEnum](docs/ByorkSetVerdictEnum.md)
 - [ByorkTimeoutRange](docs/ByorkTimeoutRange.md)
 - [ByorkVerdictEnum](docs/ByorkVerdictEnum.md)
 - [ByorkVerdictRequest](docs/ByorkVerdictRequest.md)
 - [ByorkVerdictResponse](docs/ByorkVerdictResponse.md)
 - [ByorkVerdictResponseStatusEnum](docs/ByorkVerdictResponseStatusEnum.md)
 - [BypassReasonEnum](docs/BypassReasonEnum.md)
 - [CallAccepted](docs/CallAccepted.md)
 - [CallbackHandler](docs/CallbackHandler.md)
 - [CallbackHandlerRequest](docs/CallbackHandlerRequest.md)
 - [CancelTransactionResponse](docs/CancelTransactionResponse.md)
 - [CantonCall](docs/CantonCall.md)
 - [CantonCallAllowListAdd](docs/CantonCallAllowListAdd.md)
 - [CantonCallAllowListRemove](docs/CantonCallAllowListRemove.md)
 - [CantonCallCreateCommand](docs/CantonCallCreateCommand.md)
 - [CantonCallCreateCommandItem](docs/CantonCallCreateCommandItem.md)
 - [CantonCallDetails](docs/CantonCallDetails.md)
 - [CantonCallEndInvestorInvite](docs/CantonCallEndInvestorInvite.md)
 - [CantonCallEndInvestorInviteCancel](docs/CantonCallEndInvestorInviteCancel.md)
 - [CantonCallEndInvestorOffboard](docs/CantonCallEndInvestorOffboard.md)
 - [CantonCallExerciseCommand](docs/CantonCallExerciseCommand.md)
 - [CantonCallExerciseCommandItem](docs/CantonCallExerciseCommandItem.md)
 - [CantonCallGeneric](docs/CantonCallGeneric.md)
 - [CantonCallGenericPayload](docs/CantonCallGenericPayload.md)
 - [CantonCallJsCommands](docs/CantonCallJsCommands.md)
 - [CantonCallJsCommandsCommandsInner](docs/CantonCallJsCommandsCommandsInner.md)
 - [CantonCallParticipantOnboarding](docs/CantonCallParticipantOnboarding.md)
 - [CantonDetails](docs/CantonDetails.md)
 - [CantonDomainEnum](docs/CantonDomainEnum.md)
 - [CantonGenericCallDetails](docs/CantonGenericCallDetails.md)
 - [CantonOfferResponseDetails](docs/CantonOfferResponseDetails.md)
 - [CantonSettlementDetails](docs/CantonSettlementDetails.md)
 - [CantonVendorEnum](docs/CantonVendorEnum.md)
 - [ChainDescriptor](docs/ChainDescriptor.md)
 - [ChainInfoResponse](docs/ChainInfoResponse.md)
 - [ChannelDvnConfigWithConfirmations](docs/ChannelDvnConfigWithConfirmations.md)
 - [ChapsAddress](docs/ChapsAddress.md)
 - [ChapsDestination](docs/ChapsDestination.md)
 - [ChapsPaymentInfo](docs/ChapsPaymentInfo.md)
 - [CipsAddress](docs/CipsAddress.md)
 - [CipsDestination](docs/CipsDestination.md)
 - [CipsPaymentInfo](docs/CipsPaymentInfo.md)
 - [ClaimRewardsRequest](docs/ClaimRewardsRequest.md)
 - [CollectionBurnRequestDto](docs/CollectionBurnRequestDto.md)
 - [CollectionBurnResponseDto](docs/CollectionBurnResponseDto.md)
 - [CollectionDeployRequestDto](docs/CollectionDeployRequestDto.md)
 - [CollectionLinkDto](docs/CollectionLinkDto.md)
 - [CollectionMetadataDto](docs/CollectionMetadataDto.md)
 - [CollectionMintRequestDto](docs/CollectionMintRequestDto.md)
 - [CollectionMintResponseDto](docs/CollectionMintResponseDto.md)
 - [CollectionOwnershipResponse](docs/CollectionOwnershipResponse.md)
 - [CollectionTokenMetadataAttributeDto](docs/CollectionTokenMetadataAttributeDto.md)
 - [CollectionTokenMetadataDto](docs/CollectionTokenMetadataDto.md)
 - [CollectionType](docs/CollectionType.md)
 - [ComplianceRequirement](docs/ComplianceRequirement.md)
 - [ComplianceResultFullPayload](docs/ComplianceResultFullPayload.md)
 - [ComplianceResultStatusesEnum](docs/ComplianceResultStatusesEnum.md)
 - [ComplianceResults](docs/ComplianceResults.md)
 - [ComplianceScreeningResult](docs/ComplianceScreeningResult.md)
 - [ComplianceScreeningResultFullPayload](docs/ComplianceScreeningResultFullPayload.md)
 - [ComplianceScreeningStatusEnum](docs/ComplianceScreeningStatusEnum.md)
 - [ConfigChangeRequestStatus](docs/ConfigChangeRequestStatus.md)
 - [ConfigConversionOperationSnapshot](docs/ConfigConversionOperationSnapshot.md)
 - [ConfigDisbursementOperationSnapshot](docs/ConfigDisbursementOperationSnapshot.md)
 - [ConfigOperation](docs/ConfigOperation.md)
 - [ConfigOperationSnapshot](docs/ConfigOperationSnapshot.md)
 - [ConfigOperationStatus](docs/ConfigOperationStatus.md)
 - [ConfigTransferOperationSnapshot](docs/ConfigTransferOperationSnapshot.md)
 - [ConnectedAccount](docs/ConnectedAccount.md)
 - [ConnectedAccountApprovalStatus](docs/ConnectedAccountApprovalStatus.md)
 - [ConnectedAccountAssetType](docs/ConnectedAccountAssetType.md)
 - [ConnectedAccountBalances](docs/ConnectedAccountBalances.md)
 - [ConnectedAccountBalancesResponse](docs/ConnectedAccountBalancesResponse.md)
 - [ConnectedAccountCapability](docs/ConnectedAccountCapability.md)
 - [ConnectedAccountCredit](docs/ConnectedAccountCredit.md)
 - [ConnectedAccountErrorResponse](docs/ConnectedAccountErrorResponse.md)
 - [ConnectedAccountManifest](docs/ConnectedAccountManifest.md)
 - [ConnectedAccountRateResponse](docs/ConnectedAccountRateResponse.md)
 - [ConnectedAccountTotalBalance](docs/ConnectedAccountTotalBalance.md)
 - [ConnectedAccountTradingPair](docs/ConnectedAccountTradingPair.md)
 - [ConnectedAccountTradingPairSupportedType](docs/ConnectedAccountTradingPairSupportedType.md)
 - [ConnectedAccountTradingPairsResponse](docs/ConnectedAccountTradingPairsResponse.md)
 - [ConnectedAccountType](docs/ConnectedAccountType.md)
 - [ConnectedAccountsResponse](docs/ConnectedAccountsResponse.md)
 - [ConnectedSingleAccount](docs/ConnectedSingleAccount.md)
 - [ConnectedSingleAccountResponse](docs/ConnectedSingleAccountResponse.md)
 - [ConnectorStatusEnum](docs/ConnectorStatusEnum.md)
 - [ConnectorVerdictEnum](docs/ConnectorVerdictEnum.md)
 - [ConsoleUser](docs/ConsoleUser.md)
 - [Contact](docs/Contact.md)
 - [ContactApprovalRequest](docs/ContactApprovalRequest.md)
 - [ContactTag](docs/ContactTag.md)
 - [ContactTagAttachmentPending](docs/ContactTagAttachmentPending.md)
 - [ContactsPagedResponse](docs/ContactsPagedResponse.md)
 - [ContractAbiResponseDto](docs/ContractAbiResponseDto.md)
 - [ContractAbiResponseDtoAbiInner](docs/ContractAbiResponseDtoAbiInner.md)
 - [ContractAddressResponse](docs/ContractAddressResponse.md)
 - [ContractAttributes](docs/ContractAttributes.md)
 - [ContractDataDecodeDataType](docs/ContractDataDecodeDataType.md)
 - [ContractDataDecodeError](docs/ContractDataDecodeError.md)
 - [ContractDataDecodeRequest](docs/ContractDataDecodeRequest.md)
 - [ContractDataDecodeRequestData](docs/ContractDataDecodeRequestData.md)
 - [ContractDataDecodeResponseParams](docs/ContractDataDecodeResponseParams.md)
 - [ContractDataDecodedResponse](docs/ContractDataDecodedResponse.md)
 - [ContractDataLogDataParam](docs/ContractDataLogDataParam.md)
 - [ContractDeployRequest](docs/ContractDeployRequest.md)
 - [ContractDeployResponse](docs/ContractDeployResponse.md)
 - [ContractDoc](docs/ContractDoc.md)
 - [ContractMetadataDto](docs/ContractMetadataDto.md)
 - [ContractMethodConfig](docs/ContractMethodConfig.md)
 - [ContractMethodPattern](docs/ContractMethodPattern.md)
 - [ContractTemplateDto](docs/ContractTemplateDto.md)
 - [ContractUploadRequest](docs/ContractUploadRequest.md)
 - [ContractWithAbiDto](docs/ContractWithAbiDto.md)
 - [ConversionConfigOperation](docs/ConversionConfigOperation.md)
 - [ConversionOperationConfigParams](docs/ConversionOperationConfigParams.md)
 - [ConversionOperationExecution](docs/ConversionOperationExecution.md)
 - [ConversionOperationExecutionOutput](docs/ConversionOperationExecutionOutput.md)
 - [ConversionOperationExecutionParams](docs/ConversionOperationExecutionParams.md)
 - [ConversionOperationExecutionParamsExecutionParams](docs/ConversionOperationExecutionParamsExecutionParams.md)
 - [ConversionOperationFailure](docs/ConversionOperationFailure.md)
 - [ConversionOperationPreview](docs/ConversionOperationPreview.md)
 - [ConversionOperationPreviewOutput](docs/ConversionOperationPreviewOutput.md)
 - [ConversionOperationType](docs/ConversionOperationType.md)
 - [ConversionValidationFailure](docs/ConversionValidationFailure.md)
 - [ConvertAssetsRequest](docs/ConvertAssetsRequest.md)
 - [ConvertAssetsResponse](docs/ConvertAssetsResponse.md)
 - [Cosigner](docs/Cosigner.md)
 - [CosignerApiUser](docs/CosignerApiUser.md)
 - [CosignerVersion](docs/CosignerVersion.md)
 - [CosignerVersionInstaller](docs/CosignerVersionInstaller.md)
 - [CosignersPaginatedResponse](docs/CosignersPaginatedResponse.md)
 - [CounterpartyGroup](docs/CounterpartyGroup.md)
 - [CounterpartyGroupsPaginatedResponse](docs/CounterpartyGroupsPaginatedResponse.md)
 - [CreateAPIUser](docs/CreateAPIUser.md)
 - [CreateAddressRequest](docs/CreateAddressRequest.md)
 - [CreateAddressResponse](docs/CreateAddressResponse.md)
 - [CreateAddressesReportRequest](docs/CreateAddressesReportRequest.md)
 - [CreateAssetsRequest](docs/CreateAssetsRequest.md)
 - [CreateBlockchainRequest](docs/CreateBlockchainRequest.md)
 - [CreateBlockchainResponse](docs/CreateBlockchainResponse.md)
 - [CreateBulkSigningKeys](docs/CreateBulkSigningKeys.md)
 - [CreateBulkSigningKeysResponse](docs/CreateBulkSigningKeysResponse.md)
 - [CreateBulkTransferRequest](docs/CreateBulkTransferRequest.md)
 - [CreateConfigOperationRequest](docs/CreateConfigOperationRequest.md)
 - [CreateConnectionRequest](docs/CreateConnectionRequest.md)
 - [CreateConnectionResponse](docs/CreateConnectionResponse.md)
 - [CreateConsoleUser](docs/CreateConsoleUser.md)
 - [CreateContractRequest](docs/CreateContractRequest.md)
 - [CreateConversionConfigOperationRequest](docs/CreateConversionConfigOperationRequest.md)
 - [CreateCounterpartyGroupRequest](docs/CreateCounterpartyGroupRequest.md)
 - [CreateDisbursementConfigOperationRequest](docs/CreateDisbursementConfigOperationRequest.md)
 - [CreateEarnActionRequest](docs/CreateEarnActionRequest.md)
 - [CreateEarnActionResponse](docs/CreateEarnActionResponse.md)
 - [CreateInternalTransferRequest](docs/CreateInternalTransferRequest.md)
 - [CreateInternalWalletAssetRequest](docs/CreateInternalWalletAssetRequest.md)
 - [CreateMultichainTokenRequest](docs/CreateMultichainTokenRequest.md)
 - [CreateMultipleAccountsRequest](docs/CreateMultipleAccountsRequest.md)
 - [CreateMultipleDepositAddressesJobStatus](docs/CreateMultipleDepositAddressesJobStatus.md)
 - [CreateMultipleDepositAddressesRequest](docs/CreateMultipleDepositAddressesRequest.md)
 - [CreateMultipleVaultAccountsJobStatus](docs/CreateMultipleVaultAccountsJobStatus.md)
 - [CreateNcwConnectionRequest](docs/CreateNcwConnectionRequest.md)
 - [CreateNetworkIdRequest](docs/CreateNetworkIdRequest.md)
 - [CreateOffersRequest](docs/CreateOffersRequest.md)
 - [CreateOmnibusAddressesRequest](docs/CreateOmnibusAddressesRequest.md)
 - [CreateOmnibusAddressesResponse](docs/CreateOmnibusAddressesResponse.md)
 - [CreateOrderRequest](docs/CreateOrderRequest.md)
 - [CreatePayoutRequest](docs/CreatePayoutRequest.md)
 - [CreateQuote](docs/CreateQuote.md)
 - [CreateQuoteScopeInner](docs/CreateQuoteScopeInner.md)
 - [CreateReportRequest](docs/CreateReportRequest.md)
 - [CreateReportResponse](docs/CreateReportResponse.md)
 - [CreateSigningKeyDto](docs/CreateSigningKeyDto.md)
 - [CreateSigningKeyDtoProofOfOwnership](docs/CreateSigningKeyDtoProofOfOwnership.md)
 - [CreateTagRequest](docs/CreateTagRequest.md)
 - [CreateTempoTransferRequest](docs/CreateTempoTransferRequest.md)
 - [CreateTempoTransferResponse](docs/CreateTempoTransferResponse.md)
 - [CreateTokenRequestDto](docs/CreateTokenRequestDto.md)
 - [CreateTokenRequestDtoCreateParams](docs/CreateTokenRequestDtoCreateParams.md)
 - [CreateTransactionResponse](docs/CreateTransactionResponse.md)
 - [CreateTransferConfigOperationRequest](docs/CreateTransferConfigOperationRequest.md)
 - [CreateUserGroupResponse](docs/CreateUserGroupResponse.md)
 - [CreateValidationKeyDto](docs/CreateValidationKeyDto.md)
 - [CreateValidationKeyResponseDto](docs/CreateValidationKeyResponseDto.md)
 - [CreateVaultAccountConnectionRequest](docs/CreateVaultAccountConnectionRequest.md)
 - [CreateVaultAccountRequest](docs/CreateVaultAccountRequest.md)
 - [CreateVaultAccountsReportRequest](docs/CreateVaultAccountsReportRequest.md)
 - [CreateVaultAssetResponse](docs/CreateVaultAssetResponse.md)
 - [CreateWalletRequest](docs/CreateWalletRequest.md)
 - [CreateWebhookCustomHeadersRequest](docs/CreateWebhookCustomHeadersRequest.md)
 - [CreateWebhookMtlsConfigRequest](docs/CreateWebhookMtlsConfigRequest.md)
 - [CreateWebhookOauthRequest](docs/CreateWebhookOauthRequest.md)
 - [CreateWebhookRequest](docs/CreateWebhookRequest.md)
 - [CreateWorkflowExecutionRequestParamsInner](docs/CreateWorkflowExecutionRequestParamsInner.md)
 - [CurrentCosignerVersion](docs/CurrentCosignerVersion.md)
 - [CustomRoutingDest](docs/CustomRoutingDest.md)
 - [DAppAddressConfig](docs/DAppAddressConfig.md)
 - [DVPSettlement](docs/DVPSettlement.md)
 - [DVPSettlementType](docs/DVPSettlementType.md)
 - [DecodedLog](docs/DecodedLog.md)
 - [DecodedLog2](docs/DecodedLog2.md)
 - [DefaultNetworkRoutingDest](docs/DefaultNetworkRoutingDest.md)
 - [Delegation](docs/Delegation.md)
 - [DelegationBlockchainPositionInfo](docs/DelegationBlockchainPositionInfo.md)
 - [DelegationSummary](docs/DelegationSummary.md)
 - [DeleteApprovalApiKeyResponse](docs/DeleteApprovalApiKeyResponse.md)
 - [DeleteNetworkConnectionResponse](docs/DeleteNetworkConnectionResponse.md)
 - [DeleteNetworkIdResponse](docs/DeleteNetworkIdResponse.md)
 - [DeleteWebhookCustomHeadersResponse](docs/DeleteWebhookCustomHeadersResponse.md)
 - [DeleteWebhookMtlsConfigResponse](docs/DeleteWebhookMtlsConfigResponse.md)
 - [DeleteWebhookOauthResponse](docs/DeleteWebhookOauthResponse.md)
 - [DeployLayerZeroAdaptersRequest](docs/DeployLayerZeroAdaptersRequest.md)
 - [DeployableAddressResponse](docs/DeployableAddressResponse.md)
 - [DeployedContractNotFoundError](docs/DeployedContractNotFoundError.md)
 - [DeployedContractResponseDto](docs/DeployedContractResponseDto.md)
 - [DeployedContractsPaginatedResponse](docs/DeployedContractsPaginatedResponse.md)
 - [DepositFundsFromLinkedDDAResponse](docs/DepositFundsFromLinkedDDAResponse.md)
 - [DerivationPathConfig](docs/DerivationPathConfig.md)
 - [DesignatedSignersConfig](docs/DesignatedSignersConfig.md)
 - [Destination](docs/Destination.md)
 - [DestinationConfig](docs/DestinationConfig.md)
 - [DestinationTransferPeerPath](docs/DestinationTransferPeerPath.md)
 - [DestinationTransferPeerPathResponse](docs/DestinationTransferPeerPathResponse.md)
 - [DestinationType](docs/DestinationType.md)
 - [DirectAccess](docs/DirectAccess.md)
 - [DirectAccessProvider](docs/DirectAccessProvider.md)
 - [DirectAccessProviderInfo](docs/DirectAccessProviderInfo.md)
 - [DirectAccessResponse](docs/DirectAccessResponse.md)
 - [DirectAccessResponseInfo](docs/DirectAccessResponseInfo.md)
 - [DisbursementAmountInstruction](docs/DisbursementAmountInstruction.md)
 - [DisbursementConfigOperation](docs/DisbursementConfigOperation.md)
 - [DisbursementInstruction](docs/DisbursementInstruction.md)
 - [DisbursementInstructionOutput](docs/DisbursementInstructionOutput.md)
 - [DisbursementOperationConfigParams](docs/DisbursementOperationConfigParams.md)
 - [DisbursementOperationExecution](docs/DisbursementOperationExecution.md)
 - [DisbursementOperationExecutionOutput](docs/DisbursementOperationExecutionOutput.md)
 - [DisbursementOperationExecutionParams](docs/DisbursementOperationExecutionParams.md)
 - [DisbursementOperationExecutionParamsExecutionParams](docs/DisbursementOperationExecutionParamsExecutionParams.md)
 - [DisbursementOperationInput](docs/DisbursementOperationInput.md)
 - [DisbursementOperationPreview](docs/DisbursementOperationPreview.md)
 - [DisbursementOperationPreviewOutput](docs/DisbursementOperationPreviewOutput.md)
 - [DisbursementOperationPreviewOutputInstructionSetInner](docs/DisbursementOperationPreviewOutputInstructionSetInner.md)
 - [DisbursementOperationType](docs/DisbursementOperationType.md)
 - [DisbursementPercentageInstruction](docs/DisbursementPercentageInstruction.md)
 - [DisbursementValidationFailure](docs/DisbursementValidationFailure.md)
 - [DispatchPayoutResponse](docs/DispatchPayoutResponse.md)
 - [DraftResponse](docs/DraftResponse.md)
 - [DraftReviewAndValidationResponse](docs/DraftReviewAndValidationResponse.md)
 - [DropTransactionRequest](docs/DropTransactionRequest.md)
 - [DropTransactionResponse](docs/DropTransactionResponse.md)
 - [DtccOnboardingRejectPayload](docs/DtccOnboardingRejectPayload.md)
 - [DvnConfig](docs/DvnConfig.md)
 - [DvnConfigWithConfirmations](docs/DvnConfigWithConfirmations.md)
 - [EVMTokenCreateParamsDto](docs/EVMTokenCreateParamsDto.md)
 - [EarnAsset](docs/EarnAsset.md)
 - [EarnCurator](docs/EarnCurator.md)
 - [EarnMetadata](docs/EarnMetadata.md)
 - [EarnProvider](docs/EarnProvider.md)
 - [EditGasStationConfigurationResponse](docs/EditGasStationConfigurationResponse.md)
 - [EffectiveUtxoSelectionConfig](docs/EffectiveUtxoSelectionConfig.md)
 - [EmbeddedWallet](docs/EmbeddedWallet.md)
 - [EmbeddedWalletAccount](docs/EmbeddedWalletAccount.md)
 - [EmbeddedWalletAddressDetails](docs/EmbeddedWalletAddressDetails.md)
 - [EmbeddedWalletAlgoritm](docs/EmbeddedWalletAlgoritm.md)
 - [EmbeddedWalletAssetBalance](docs/EmbeddedWalletAssetBalance.md)
 - [EmbeddedWalletAssetResponse](docs/EmbeddedWalletAssetResponse.md)
 - [EmbeddedWalletAssetRewardInfo](docs/EmbeddedWalletAssetRewardInfo.md)
 - [EmbeddedWalletDevice](docs/EmbeddedWalletDevice.md)
 - [EmbeddedWalletDeviceKeySetupResponse](docs/EmbeddedWalletDeviceKeySetupResponse.md)
 - [EmbeddedWalletDeviceKeySetupResponseSetupStatusInner](docs/EmbeddedWalletDeviceKeySetupResponseSetupStatusInner.md)
 - [EmbeddedWalletLatestBackupKey](docs/EmbeddedWalletLatestBackupKey.md)
 - [EmbeddedWalletLatestBackupResponse](docs/EmbeddedWalletLatestBackupResponse.md)
 - [EmbeddedWalletPaginatedAddressesResponse](docs/EmbeddedWalletPaginatedAddressesResponse.md)
 - [EmbeddedWalletPaginatedAssetsResponse](docs/EmbeddedWalletPaginatedAssetsResponse.md)
 - [EmbeddedWalletPaginatedDevicesResponse](docs/EmbeddedWalletPaginatedDevicesResponse.md)
 - [EmbeddedWalletPaginatedWalletsResponse](docs/EmbeddedWalletPaginatedWalletsResponse.md)
 - [EmbeddedWalletRequiredAlgorithms](docs/EmbeddedWalletRequiredAlgorithms.md)
 - [EmbeddedWalletSetUpStatus](docs/EmbeddedWalletSetUpStatus.md)
 - [EmbeddedWalletSetupStatusResponse](docs/EmbeddedWalletSetupStatusResponse.md)
 - [EnableDevice](docs/EnableDevice.md)
 - [EnableWallet](docs/EnableWallet.md)
 - [EndInvestorPayload](docs/EndInvestorPayload.md)
 - [ErrorResponse](docs/ErrorResponse.md)
 - [ErrorResponseError](docs/ErrorResponseError.md)
 - [ErrorSchema](docs/ErrorSchema.md)
 - [EstimatedFeeDetails](docs/EstimatedFeeDetails.md)
 - [EstimatedNetworkFeeResponse](docs/EstimatedNetworkFeeResponse.md)
 - [EstimatedTransactionFeeResponse](docs/EstimatedTransactionFeeResponse.md)
 - [EthereumBlockchainData](docs/EthereumBlockchainData.md)
 - [EuropeanSEPAAddress](docs/EuropeanSEPAAddress.md)
 - [EuropeanSEPADestination](docs/EuropeanSEPADestination.md)
 - [ExchangeAccount](docs/ExchangeAccount.md)
 - [ExchangeAsset](docs/ExchangeAsset.md)
 - [ExchangeSettlementTransactionsResponse](docs/ExchangeSettlementTransactionsResponse.md)
 - [ExchangeTradingAccount](docs/ExchangeTradingAccount.md)
 - [ExchangeType](docs/ExchangeType.md)
 - [ExecutionConversionOperation](docs/ExecutionConversionOperation.md)
 - [ExecutionDisbursementOperation](docs/ExecutionDisbursementOperation.md)
 - [ExecutionOperationStatus](docs/ExecutionOperationStatus.md)
 - [ExecutionRequestBaseDetails](docs/ExecutionRequestBaseDetails.md)
 - [ExecutionRequestDetails](docs/ExecutionRequestDetails.md)
 - [ExecutionRequestDetailsType](docs/ExecutionRequestDetailsType.md)
 - [ExecutionResponseBaseDetails](docs/ExecutionResponseBaseDetails.md)
 - [ExecutionResponseDetails](docs/ExecutionResponseDetails.md)
 - [ExecutionScreeningOperation](docs/ExecutionScreeningOperation.md)
 - [ExecutionStepError](docs/ExecutionStepError.md)
 - [ExecutionStepStatusEnum](docs/ExecutionStepStatusEnum.md)
 - [ExecutionStepType](docs/ExecutionStepType.md)
 - [ExecutionTransferOperation](docs/ExecutionTransferOperation.md)
 - [Exposure](docs/Exposure.md)
 - [ExternalAccount](docs/ExternalAccount.md)
 - [ExternalAccountLocalBankAfrica](docs/ExternalAccountLocalBankAfrica.md)
 - [ExternalAccountMobileMoney](docs/ExternalAccountMobileMoney.md)
 - [ExternalAccountMobileMoneyProvider](docs/ExternalAccountMobileMoneyProvider.md)
 - [ExternalAccountMobileMoneyType](docs/ExternalAccountMobileMoneyType.md)
 - [ExternalAccountSenderInformation](docs/ExternalAccountSenderInformation.md)
 - [ExternalAccountType](docs/ExternalAccountType.md)
 - [ExternalWalletAsset](docs/ExternalWalletAsset.md)
 - [ExtraParameters](docs/ExtraParameters.md)
 - [Failure](docs/Failure.md)
 - [FailureReason](docs/FailureReason.md)
 - [FedwireAddress](docs/FedwireAddress.md)
 - [FedwireDestination](docs/FedwireDestination.md)
 - [FedwirePaymentInfo](docs/FedwirePaymentInfo.md)
 - [Fee](docs/Fee.md)
 - [FeeBreakdown](docs/FeeBreakdown.md)
 - [FeeInfo](docs/FeeInfo.md)
 - [FeeLevel](docs/FeeLevel.md)
 - [FeePayerInfo](docs/FeePayerInfo.md)
 - [FeePropertiesDetails](docs/FeePropertiesDetails.md)
 - [FeeTypeEnum](docs/FeeTypeEnum.md)
 - [FetchAbiRequestDto](docs/FetchAbiRequestDto.md)
 - [FiatAccount](docs/FiatAccount.md)
 - [FiatAccountType](docs/FiatAccountType.md)
 - [FiatAsset](docs/FiatAsset.md)
 - [FiatDestination](docs/FiatDestination.md)
 - [FiatPaymentMetadata](docs/FiatPaymentMetadata.md)
 - [FiatTransfer](docs/FiatTransfer.md)
 - [FixedAmountTypeEnum](docs/FixedAmountTypeEnum.md)
 - [FixedFee](docs/FixedFee.md)
 - [FlowDirection](docs/FlowDirection.md)
 - [FokTimeInForce](docs/FokTimeInForce.md)
 - [FpsHkAddress](docs/FpsHkAddress.md)
 - [FpsHkDestination](docs/FpsHkDestination.md)
 - [FpsHkPaymentInfo](docs/FpsHkPaymentInfo.md)
 - [FpsUkAddress](docs/FpsUkAddress.md)
 - [FpsUkDestination](docs/FpsUkDestination.md)
 - [FpsUkPaymentInfo](docs/FpsUkPaymentInfo.md)
 - [FreezeTransactionResponse](docs/FreezeTransactionResponse.md)
 - [FunctionDoc](docs/FunctionDoc.md)
 - [Funds](docs/Funds.md)
 - [FundsAssessment](docs/FundsAssessment.md)
 - [FundsAssessmentStatus](docs/FundsAssessmentStatus.md)
 - [FundsAssessmentSummary](docs/FundsAssessmentSummary.md)
 - [FundsBalance](docs/FundsBalance.md)
 - [FundsFeeCheck](docs/FundsFeeCheck.md)
 - [FundsIssue](docs/FundsIssue.md)
 - [GasStationConfiguration](docs/GasStationConfiguration.md)
 - [GasStationConfigurationResponse](docs/GasStationConfigurationResponse.md)
 - [GasStationPropertiesResponse](docs/GasStationPropertiesResponse.md)
 - [GaslessInfo](docs/GaslessInfo.md)
 - [GasslessStandardConfigurations](docs/GasslessStandardConfigurations.md)
 - [GasslessStandardConfigurationsGaslessStandardConfigurationsValue](docs/GasslessStandardConfigurationsGaslessStandardConfigurationsValue.md)
 - [GenieChatMessage](docs/GenieChatMessage.md)
 - [GenieCreateSessionResponse](docs/GenieCreateSessionResponse.md)
 - [GenieSendMessageRequest](docs/GenieSendMessageRequest.md)
 - [GetAPIUsersResponse](docs/GetAPIUsersResponse.md)
 - [GetActionResponse](docs/GetActionResponse.md)
 - [GetActionsResponse](docs/GetActionsResponse.md)
 - [GetAuditLogsResponse](docs/GetAuditLogsResponse.md)
 - [GetAutomationSettingsResponse](docs/GetAutomationSettingsResponse.md)
 - [GetBillingInfoResponse](docs/GetBillingInfoResponse.md)
 - [GetBlockchainByIdResponse](docs/GetBlockchainByIdResponse.md)
 - [GetBulkSigningKeysJobsResponse](docs/GetBulkSigningKeysJobsResponse.md)
 - [GetByorkVerdictResponse](docs/GetByorkVerdictResponse.md)
 - [GetConnectedAccountsCredentialsPublicKeyResponse](docs/GetConnectedAccountsCredentialsPublicKeyResponse.md)
 - [GetConnectionsResponse](docs/GetConnectionsResponse.md)
 - [GetConsoleUsersResponse](docs/GetConsoleUsersResponse.md)
 - [GetDeployableAddressRequest](docs/GetDeployableAddressRequest.md)
 - [GetExchangeAccountsCredentialsPublicKeyResponse](docs/GetExchangeAccountsCredentialsPublicKeyResponse.md)
 - [GetFilterParameter](docs/GetFilterParameter.md)
 - [GetFindingsExternalResponse](docs/GetFindingsExternalResponse.md)
 - [GetLayerZeroDvnConfigResponse](docs/GetLayerZeroDvnConfigResponse.md)
 - [GetLayerZeroPeersResponse](docs/GetLayerZeroPeersResponse.md)
 - [GetLinkedCollectionsPaginatedResponse](docs/GetLinkedCollectionsPaginatedResponse.md)
 - [GetMaxBipIndexUsedResponse](docs/GetMaxBipIndexUsedResponse.md)
 - [GetMaxSpendableAmountResponse](docs/GetMaxSpendableAmountResponse.md)
 - [GetMpcKeysResponse](docs/GetMpcKeysResponse.md)
 - [GetNFTsResponse](docs/GetNFTsResponse.md)
 - [GetOmnibusBalancesResponse](docs/GetOmnibusBalancesResponse.md)
 - [GetOpportunitiesResponse](docs/GetOpportunitiesResponse.md)
 - [GetOrdersResponse](docs/GetOrdersResponse.md)
 - [GetOtaStatusResponse](docs/GetOtaStatusResponse.md)
 - [GetOwnershipTokensResponse](docs/GetOwnershipTokensResponse.md)
 - [GetPagedExchangeAccountsResponse](docs/GetPagedExchangeAccountsResponse.md)
 - [GetPagedExchangeAccountsResponsePaging](docs/GetPagedExchangeAccountsResponsePaging.md)
 - [GetPositionsResponse](docs/GetPositionsResponse.md)
 - [GetProvidersResponse](docs/GetProvidersResponse.md)
 - [GetScreeningResultResponse](docs/GetScreeningResultResponse.md)
 - [GetSigningKeyResponseDto](docs/GetSigningKeyResponseDto.md)
 - [GetTestWalletAddressResponse](docs/GetTestWalletAddressResponse.md)
 - [GetTransactionOperation](docs/GetTransactionOperation.md)
 - [GetValidationKeyResponseDto](docs/GetValidationKeyResponseDto.md)
 - [GetWhitelistIpAddressesResponse](docs/GetWhitelistIpAddressesResponse.md)
 - [GetWorkflowResponse](docs/GetWorkflowResponse.md)
 - [GetWorkspaceStatusResponse](docs/GetWorkspaceStatusResponse.md)
 - [GleifData](docs/GleifData.md)
 - [GleifOtherLegalEntityName](docs/GleifOtherLegalEntityName.md)
 - [HttpContractDoesNotExistError](docs/HttpContractDoesNotExistError.md)
 - [IbanAddress](docs/IbanAddress.md)
 - [IbanDestination](docs/IbanDestination.md)
 - [IbanPaymentInfo](docs/IbanPaymentInfo.md)
 - [Identification](docs/Identification.md)
 - [IdentificationPolicyOverride](docs/IdentificationPolicyOverride.md)
 - [IdlType](docs/IdlType.md)
 - [InitiatorConfig](docs/InitiatorConfig.md)
 - [InitiatorConfigPattern](docs/InitiatorConfigPattern.md)
 - [InstaPayAddress](docs/InstaPayAddress.md)
 - [InstaPayDestination](docs/InstaPayDestination.md)
 - [InstaPayPaymentInfo](docs/InstaPayPaymentInfo.md)
 - [InstructionAmount](docs/InstructionAmount.md)
 - [InteracAddress](docs/InteracAddress.md)
 - [InteracDestination](docs/InteracDestination.md)
 - [InteracPaymentInfo](docs/InteracPaymentInfo.md)
 - [InternalReference](docs/InternalReference.md)
 - [InternalTransferAddress](docs/InternalTransferAddress.md)
 - [InternalTransferDestination](docs/InternalTransferDestination.md)
 - [InternalTransferResponse](docs/InternalTransferResponse.md)
 - [InvalidParamaterValueError](docs/InvalidParamaterValueError.md)
 - [InvalidTransferRequest](docs/InvalidTransferRequest.md)
 - [InvalidTransferRequestsPagedResponse](docs/InvalidTransferRequestsPagedResponse.md)
 - [InvestAssetClass](docs/InvestAssetClass.md)
 - [InvestAverageAnnualTotalReturns](docs/InvestAverageAnnualTotalReturns.md)
 - [InvestBpsFee](docs/InvestBpsFee.md)
 - [InvestCostBasisMethod](docs/InvestCostBasisMethod.md)
 - [InvestEligibility](docs/InvestEligibility.md)
 - [InvestEligibilityGranularity](docs/InvestEligibilityGranularity.md)
 - [InvestEligibilitySource](docs/InvestEligibilitySource.md)
 - [InvestEligibilityState](docs/InvestEligibilityState.md)
 - [InvestExpenseRatio](docs/InvestExpenseRatio.md)
 - [InvestFee](docs/InvestFee.md)
 - [InvestFeeType](docs/InvestFeeType.md)
 - [InvestFixedFee](docs/InvestFixedFee.md)
 - [InvestGetEligibilityResponse](docs/InvestGetEligibilityResponse.md)
 - [InvestGetPositionsResponse](docs/InvestGetPositionsResponse.md)
 - [InvestGetProductsResponse](docs/InvestGetProductsResponse.md)
 - [InvestGetProvidersResponse](docs/InvestGetProvidersResponse.md)
 - [InvestMinimumAmountRange](docs/InvestMinimumAmountRange.md)
 - [InvestOrderExecutionStep](docs/InvestOrderExecutionStep.md)
 - [InvestOrderSide](docs/InvestOrderSide.md)
 - [InvestOrderTicketDisclosures](docs/InvestOrderTicketDisclosures.md)
 - [InvestPosition](docs/InvestPosition.md)
 - [InvestPositionLatestOrder](docs/InvestPositionLatestOrder.md)
 - [InvestPositionOrderSummary](docs/InvestPositionOrderSummary.md)
 - [InvestPositionStatus](docs/InvestPositionStatus.md)
 - [InvestProduct](docs/InvestProduct.md)
 - [InvestProductDisclosures](docs/InvestProductDisclosures.md)
 - [InvestProductPerformance](docs/InvestProductPerformance.md)
 - [InvestProvider](docs/InvestProvider.md)
 - [InvestProviderDisclosures](docs/InvestProviderDisclosures.md)
 - [InvestProviderType](docs/InvestProviderType.md)
 - [InvestPurchaseType](docs/InvestPurchaseType.md)
 - [InvestSecuritiesStatus](docs/InvestSecuritiesStatus.md)
 - [InvestTradingPair](docs/InvestTradingPair.md)
 - [InvestYieldBasis](docs/InvestYieldBasis.md)
 - [IssueApiUserPairingTokenResponse](docs/IssueApiUserPairingTokenResponse.md)
 - [JobCreated](docs/JobCreated.md)
 - [JsActiveContract](docs/JsActiveContract.md)
 - [LatestCosignerVersion](docs/LatestCosignerVersion.md)
 - [LayerZeroAdapterCreateParams](docs/LayerZeroAdapterCreateParams.md)
 - [LbtPaymentInfo](docs/LbtPaymentInfo.md)
 - [LeanAbiFunction](docs/LeanAbiFunction.md)
 - [LeanContractDto](docs/LeanContractDto.md)
 - [LeanDeployedContractResponseDto](docs/LeanDeployedContractResponseDto.md)
 - [LegalEntityRegistration](docs/LegalEntityRegistration.md)
 - [LeiStatus](docs/LeiStatus.md)
 - [LimitExecutionRequestDetails](docs/LimitExecutionRequestDetails.md)
 - [LimitExecutionResponseDetails](docs/LimitExecutionResponseDetails.md)
 - [LimitTypeDetails](docs/LimitTypeDetails.md)
 - [LimitTypeEnum](docs/LimitTypeEnum.md)
 - [LinkedTokensCount](docs/LinkedTokensCount.md)
 - [ListApprovalApiKeysResponse](docs/ListApprovalApiKeysResponse.md)
 - [ListApprovalsResponse](docs/ListApprovalsResponse.md)
 - [ListAssetsResponse](docs/ListAssetsResponse.md)
 - [ListBlockchainsResponse](docs/ListBlockchainsResponse.md)
 - [ListBlockchainsResponse2](docs/ListBlockchainsResponse2.md)
 - [ListBulkTransferAssetsResponse](docs/ListBulkTransferAssetsResponse.md)
 - [ListLegalEntitiesResponse](docs/ListLegalEntitiesResponse.md)
 - [ListOmnibusAddressesResponse](docs/ListOmnibusAddressesResponse.md)
 - [ListOwnedCollectionsResponse](docs/ListOwnedCollectionsResponse.md)
 - [ListOwnedTokensResponse](docs/ListOwnedTokensResponse.md)
 - [ListUtxosResponse](docs/ListUtxosResponse.md)
 - [ListVaultsForRegistrationResponse](docs/ListVaultsForRegistrationResponse.md)
 - [LocalBankTransferAfricaAddress](docs/LocalBankTransferAfricaAddress.md)
 - [LocalBankTransferAfricaDestination](docs/LocalBankTransferAfricaDestination.md)
 - [Manifest](docs/Manifest.md)
 - [ManifestBase](docs/ManifestBase.md)
 - [ManifestOrder](docs/ManifestOrder.md)
 - [ManifestOrderInfo](docs/ManifestOrderInfo.md)
 - [ManifestQuote](docs/ManifestQuote.md)
 - [ManifestQuoteInfo](docs/ManifestQuoteInfo.md)
 - [MarketExecutionRequestDetails](docs/MarketExecutionRequestDetails.md)
 - [MarketExecutionResponseDetails](docs/MarketExecutionResponseDetails.md)
 - [MarketRequoteRequestDetails](docs/MarketRequoteRequestDetails.md)
 - [MarketRequoteTypeEnum](docs/MarketRequoteTypeEnum.md)
 - [MarketTypeDetails](docs/MarketTypeDetails.md)
 - [MarketTypeEnum](docs/MarketTypeEnum.md)
 - [MediaEntityResponse](docs/MediaEntityResponse.md)
 - [MergeStakeAccountsRequest](docs/MergeStakeAccountsRequest.md)
 - [MergeStakeAccountsResponse](docs/MergeStakeAccountsResponse.md)
 - [MobileMoneyAddress](docs/MobileMoneyAddress.md)
 - [MobileMoneyDestination](docs/MobileMoneyDestination.md)
 - [ModifySigningKeyAgentIdDto](docs/ModifySigningKeyAgentIdDto.md)
 - [ModifySigningKeyDto](docs/ModifySigningKeyDto.md)
 - [ModifyValidationKeyDto](docs/ModifyValidationKeyDto.md)
 - [MomoPaymentInfo](docs/MomoPaymentInfo.md)
 - [MpcKey](docs/MpcKey.md)
 - [MultichainDeploymentMetadata](docs/MultichainDeploymentMetadata.md)
 - [NequiAddress](docs/NequiAddress.md)
 - [NequiDestination](docs/NequiDestination.md)
 - [NequiPaymentInfo](docs/NequiPaymentInfo.md)
 - [NetworkChannel](docs/NetworkChannel.md)
 - [NetworkConnection](docs/NetworkConnection.md)
 - [NetworkConnectionResponse](docs/NetworkConnectionResponse.md)
 - [NetworkConnectionRoutingPolicyValue](docs/NetworkConnectionRoutingPolicyValue.md)
 - [NetworkConnectionStatus](docs/NetworkConnectionStatus.md)
 - [NetworkFee](docs/NetworkFee.md)
 - [NetworkId](docs/NetworkId.md)
 - [NetworkIdResponse](docs/NetworkIdResponse.md)
 - [NetworkIdRoutingPolicyValue](docs/NetworkIdRoutingPolicyValue.md)
 - [NetworkRecord](docs/NetworkRecord.md)
 - [NewAddress](docs/NewAddress.md)
 - [NoneNetworkRoutingDest](docs/NoneNetworkRoutingDest.md)
 - [NotFoundException](docs/NotFoundException.md)
 - [Notification](docs/Notification.md)
 - [NotificationAttempt](docs/NotificationAttempt.md)
 - [NotificationAttemptsPaginatedResponse](docs/NotificationAttemptsPaginatedResponse.md)
 - [NotificationPaginatedResponse](docs/NotificationPaginatedResponse.md)
 - [NotificationStatus](docs/NotificationStatus.md)
 - [NotificationWithData](docs/NotificationWithData.md)
 - [Offer](docs/Offer.md)
 - [OfferResponse](docs/OfferResponse.md)
 - [OfferResponseAccepted](docs/OfferResponseAccepted.md)
 - [OfferResponseAllocationAccept](docs/OfferResponseAllocationAccept.md)
 - [OfferResponseAllocationReject](docs/OfferResponseAllocationReject.md)
 - [OfferResponseAllocationWithdraw](docs/OfferResponseAllocationWithdraw.md)
 - [OfferResponseDtccOnboardingAccept](docs/OfferResponseDtccOnboardingAccept.md)
 - [OfferResponseDtccOnboardingReject](docs/OfferResponseDtccOnboardingReject.md)
 - [OfferResponseTradewebAccept](docs/OfferResponseTradewebAccept.md)
 - [OfferResponseTradewebReject](docs/OfferResponseTradewebReject.md)
 - [OfferResponseTransferAccept](docs/OfferResponseTransferAccept.md)
 - [OfferResponseTransferReject](docs/OfferResponseTransferReject.md)
 - [OfferResponseTransferWithdraw](docs/OfferResponseTransferWithdraw.md)
 - [OffersResponse](docs/OffersResponse.md)
 - [OmnibusAddress](docs/OmnibusAddress.md)
 - [OmnibusAddressAmount](docs/OmnibusAddressAmount.md)
 - [OmnibusAddressBalances](docs/OmnibusAddressBalances.md)
 - [OmnibusAssetBalance](docs/OmnibusAssetBalance.md)
 - [OnchainEvent](docs/OnchainEvent.md)
 - [OnchainEventsPagedResponse](docs/OnchainEventsPagedResponse.md)
 - [OnchainTransaction](docs/OnchainTransaction.md)
 - [OnchainTransaction2](docs/OnchainTransaction2.md)
 - [OnchainTransactionsPagedResponse](docs/OnchainTransactionsPagedResponse.md)
 - [OnchainTransactionsPagedResponse2](docs/OnchainTransactionsPagedResponse2.md)
 - [OnchainTransferEvent](docs/OnchainTransferEvent.md)
 - [OnchainTransfersPagedResponse](docs/OnchainTransfersPagedResponse.md)
 - [OneTimeAddress](docs/OneTimeAddress.md)
 - [OneTimeAddressAccount](docs/OneTimeAddressAccount.md)
 - [OneTimeAddressPeerType](docs/OneTimeAddressPeerType.md)
 - [OneTimeAddressReference](docs/OneTimeAddressReference.md)
 - [OperationExecutionFailure](docs/OperationExecutionFailure.md)
 - [Opportunity](docs/Opportunity.md)
 - [OrderDetails](docs/OrderDetails.md)
 - [OrderExecutionStep](docs/OrderExecutionStep.md)
 - [OrderRequirementAllowedFileType](docs/OrderRequirementAllowedFileType.md)
 - [OrderRequirementDetails](docs/OrderRequirementDetails.md)
 - [OrderRequirementFile](docs/OrderRequirementFile.md)
 - [OrderSide](docs/OrderSide.md)
 - [OrderStatus](docs/OrderStatus.md)
 - [OrderSummary](docs/OrderSummary.md)
 - [PaginatedAddressResponse](docs/PaginatedAddressResponse.md)
 - [PaginatedAddressResponsePaging](docs/PaginatedAddressResponsePaging.md)
 - [PaginatedAssetWalletResponse](docs/PaginatedAssetWalletResponse.md)
 - [PaginatedAssetWalletResponsePaging](docs/PaginatedAssetWalletResponsePaging.md)
 - [PaginatedAssetsResponse](docs/PaginatedAssetsResponse.md)
 - [Paging](docs/Paging.md)
 - [PairApiUserRequest](docs/PairApiUserRequest.md)
 - [PairApiUserResponse](docs/PairApiUserResponse.md)
 - [Parameter](docs/Parameter.md)
 - [ParameterWithValue](docs/ParameterWithValue.md)
 - [ParticipantOnboardingPayload](docs/ParticipantOnboardingPayload.md)
 - [ParticipantRelationshipType](docs/ParticipantRelationshipType.md)
 - [ParticipantsIdentification](docs/ParticipantsIdentification.md)
 - [ParticipantsIdentificationPolicy](docs/ParticipantsIdentificationPolicy.md)
 - [PayeeAccount](docs/PayeeAccount.md)
 - [PayeeAccountResponse](docs/PayeeAccountResponse.md)
 - [PayeeAccountType](docs/PayeeAccountType.md)
 - [PayidAddress](docs/PayidAddress.md)
 - [PayidDestination](docs/PayidDestination.md)
 - [PayidPaymentInfo](docs/PayidPaymentInfo.md)
 - [PaymentAccount](docs/PaymentAccount.md)
 - [PaymentAccountResponse](docs/PaymentAccountResponse.md)
 - [PaymentAccountType](docs/PaymentAccountType.md)
 - [PaymentInstructions](docs/PaymentInstructions.md)
 - [PaymentInstructionsOneOf](docs/PaymentInstructionsOneOf.md)
 - [PaymentRedirect](docs/PaymentRedirect.md)
 - [PayoutInitMethod](docs/PayoutInitMethod.md)
 - [PayoutInstruction](docs/PayoutInstruction.md)
 - [PayoutInstructionResponse](docs/PayoutInstructionResponse.md)
 - [PayoutInstructionState](docs/PayoutInstructionState.md)
 - [PayoutResponse](docs/PayoutResponse.md)
 - [PayoutState](docs/PayoutState.md)
 - [PayoutStatus](docs/PayoutStatus.md)
 - [PeerAdapterInfo](docs/PeerAdapterInfo.md)
 - [PeerType](docs/PeerType.md)
 - [PersonalEntityTypeEnum](docs/PersonalEntityTypeEnum.md)
 - [PersonalIdentification](docs/PersonalIdentification.md)
 - [PersonalIdentificationDocument](docs/PersonalIdentificationDocument.md)
 - [PersonalIdentificationFullName](docs/PersonalIdentificationFullName.md)
 - [PersonalIdentificationType](docs/PersonalIdentificationType.md)
 - [PesonetAddress](docs/PesonetAddress.md)
 - [PesonetDestination](docs/PesonetDestination.md)
 - [PesonetPaymentInfo](docs/PesonetPaymentInfo.md)
 - [PixAddress](docs/PixAddress.md)
 - [PixDestination](docs/PixDestination.md)
 - [PixPaymentInfo](docs/PixPaymentInfo.md)
 - [PlatformAccount](docs/PlatformAccount.md)
 - [PlatformPeerType](docs/PlatformPeerType.md)
 - [Players](docs/Players.md)
 - [PolicyAndValidationResponse](docs/PolicyAndValidationResponse.md)
 - [PolicyCheckResult](docs/PolicyCheckResult.md)
 - [PolicyCurrency](docs/PolicyCurrency.md)
 - [PolicyMetadataEntry](docs/PolicyMetadataEntry.md)
 - [PolicyOperator](docs/PolicyOperator.md)
 - [PolicyResponse](docs/PolicyResponse.md)
 - [PolicyReview](docs/PolicyReview.md)
 - [PolicyRule](docs/PolicyRule.md)
 - [PolicyRuleCheckResult](docs/PolicyRuleCheckResult.md)
 - [PolicyRuleError](docs/PolicyRuleError.md)
 - [PolicyRuleQuotaParticipant](docs/PolicyRuleQuotaParticipant.md)
 - [PolicyRuleQuotaRequest](docs/PolicyRuleQuotaRequest.md)
 - [PolicyRuleQuotaResponse](docs/PolicyRuleQuotaResponse.md)
 - [PolicyStatus](docs/PolicyStatus.md)
 - [PolicyTag](docs/PolicyTag.md)
 - [PolicyType](docs/PolicyType.md)
 - [PolicyValidation](docs/PolicyValidation.md)
 - [PolicyVerdictActionEnum](docs/PolicyVerdictActionEnum.md)
 - [PolicyVerdictActionEnum2](docs/PolicyVerdictActionEnum2.md)
 - [Position](docs/Position.md)
 - [Position2](docs/Position2.md)
 - [PositionRelatedTransaction](docs/PositionRelatedTransaction.md)
 - [PostTradeSettlement](docs/PostTradeSettlement.md)
 - [PostTradeSettlementType](docs/PostTradeSettlementType.md)
 - [PostalAddress](docs/PostalAddress.md)
 - [PreScreening](docs/PreScreening.md)
 - [PrefundedSettlement](docs/PrefundedSettlement.md)
 - [PrefundedSettlementType](docs/PrefundedSettlementType.md)
 - [PricingSide](docs/PricingSide.md)
 - [ProgramCallConfig](docs/ProgramCallConfig.md)
 - [ProgramCallDecodedDataItem](docs/ProgramCallDecodedDataItem.md)
 - [Provider](docs/Provider.md)
 - [ProvidersListResponse](docs/ProvidersListResponse.md)
 - [PublicKeyInformation](docs/PublicKeyInformation.md)
 - [PublishDraftRequest](docs/PublishDraftRequest.md)
 - [PublishResult](docs/PublishResult.md)
 - [QuorumApprovalState](docs/QuorumApprovalState.md)
 - [QuorumGroup](docs/QuorumGroup.md)
 - [QuorumRequestState](docs/QuorumRequestState.md)
 - [QuorumRuleset](docs/QuorumRuleset.md)
 - [QuorumStatus](docs/QuorumStatus.md)
 - [QuorumStatusQuorum](docs/QuorumStatusQuorum.md)
 - [QuorumUser](docs/QuorumUser.md)
 - [Quote](docs/Quote.md)
 - [QuoteExecutionRequestDetails](docs/QuoteExecutionRequestDetails.md)
 - [QuoteExecutionStep](docs/QuoteExecutionStep.md)
 - [QuoteExecutionTypeDetails](docs/QuoteExecutionTypeDetails.md)
 - [QuoteExecutionTypeEnum](docs/QuoteExecutionTypeEnum.md)
 - [QuoteExecutionWithRequoteRequestDetails](docs/QuoteExecutionWithRequoteRequestDetails.md)
 - [QuoteExecutionWithRequoteResponseDetails](docs/QuoteExecutionWithRequoteResponseDetails.md)
 - [QuoteOffer](docs/QuoteOffer.md)
 - [QuoteOfferType](docs/QuoteOfferType.md)
 - [QuotesResponse](docs/QuotesResponse.md)
 - [Rate](docs/Rate.md)
 - [RateOffer](docs/RateOffer.md)
 - [RateOfferType](docs/RateOfferType.md)
 - [RatesRequest](docs/RatesRequest.md)
 - [RatesResponse](docs/RatesResponse.md)
 - [ReQuoteDetails](docs/ReQuoteDetails.md)
 - [ReQuoteDetailsReQuote](docs/ReQuoteDetailsReQuote.md)
 - [ReadAbiFunction](docs/ReadAbiFunction.md)
 - [ReadCallFunctionDto](docs/ReadCallFunctionDto.md)
 - [ReadCallFunctionDtoAbiFunction](docs/ReadCallFunctionDtoAbiFunction.md)
 - [ReadOnlyDraftResponse](docs/ReadOnlyDraftResponse.md)
 - [ReadOnlyDraftReviewAndValidationResponse](docs/ReadOnlyDraftReviewAndValidationResponse.md)
 - [ReasonForPaymentEnum](docs/ReasonForPaymentEnum.md)
 - [RecipientHandle](docs/RecipientHandle.md)
 - [RedeemFundsToLinkedDDAResponse](docs/RedeemFundsToLinkedDDAResponse.md)
 - [RegisterApprovalApiKeyRequest](docs/RegisterApprovalApiKeyRequest.md)
 - [RegisterApprovalApiKeyResponse](docs/RegisterApprovalApiKeyResponse.md)
 - [RegisterLegalEntityRequest](docs/RegisterLegalEntityRequest.md)
 - [RegisterNewAssetRequest](docs/RegisterNewAssetRequest.md)
 - [RegisterTempoOmnibusResponse](docs/RegisterTempoOmnibusResponse.md)
 - [ReissueMultichainTokenRequest](docs/ReissueMultichainTokenRequest.md)
 - [RelatedRequest](docs/RelatedRequest.md)
 - [RelatedTransaction](docs/RelatedTransaction.md)
 - [RemoveCollateralRequestBody](docs/RemoveCollateralRequestBody.md)
 - [RemoveLayerZeroAdapterFailedResult](docs/RemoveLayerZeroAdapterFailedResult.md)
 - [RemoveLayerZeroAdaptersRequest](docs/RemoveLayerZeroAdaptersRequest.md)
 - [RemoveLayerZeroAdaptersResponse](docs/RemoveLayerZeroAdaptersResponse.md)
 - [RemoveLayerZeroPeersRequest](docs/RemoveLayerZeroPeersRequest.md)
 - [RemoveLayerZeroPeersResponse](docs/RemoveLayerZeroPeersResponse.md)
 - [RenameConnectedAccountRequest](docs/RenameConnectedAccountRequest.md)
 - [RenameConnectedAccountResponse](docs/RenameConnectedAccountResponse.md)
 - [RenameCosigner](docs/RenameCosigner.md)
 - [RenameVaultAccountResponse](docs/RenameVaultAccountResponse.md)
 - [ReopenFindingRequest](docs/ReopenFindingRequest.md)
 - [ReportConflictResponse](docs/ReportConflictResponse.md)
 - [ReportJob](docs/ReportJob.md)
 - [ReportJobLinks](docs/ReportJobLinks.md)
 - [ReportJobResponse](docs/ReportJobResponse.md)
 - [ReportListResponse](docs/ReportListResponse.md)
 - [ReportOutputFormat](docs/ReportOutputFormat.md)
 - [ReportStatus](docs/ReportStatus.md)
 - [ReportType](docs/ReportType.md)
 - [RescreenTransactionRequest](docs/RescreenTransactionRequest.md)
 - [RescreenTransactionResponse](docs/RescreenTransactionResponse.md)
 - [ResendByQueryRequest](docs/ResendByQueryRequest.md)
 - [ResendByQueryResponse](docs/ResendByQueryResponse.md)
 - [ResendFailedNotificationsJobStatusResponse](docs/ResendFailedNotificationsJobStatusResponse.md)
 - [ResendFailedNotificationsRequest](docs/ResendFailedNotificationsRequest.md)
 - [ResendFailedNotificationsResponse](docs/ResendFailedNotificationsResponse.md)
 - [ResendNotificationsByResourceIdRequest](docs/ResendNotificationsByResourceIdRequest.md)
 - [ResendTransactionWebhooksRequest](docs/ResendTransactionWebhooksRequest.md)
 - [ResendWebhooksByTransactionIdResponse](docs/ResendWebhooksByTransactionIdResponse.md)
 - [ResendWebhooksResponse](docs/ResendWebhooksResponse.md)
 - [RespondToConnectionRequest](docs/RespondToConnectionRequest.md)
 - [RetryRequoteRequestDetails](docs/RetryRequoteRequestDetails.md)
 - [RetryRequoteTypeEnum](docs/RetryRequoteTypeEnum.md)
 - [RevokeWebhookOauthKeyRequest](docs/RevokeWebhookOauthKeyRequest.md)
 - [RevokeWebhookOauthKeyResponse](docs/RevokeWebhookOauthKeyResponse.md)
 - [RewardInfo](docs/RewardInfo.md)
 - [RewardsInfo](docs/RewardsInfo.md)
 - [RiskLevelEnum](docs/RiskLevelEnum.md)
 - [RoleDetails](docs/RoleDetails.md)
 - [RoleDetails2](docs/RoleDetails2.md)
 - [RoleFeeInfo](docs/RoleFeeInfo.md)
 - [RoleGrantee](docs/RoleGrantee.md)
 - [RotateWebhookOauthKeyResponse](docs/RotateWebhookOauthKeyResponse.md)
 - [Rule](docs/Rule.md)
 - [RuleActionEnum](docs/RuleActionEnum.md)
 - [RuleCondition](docs/RuleCondition.md)
 - [RuleConditionOperatorEnum](docs/RuleConditionOperatorEnum.md)
 - [RuleSet](docs/RuleSet.md)
 - [RulesetQuorum](docs/RulesetQuorum.md)
 - [SEPAAddress](docs/SEPAAddress.md)
 - [SEPADestination](docs/SEPADestination.md)
 - [SOLAccount](docs/SOLAccount.md)
 - [SOLAccountWithValue](docs/SOLAccountWithValue.md)
 - [SaveAutomationSettingsResponse](docs/SaveAutomationSettingsResponse.md)
 - [ScopeItem](docs/ScopeItem.md)
 - [ScopeItemFailure](docs/ScopeItemFailure.md)
 - [ScreeningAlertExposureTypeEnum](docs/ScreeningAlertExposureTypeEnum.md)
 - [ScreeningAmlAlert](docs/ScreeningAmlAlert.md)
 - [ScreeningAmlMatchedRule](docs/ScreeningAmlMatchedRule.md)
 - [ScreeningAmlResult](docs/ScreeningAmlResult.md)
 - [ScreeningConfigurationsRequest](docs/ScreeningConfigurationsRequest.md)
 - [ScreeningInput](docs/ScreeningInput.md)
 - [ScreeningMetadataConfig](docs/ScreeningMetadataConfig.md)
 - [ScreeningOperationEnum](docs/ScreeningOperationEnum.md)
 - [ScreeningOperationExecution](docs/ScreeningOperationExecution.md)
 - [ScreeningOperationExecutionOutput](docs/ScreeningOperationExecutionOutput.md)
 - [ScreeningOperationFailure](docs/ScreeningOperationFailure.md)
 - [ScreeningOperationType](docs/ScreeningOperationType.md)
 - [ScreeningOutcomeEnum](docs/ScreeningOutcomeEnum.md)
 - [ScreeningPayload](docs/ScreeningPayload.md)
 - [ScreeningPolicyAmount](docs/ScreeningPolicyAmount.md)
 - [ScreeningPolicyAmountRange](docs/ScreeningPolicyAmountRange.md)
 - [ScreeningPolicyCurrency](docs/ScreeningPolicyCurrency.md)
 - [ScreeningPolicyResponse](docs/ScreeningPolicyResponse.md)
 - [ScreeningProviderRulesConfigurationResponse](docs/ScreeningProviderRulesConfigurationResponse.md)
 - [ScreeningStatusEnum](docs/ScreeningStatusEnum.md)
 - [ScreeningTRLinkAmount](docs/ScreeningTRLinkAmount.md)
 - [ScreeningTRLinkMissingTrmDecision](docs/ScreeningTRLinkMissingTrmDecision.md)
 - [ScreeningTRLinkMissingTrmRule](docs/ScreeningTRLinkMissingTrmRule.md)
 - [ScreeningTRLinkPostScreeningRule](docs/ScreeningTRLinkPostScreeningRule.md)
 - [ScreeningTRLinkPrescreeningRule](docs/ScreeningTRLinkPrescreeningRule.md)
 - [ScreeningTRLinkRuleBase](docs/ScreeningTRLinkRuleBase.md)
 - [ScreeningTravelRuleMatchedRule](docs/ScreeningTravelRuleMatchedRule.md)
 - [ScreeningTravelRulePrescreeningRule](docs/ScreeningTravelRulePrescreeningRule.md)
 - [ScreeningTravelRuleResult](docs/ScreeningTravelRuleResult.md)
 - [ScreeningUpdateConfigurations](docs/ScreeningUpdateConfigurations.md)
 - [ScreeningValidationFailure](docs/ScreeningValidationFailure.md)
 - [ScreeningVerdict](docs/ScreeningVerdict.md)
 - [ScreeningVerdictEnum](docs/ScreeningVerdictEnum.md)
 - [ScreeningVerdictMatchedRule](docs/ScreeningVerdictMatchedRule.md)
 - [SearchNetworkIdsResponse](docs/SearchNetworkIdsResponse.md)
 - [SecurityFinding](docs/SecurityFinding.md)
 - [SecurityFindingDetailed](docs/SecurityFindingDetailed.md)
 - [SepaPaymentInfo](docs/SepaPaymentInfo.md)
 - [SessionDTO](docs/SessionDTO.md)
 - [SessionMetadata](docs/SessionMetadata.md)
 - [SetAssetPriceRequest](docs/SetAssetPriceRequest.md)
 - [SetAutoFuelRequest](docs/SetAutoFuelRequest.md)
 - [SetConfirmationsThresholdRequest](docs/SetConfirmationsThresholdRequest.md)
 - [SetConfirmationsThresholdResponse](docs/SetConfirmationsThresholdResponse.md)
 - [SetCustomerRefIdForAddressRequest](docs/SetCustomerRefIdForAddressRequest.md)
 - [SetCustomerRefIdRequest](docs/SetCustomerRefIdRequest.md)
 - [SetLayerZeroDvnConfigRequest](docs/SetLayerZeroDvnConfigRequest.md)
 - [SetLayerZeroDvnConfigResponse](docs/SetLayerZeroDvnConfigResponse.md)
 - [SetLayerZeroPeersRequest](docs/SetLayerZeroPeersRequest.md)
 - [SetLayerZeroPeersResponse](docs/SetLayerZeroPeersResponse.md)
 - [SetNetworkIdDiscoverabilityRequest](docs/SetNetworkIdDiscoverabilityRequest.md)
 - [SetNetworkIdNameRequest](docs/SetNetworkIdNameRequest.md)
 - [SetNetworkIdResponse](docs/SetNetworkIdResponse.md)
 - [SetNetworkIdRoutingPolicyRequest](docs/SetNetworkIdRoutingPolicyRequest.md)
 - [SetOtaStatusRequest](docs/SetOtaStatusRequest.md)
 - [SetOtaStatusResponse](docs/SetOtaStatusResponse.md)
 - [SetOtaStatusResponseOneOf](docs/SetOtaStatusResponseOneOf.md)
 - [SetRoutingPolicyRequest](docs/SetRoutingPolicyRequest.md)
 - [SetRoutingPolicyResponse](docs/SetRoutingPolicyResponse.md)
 - [Settlement](docs/Settlement.md)
 - [SettlementRequestBody](docs/SettlementRequestBody.md)
 - [SettlementResponse](docs/SettlementResponse.md)
 - [SettlementSourceAccount](docs/SettlementSourceAccount.md)
 - [SettlementTypeEnum](docs/SettlementTypeEnum.md)
 - [Side](docs/Side.md)
 - [SignedMessage](docs/SignedMessage.md)
 - [SignedMessageSignature](docs/SignedMessageSignature.md)
 - [SigningKeyDto](docs/SigningKeyDto.md)
 - [SimpleQuorum](docs/SimpleQuorum.md)
 - [SmartTransferApproveTerm](docs/SmartTransferApproveTerm.md)
 - [SmartTransferBadRequestResponse](docs/SmartTransferBadRequestResponse.md)
 - [SmartTransferCoinStatistic](docs/SmartTransferCoinStatistic.md)
 - [SmartTransferCreateTicket](docs/SmartTransferCreateTicket.md)
 - [SmartTransferCreateTicketTerm](docs/SmartTransferCreateTicketTerm.md)
 - [SmartTransferForbiddenResponse](docs/SmartTransferForbiddenResponse.md)
 - [SmartTransferFundDvpTicket](docs/SmartTransferFundDvpTicket.md)
 - [SmartTransferFundTerm](docs/SmartTransferFundTerm.md)
 - [SmartTransferManuallyFundTerm](docs/SmartTransferManuallyFundTerm.md)
 - [SmartTransferNotFoundResponse](docs/SmartTransferNotFoundResponse.md)
 - [SmartTransferSetTicketExpiration](docs/SmartTransferSetTicketExpiration.md)
 - [SmartTransferSetTicketExternalId](docs/SmartTransferSetTicketExternalId.md)
 - [SmartTransferSetUserGroups](docs/SmartTransferSetUserGroups.md)
 - [SmartTransferStatistic](docs/SmartTransferStatistic.md)
 - [SmartTransferStatisticInflow](docs/SmartTransferStatisticInflow.md)
 - [SmartTransferStatisticOutflow](docs/SmartTransferStatisticOutflow.md)
 - [SmartTransferSubmitTicket](docs/SmartTransferSubmitTicket.md)
 - [SmartTransferTicket](docs/SmartTransferTicket.md)
 - [SmartTransferTicketFilteredResponse](docs/SmartTransferTicketFilteredResponse.md)
 - [SmartTransferTicketResponse](docs/SmartTransferTicketResponse.md)
 - [SmartTransferTicketTerm](docs/SmartTransferTicketTerm.md)
 - [SmartTransferTicketTermResponse](docs/SmartTransferTicketTermResponse.md)
 - [SmartTransferUpdateTicketTerm](docs/SmartTransferUpdateTicketTerm.md)
 - [SmartTransferUserGroups](docs/SmartTransferUserGroups.md)
 - [SmartTransferUserGroupsResponse](docs/SmartTransferUserGroupsResponse.md)
 - [SolParameter](docs/SolParameter.md)
 - [SolParameterWithValue](docs/SolParameterWithValue.md)
 - [SolanaBlockchainData](docs/SolanaBlockchainData.md)
 - [SolanaConfig](docs/SolanaConfig.md)
 - [SolanaInstruction](docs/SolanaInstruction.md)
 - [SolanaInstructionWithValue](docs/SolanaInstructionWithValue.md)
 - [SolanaRewardsBreakdown](docs/SolanaRewardsBreakdown.md)
 - [SolanaSimpleCreateParams](docs/SolanaSimpleCreateParams.md)
 - [SorobanCallData](docs/SorobanCallData.md)
 - [SourceConfig](docs/SourceConfig.md)
 - [SourceOfFunds](docs/SourceOfFunds.md)
 - [SourceTransferPeerPath](docs/SourceTransferPeerPath.md)
 - [SourceTransferPeerPathResponse](docs/SourceTransferPeerPathResponse.md)
 - [SpamOwnershipResponse](docs/SpamOwnershipResponse.md)
 - [SpamTokenResponse](docs/SpamTokenResponse.md)
 - [SpeiAddress](docs/SpeiAddress.md)
 - [SpeiAdvancedPaymentInfo](docs/SpeiAdvancedPaymentInfo.md)
 - [SpeiBasicPaymentInfo](docs/SpeiBasicPaymentInfo.md)
 - [SpeiDestination](docs/SpeiDestination.md)
 - [SplitRequest](docs/SplitRequest.md)
 - [SplitResponse](docs/SplitResponse.md)
 - [StEthBlockchainData](docs/StEthBlockchainData.md)
 - [StakeRequest](docs/StakeRequest.md)
 - [StakeResponse](docs/StakeResponse.md)
 - [StakingErrorSchema](docs/StakingErrorSchema.md)
 - [StakingPositionRelatedTransactionsPaginatedResponse](docs/StakingPositionRelatedTransactionsPaginatedResponse.md)
 - [StakingPositionsPaginatedResponse](docs/StakingPositionsPaginatedResponse.md)
 - [StakingProvider](docs/StakingProvider.md)
 - [Status](docs/Status.md)
 - [StellarRippleCreateParamsDto](docs/StellarRippleCreateParamsDto.md)
 - [StepConfig](docs/StepConfig.md)
 - [StepOperationConfig](docs/StepOperationConfig.md)
 - [StepResult](docs/StepResult.md)
 - [SubmitBulkTransferRequest](docs/SubmitBulkTransferRequest.md)
 - [SubmitOrderRequirementRequest](docs/SubmitOrderRequirementRequest.md)
 - [SupportedBlockChainsResponse](docs/SupportedBlockChainsResponse.md)
 - [SupportedBlockchain](docs/SupportedBlockchain.md)
 - [SwiftAddress](docs/SwiftAddress.md)
 - [SwiftDestination](docs/SwiftDestination.md)
 - [SystemMessageInfo](docs/SystemMessageInfo.md)
 - [TRLinkAPIPagedResponse](docs/TRLinkAPIPagedResponse.md)
 - [TRLinkAmount](docs/TRLinkAmount.md)
 - [TRLinkAssessTravelRuleRequest](docs/TRLinkAssessTravelRuleRequest.md)
 - [TRLinkAssessTravelRuleResponse](docs/TRLinkAssessTravelRuleResponse.md)
 - [TRLinkAssessmentDecision](docs/TRLinkAssessmentDecision.md)
 - [TRLinkAsset](docs/TRLinkAsset.md)
 - [TRLinkAssetData](docs/TRLinkAssetData.md)
 - [TRLinkAssetFormat](docs/TRLinkAssetFormat.md)
 - [TRLinkAssetsListPagedResponse](docs/TRLinkAssetsListPagedResponse.md)
 - [TRLinkBeneficiaryPii](docs/TRLinkBeneficiaryPii.md)
 - [TRLinkCancelTrmRequest](docs/TRLinkCancelTrmRequest.md)
 - [TRLinkConnectIntegrationRequest](docs/TRLinkConnectIntegrationRequest.md)
 - [TRLinkCreateCustomerRequest](docs/TRLinkCreateCustomerRequest.md)
 - [TRLinkCreateIntegrationRequest](docs/TRLinkCreateIntegrationRequest.md)
 - [TRLinkCreateTrmRequest](docs/TRLinkCreateTrmRequest.md)
 - [TRLinkCustomerIntegrationResponse](docs/TRLinkCustomerIntegrationResponse.md)
 - [TRLinkCustomerResponse](docs/TRLinkCustomerResponse.md)
 - [TRLinkDestinationTransferPeerPath](docs/TRLinkDestinationTransferPeerPath.md)
 - [TRLinkDiscoverableStatus](docs/TRLinkDiscoverableStatus.md)
 - [TRLinkFiatValue](docs/TRLinkFiatValue.md)
 - [TRLinkGeographicAddressRequest](docs/TRLinkGeographicAddressRequest.md)
 - [TRLinkGetRequiredActionsResponse](docs/TRLinkGetRequiredActionsResponse.md)
 - [TRLinkGetSupportedAssetResponse](docs/TRLinkGetSupportedAssetResponse.md)
 - [TRLinkIvms](docs/TRLinkIvms.md)
 - [TRLinkIvmsResponse](docs/TRLinkIvmsResponse.md)
 - [TRLinkJwkPublicKey](docs/TRLinkJwkPublicKey.md)
 - [TRLinkManualDecisionAction](docs/TRLinkManualDecisionAction.md)
 - [TRLinkManualDecisionDestinationDetail](docs/TRLinkManualDecisionDestinationDetail.md)
 - [TRLinkManualDecisionRequest](docs/TRLinkManualDecisionRequest.md)
 - [TRLinkManualDecisionResponse](docs/TRLinkManualDecisionResponse.md)
 - [TRLinkManualDecisionResponseStatusEnum](docs/TRLinkManualDecisionResponseStatusEnum.md)
 - [TRLinkManualDecisionSource](docs/TRLinkManualDecisionSource.md)
 - [TRLinkMissingTrmAction](docs/TRLinkMissingTrmAction.md)
 - [TRLinkMissingTrmAction2](docs/TRLinkMissingTrmAction2.md)
 - [TRLinkMissingTrmActionEnum](docs/TRLinkMissingTrmActionEnum.md)
 - [TRLinkMissingTrmDecision](docs/TRLinkMissingTrmDecision.md)
 - [TRLinkMissingTrmRule](docs/TRLinkMissingTrmRule.md)
 - [TRLinkMissingTrmRule2](docs/TRLinkMissingTrmRule2.md)
 - [TRLinkOneTimeAddress](docs/TRLinkOneTimeAddress.md)
 - [TRLinkPaging](docs/TRLinkPaging.md)
 - [TRLinkPartnerResponse](docs/TRLinkPartnerResponse.md)
 - [TRLinkPolicyResponse](docs/TRLinkPolicyResponse.md)
 - [TRLinkPostScreeningAction](docs/TRLinkPostScreeningAction.md)
 - [TRLinkPostScreeningRule](docs/TRLinkPostScreeningRule.md)
 - [TRLinkPostScreeningRule2](docs/TRLinkPostScreeningRule2.md)
 - [TRLinkPreScreeningAction](docs/TRLinkPreScreeningAction.md)
 - [TRLinkPreScreeningAction2](docs/TRLinkPreScreeningAction2.md)
 - [TRLinkPreScreeningActionEnum](docs/TRLinkPreScreeningActionEnum.md)
 - [TRLinkPreScreeningRule](docs/TRLinkPreScreeningRule.md)
 - [TRLinkPreScreeningRule2](docs/TRLinkPreScreeningRule2.md)
 - [TRLinkProviderData](docs/TRLinkProviderData.md)
 - [TRLinkProviderResult](docs/TRLinkProviderResult.md)
 - [TRLinkProviderResultWithRule](docs/TRLinkProviderResultWithRule.md)
 - [TRLinkProviderResultWithRule2](docs/TRLinkProviderResultWithRule2.md)
 - [TRLinkPublicAssetInfo](docs/TRLinkPublicAssetInfo.md)
 - [TRLinkPublicKeyResponse](docs/TRLinkPublicKeyResponse.md)
 - [TRLinkRedirectTrmRequest](docs/TRLinkRedirectTrmRequest.md)
 - [TRLinkRegistrationResult](docs/TRLinkRegistrationResult.md)
 - [TRLinkRegistrationResultFullPayload](docs/TRLinkRegistrationResultFullPayload.md)
 - [TRLinkRegistrationStatus](docs/TRLinkRegistrationStatus.md)
 - [TRLinkRegistrationStatusEnum](docs/TRLinkRegistrationStatusEnum.md)
 - [TRLinkRequiredAction](docs/TRLinkRequiredAction.md)
 - [TRLinkRequiredActionData](docs/TRLinkRequiredActionData.md)
 - [TRLinkRequiredField](docs/TRLinkRequiredField.md)
 - [TRLinkResolveActionData](docs/TRLinkResolveActionData.md)
 - [TRLinkResolveActionRequest](docs/TRLinkResolveActionRequest.md)
 - [TRLinkResult](docs/TRLinkResult.md)
 - [TRLinkResultFullPayload](docs/TRLinkResultFullPayload.md)
 - [TRLinkRuleBase](docs/TRLinkRuleBase.md)
 - [TRLinkSetDestinationTravelRuleMessageIdRequest](docs/TRLinkSetDestinationTravelRuleMessageIdRequest.md)
 - [TRLinkSetDestinationTravelRuleMessageIdResponse](docs/TRLinkSetDestinationTravelRuleMessageIdResponse.md)
 - [TRLinkSetTransactionTravelRuleMessageIdRequest](docs/TRLinkSetTransactionTravelRuleMessageIdRequest.md)
 - [TRLinkSetTransactionTravelRuleMessageIdResponse](docs/TRLinkSetTransactionTravelRuleMessageIdResponse.md)
 - [TRLinkSourceTransferPeerPath](docs/TRLinkSourceTransferPeerPath.md)
 - [TRLinkTestConnectionResponse](docs/TRLinkTestConnectionResponse.md)
 - [TRLinkThresholds](docs/TRLinkThresholds.md)
 - [TRLinkTransactionDirection](docs/TRLinkTransactionDirection.md)
 - [TRLinkTransferPeerPath](docs/TRLinkTransferPeerPath.md)
 - [TRLinkTrmDirection](docs/TRLinkTrmDirection.md)
 - [TRLinkTrmInfoResponse](docs/TRLinkTrmInfoResponse.md)
 - [TRLinkTrmScreeningStatus](docs/TRLinkTrmScreeningStatus.md)
 - [TRLinkTrmScreeningStatusEnum](docs/TRLinkTrmScreeningStatusEnum.md)
 - [TRLinkTrmStatus](docs/TRLinkTrmStatus.md)
 - [TRLinkTxnInfo](docs/TRLinkTxnInfo.md)
 - [TRLinkUpdateCustomerRequest](docs/TRLinkUpdateCustomerRequest.md)
 - [TRLinkVaspDto](docs/TRLinkVaspDto.md)
 - [TRLinkVaspGeographicAddress](docs/TRLinkVaspGeographicAddress.md)
 - [TRLinkVaspListDto](docs/TRLinkVaspListDto.md)
 - [TRLinkVaspNationalIdentification](docs/TRLinkVaspNationalIdentification.md)
 - [TRLinkVerdict](docs/TRLinkVerdict.md)
 - [TRLinkVerdictEnum](docs/TRLinkVerdictEnum.md)
 - [Tag](docs/Tag.md)
 - [TagAttachmentOperationAction](docs/TagAttachmentOperationAction.md)
 - [TagType](docs/TagType.md)
 - [TagsPagedResponse](docs/TagsPagedResponse.md)
 - [TagsSettingApprovalRequest](docs/TagsSettingApprovalRequest.md)
 - [TagsSettings](docs/TagsSettings.md)
 - [TemplatesPaginatedResponse](docs/TemplatesPaginatedResponse.md)
 - [TempoTransferDestination](docs/TempoTransferDestination.md)
 - [TempoTransferDestinationItem](docs/TempoTransferDestinationItem.md)
 - [TempoTransferSource](docs/TempoTransferSource.md)
 - [ThirdPartyRouting](docs/ThirdPartyRouting.md)
 - [TimeBasedTrigger](docs/TimeBasedTrigger.md)
 - [TimeInForce](docs/TimeInForce.md)
 - [TimePeriodConfig](docs/TimePeriodConfig.md)
 - [TimePeriodMatchType](docs/TimePeriodMatchType.md)
 - [ToCollateralTransaction](docs/ToCollateralTransaction.md)
 - [ToExchangeTransaction](docs/ToExchangeTransaction.md)
 - [TokenCollectionResponse](docs/TokenCollectionResponse.md)
 - [TokenContractSummaryResponse](docs/TokenContractSummaryResponse.md)
 - [TokenInfoNotFoundErrorResponse](docs/TokenInfoNotFoundErrorResponse.md)
 - [TokenLinkDto](docs/TokenLinkDto.md)
 - [TokenLinkDtoTokenMetadata](docs/TokenLinkDtoTokenMetadata.md)
 - [TokenLinkExistsHttpError](docs/TokenLinkExistsHttpError.md)
 - [TokenLinkNotMultichainCompatibleHttpError](docs/TokenLinkNotMultichainCompatibleHttpError.md)
 - [TokenLinkRequestDto](docs/TokenLinkRequestDto.md)
 - [TokenOwnershipResponse](docs/TokenOwnershipResponse.md)
 - [TokenOwnershipSpamUpdatePayload](docs/TokenOwnershipSpamUpdatePayload.md)
 - [TokenOwnershipStatusUpdatePayload](docs/TokenOwnershipStatusUpdatePayload.md)
 - [TokenResponse](docs/TokenResponse.md)
 - [TokensPaginatedResponse](docs/TokensPaginatedResponse.md)
 - [TotalSupplyItemDto](docs/TotalSupplyItemDto.md)
 - [TotalSupplyPagedResponse](docs/TotalSupplyPagedResponse.md)
 - [TotalSupplyPagedResponse2](docs/TotalSupplyPagedResponse2.md)
 - [TradeClass](docs/TradeClass.md)
 - [TradingAccountType](docs/TradingAccountType.md)
 - [TradingErrorSchema](docs/TradingErrorSchema.md)
 - [TradingPair](docs/TradingPair.md)
 - [TradingPairAggregation](docs/TradingPairAggregation.md)
 - [TradingPairSide](docs/TradingPairSide.md)
 - [TradingPairsListPage](docs/TradingPairsListPage.md)
 - [TradingProvider](docs/TradingProvider.md)
 - [Transaction](docs/Transaction.md)
 - [TransactionConfigurations](docs/TransactionConfigurations.md)
 - [TransactionDirection](docs/TransactionDirection.md)
 - [TransactionFee](docs/TransactionFee.md)
 - [TransactionOperation](docs/TransactionOperation.md)
 - [TransactionOperationEnum](docs/TransactionOperationEnum.md)
 - [TransactionReceiptResponse](docs/TransactionReceiptResponse.md)
 - [TransactionRequest](docs/TransactionRequest.md)
 - [TransactionRequestAmount](docs/TransactionRequestAmount.md)
 - [TransactionRequestDestination](docs/TransactionRequestDestination.md)
 - [TransactionRequestFee](docs/TransactionRequestFee.md)
 - [TransactionRequestGasLimit](docs/TransactionRequestGasLimit.md)
 - [TransactionRequestGasPrice](docs/TransactionRequestGasPrice.md)
 - [TransactionRequestNetworkFee](docs/TransactionRequestNetworkFee.md)
 - [TransactionRequestNetworkStaking](docs/TransactionRequestNetworkStaking.md)
 - [TransactionRequestPriorityFee](docs/TransactionRequestPriorityFee.md)
 - [TransactionResponse](docs/TransactionResponse.md)
 - [TransactionResponseContractCallDecodedData](docs/TransactionResponseContractCallDecodedData.md)
 - [TransactionResponseDestination](docs/TransactionResponseDestination.md)
 - [TransactionTag](docs/TransactionTag.md)
 - [TransferConfigOperation](docs/TransferConfigOperation.md)
 - [TransferDirectionEnum](docs/TransferDirectionEnum.md)
 - [TransferOperationConfigParams](docs/TransferOperationConfigParams.md)
 - [TransferOperationExecution](docs/TransferOperationExecution.md)
 - [TransferOperationExecutionOutput](docs/TransferOperationExecutionOutput.md)
 - [TransferOperationExecutionParams](docs/TransferOperationExecutionParams.md)
 - [TransferOperationExecutionParamsExecutionParams](docs/TransferOperationExecutionParamsExecutionParams.md)
 - [TransferOperationFailure](docs/TransferOperationFailure.md)
 - [TransferOperationFailureData](docs/TransferOperationFailureData.md)
 - [TransferOperationPreview](docs/TransferOperationPreview.md)
 - [TransferOperationPreviewOutput](docs/TransferOperationPreviewOutput.md)
 - [TransferOperationType](docs/TransferOperationType.md)
 - [TransferPeerPathSubType](docs/TransferPeerPathSubType.md)
 - [TransferPeerPathType](docs/TransferPeerPathType.md)
 - [TransferPeerSubTypeEnum](docs/TransferPeerSubTypeEnum.md)
 - [TransferPeerTypeEnum](docs/TransferPeerTypeEnum.md)
 - [TransferPeerTypeEnum2](docs/TransferPeerTypeEnum2.md)
 - [TransferRail](docs/TransferRail.md)
 - [TransferReceipt](docs/TransferReceipt.md)
 - [TransferRequest](docs/TransferRequest.md)
 - [TransferRequestCounts](docs/TransferRequestCounts.md)
 - [TransferRequestRow](docs/TransferRequestRow.md)
 - [TransferRequestState](docs/TransferRequestState.md)
 - [TransferRequestStateFilter](docs/TransferRequestStateFilter.md)
 - [TransferRequestStatusSummary](docs/TransferRequestStatusSummary.md)
 - [TransferRequestsPagedResponse](docs/TransferRequestsPagedResponse.md)
 - [TransferValidationFailure](docs/TransferValidationFailure.md)
 - [TravelRuleActionEnum](docs/TravelRuleActionEnum.md)
 - [TravelRuleAddress](docs/TravelRuleAddress.md)
 - [TravelRuleCreateTransactionRequest](docs/TravelRuleCreateTransactionRequest.md)
 - [TravelRuleDateAndPlaceOfBirth](docs/TravelRuleDateAndPlaceOfBirth.md)
 - [TravelRuleDirectionEnum](docs/TravelRuleDirectionEnum.md)
 - [TravelRuleGeographicAddress](docs/TravelRuleGeographicAddress.md)
 - [TravelRuleGetAllVASPsResponse](docs/TravelRuleGetAllVASPsResponse.md)
 - [TravelRuleIssuer](docs/TravelRuleIssuer.md)
 - [TravelRuleIssuers](docs/TravelRuleIssuers.md)
 - [TravelRuleLegalNameIdentifier](docs/TravelRuleLegalNameIdentifier.md)
 - [TravelRuleLegalPerson](docs/TravelRuleLegalPerson.md)
 - [TravelRuleLegalPersonNameIdentifier](docs/TravelRuleLegalPersonNameIdentifier.md)
 - [TravelRuleMatchedRule](docs/TravelRuleMatchedRule.md)
 - [TravelRuleNationalIdentification](docs/TravelRuleNationalIdentification.md)
 - [TravelRuleNaturalNameIdentifier](docs/TravelRuleNaturalNameIdentifier.md)
 - [TravelRuleNaturalPerson](docs/TravelRuleNaturalPerson.md)
 - [TravelRuleNaturalPersonNameIdentifier](docs/TravelRuleNaturalPersonNameIdentifier.md)
 - [TravelRuleOwnershipProof](docs/TravelRuleOwnershipProof.md)
 - [TravelRulePerson](docs/TravelRulePerson.md)
 - [TravelRulePiiIVMS](docs/TravelRulePiiIVMS.md)
 - [TravelRulePolicyRuleResponse](docs/TravelRulePolicyRuleResponse.md)
 - [TravelRulePrescreeningRule](docs/TravelRulePrescreeningRule.md)
 - [TravelRuleProvider](docs/TravelRuleProvider.md)
 - [TravelRuleResult](docs/TravelRuleResult.md)
 - [TravelRuleStatusEnum](docs/TravelRuleStatusEnum.md)
 - [TravelRuleTransactionBlockchainInfo](docs/TravelRuleTransactionBlockchainInfo.md)
 - [TravelRuleUpdateVASPDetails](docs/TravelRuleUpdateVASPDetails.md)
 - [TravelRuleVASP](docs/TravelRuleVASP.md)
 - [TravelRuleVASPExternalEntity](docs/TravelRuleVASPExternalEntity.md)
 - [TravelRuleVASPExternalEntityConfig](docs/TravelRuleVASPExternalEntityConfig.md)
 - [TravelRuleVASPExternalEntityRegistration](docs/TravelRuleVASPExternalEntityRegistration.md)
 - [TravelRuleValidateDateAndPlaceOfBirth](docs/TravelRuleValidateDateAndPlaceOfBirth.md)
 - [TravelRuleValidateFullTransactionRequest](docs/TravelRuleValidateFullTransactionRequest.md)
 - [TravelRuleValidateGeographicAddress](docs/TravelRuleValidateGeographicAddress.md)
 - [TravelRuleValidateLegalNameIdentifier](docs/TravelRuleValidateLegalNameIdentifier.md)
 - [TravelRuleValidateLegalPerson](docs/TravelRuleValidateLegalPerson.md)
 - [TravelRuleValidateLegalPersonNameIdentifier](docs/TravelRuleValidateLegalPersonNameIdentifier.md)
 - [TravelRuleValidateNationalIdentification](docs/TravelRuleValidateNationalIdentification.md)
 - [TravelRuleValidateNaturalNameIdentifier](docs/TravelRuleValidateNaturalNameIdentifier.md)
 - [TravelRuleValidateNaturalPerson](docs/TravelRuleValidateNaturalPerson.md)
 - [TravelRuleValidateNaturalPersonNameIdentifier](docs/TravelRuleValidateNaturalPersonNameIdentifier.md)
 - [TravelRuleValidatePerson](docs/TravelRuleValidatePerson.md)
 - [TravelRuleValidatePiiIVMS](docs/TravelRuleValidatePiiIVMS.md)
 - [TravelRuleValidateTransactionRequest](docs/TravelRuleValidateTransactionRequest.md)
 - [TravelRuleValidateTransactionResponse](docs/TravelRuleValidateTransactionResponse.md)
 - [TravelRuleVaspForVault](docs/TravelRuleVaspForVault.md)
 - [TravelRuleVerdictEnum](docs/TravelRuleVerdictEnum.md)
 - [TriggerOmnibusSweepRequest](docs/TriggerOmnibusSweepRequest.md)
 - [TriggerOmnibusSweepResponse](docs/TriggerOmnibusSweepResponse.md)
 - [TriggerRuleOutcomeEnum](docs/TriggerRuleOutcomeEnum.md)
 - [TriggerScreeningRequest](docs/TriggerScreeningRequest.md)
 - [TriggerScreeningResponse](docs/TriggerScreeningResponse.md)
 - [TriggerValidationFlowResponse](docs/TriggerValidationFlowResponse.md)
 - [TrustProofOfAddressCreateResponse](docs/TrustProofOfAddressCreateResponse.md)
 - [TrustProofOfAddressRequest](docs/TrustProofOfAddressRequest.md)
 - [TrustProofOfAddressResponse](docs/TrustProofOfAddressResponse.md)
 - [TxLog](docs/TxLog.md)
 - [TypedMessageTransactionStatusEnum](docs/TypedMessageTransactionStatusEnum.md)
 - [USWireAddress](docs/USWireAddress.md)
 - [USWireDestination](docs/USWireDestination.md)
 - [UnfreezeTransactionResponse](docs/UnfreezeTransactionResponse.md)
 - [UnmanagedWallet](docs/UnmanagedWallet.md)
 - [UnspentInput](docs/UnspentInput.md)
 - [UnspentInputsResponse](docs/UnspentInputsResponse.md)
 - [UnstakeRequest](docs/UnstakeRequest.md)
 - [UpdateAssetUserMetadataRequest](docs/UpdateAssetUserMetadataRequest.md)
 - [UpdateAutomationSettingsRequest](docs/UpdateAutomationSettingsRequest.md)
 - [UpdateBlockchainResponse](docs/UpdateBlockchainResponse.md)
 - [UpdateBulkTransferRequest](docs/UpdateBulkTransferRequest.md)
 - [UpdateCallbackHandlerRequest](docs/UpdateCallbackHandlerRequest.md)
 - [UpdateCallbackHandlerResponse](docs/UpdateCallbackHandlerResponse.md)
 - [UpdateConnectedAccountCredentialsRequest](docs/UpdateConnectedAccountCredentialsRequest.md)
 - [UpdateConnectedAccountCredentialsResponse](docs/UpdateConnectedAccountCredentialsResponse.md)
 - [UpdateCounterpartyGroupRequest](docs/UpdateCounterpartyGroupRequest.md)
 - [UpdateDraftRequest](docs/UpdateDraftRequest.md)
 - [UpdateFindingExternalRequest](docs/UpdateFindingExternalRequest.md)
 - [UpdateLegalEntityRequest](docs/UpdateLegalEntityRequest.md)
 - [UpdateOmnibusAddressDescriptionRequest](docs/UpdateOmnibusAddressDescriptionRequest.md)
 - [UpdateTagRequest](docs/UpdateTagRequest.md)
 - [UpdateTokenOwnershipStatusDto](docs/UpdateTokenOwnershipStatusDto.md)
 - [UpdateTransferRequestRequest](docs/UpdateTransferRequestRequest.md)
 - [UpdateTransferRequestResponse](docs/UpdateTransferRequestResponse.md)
 - [UpdateVaultAccountAssetAddressRequest](docs/UpdateVaultAccountAssetAddressRequest.md)
 - [UpdateVaultAccountRequest](docs/UpdateVaultAccountRequest.md)
 - [UpdateWebhookCustomHeadersRequest](docs/UpdateWebhookCustomHeadersRequest.md)
 - [UpdateWebhookMtlsConfigRequest](docs/UpdateWebhookMtlsConfigRequest.md)
 - [UpdateWebhookOauthRequest](docs/UpdateWebhookOauthRequest.md)
 - [UpdateWebhookRequest](docs/UpdateWebhookRequest.md)
 - [UpdateWorkflowStatusRequest](docs/UpdateWorkflowStatusRequest.md)
 - [UpdateWorkflowStatusResponse](docs/UpdateWorkflowStatusResponse.md)
 - [UpsertUtxoSelectionConfigRequest](docs/UpsertUtxoSelectionConfigRequest.md)
 - [UsWirePaymentInfo](docs/UsWirePaymentInfo.md)
 - [UsdValuation](docs/UsdValuation.md)
 - [UsdcGatewayWalletAsset](docs/UsdcGatewayWalletAsset.md)
 - [UsdcGatewayWalletInfoResponse](docs/UsdcGatewayWalletInfoResponse.md)
 - [UsdcGatewayWalletStatusResponse](docs/UsdcGatewayWalletStatusResponse.md)
 - [UserGroupCreateRequest](docs/UserGroupCreateRequest.md)
 - [UserGroupCreateResponse](docs/UserGroupCreateResponse.md)
 - [UserGroupResponse](docs/UserGroupResponse.md)
 - [UserGroupUpdateRequest](docs/UserGroupUpdateRequest.md)
 - [UserResponse](docs/UserResponse.md)
 - [UserRole](docs/UserRole.md)
 - [UserStatus](docs/UserStatus.md)
 - [UserType](docs/UserType.md)
 - [UtxoBoostErrorResponse](docs/UtxoBoostErrorResponse.md)
 - [UtxoBoostErrorResponseOneOf](docs/UtxoBoostErrorResponseOneOf.md)
 - [UtxoBoostTransactionRequest](docs/UtxoBoostTransactionRequest.md)
 - [UtxoBoostTransactionResponse](docs/UtxoBoostTransactionResponse.md)
 - [UtxoIdentifier](docs/UtxoIdentifier.md)
 - [UtxoInput](docs/UtxoInput.md)
 - [UtxoInput2](docs/UtxoInput2.md)
 - [UtxoInputSelection](docs/UtxoInputSelection.md)
 - [UtxoLabelFailure](docs/UtxoLabelFailure.md)
 - [UtxoLabelsErrorResponse](docs/UtxoLabelsErrorResponse.md)
 - [UtxoOutput](docs/UtxoOutput.md)
 - [UtxoSelectionConfigEntry](docs/UtxoSelectionConfigEntry.md)
 - [UtxoSelectionConfigResponse](docs/UtxoSelectionConfigResponse.md)
 - [UtxoSelectionConfigSourceEnum](docs/UtxoSelectionConfigSourceEnum.md)
 - [UtxoSelectionFilters](docs/UtxoSelectionFilters.md)
 - [UtxoSelectionParams](docs/UtxoSelectionParams.md)
 - [UtxoSelectionStrategyEnum](docs/UtxoSelectionStrategyEnum.md)
 - [ValidateAddressResponse](docs/ValidateAddressResponse.md)
 - [ValidateBulkTransferRequest](docs/ValidateBulkTransferRequest.md)
 - [ValidateLayerZeroChannelResponse](docs/ValidateLayerZeroChannelResponse.md)
 - [ValidationKeyDto](docs/ValidationKeyDto.md)
 - [Validator](docs/Validator.md)
 - [VaultAccount](docs/VaultAccount.md)
 - [VaultAccountTagAttachmentOperation](docs/VaultAccountTagAttachmentOperation.md)
 - [VaultAccountTagAttachmentPendingOperation](docs/VaultAccountTagAttachmentPendingOperation.md)
 - [VaultAccountTagAttachmentRejectedOperation](docs/VaultAccountTagAttachmentRejectedOperation.md)
 - [VaultAccountsFilters](docs/VaultAccountsFilters.md)
 - [VaultAccountsPagedResponse](docs/VaultAccountsPagedResponse.md)
 - [VaultAccountsPagedResponsePaging](docs/VaultAccountsPagedResponsePaging.md)
 - [VaultAccountsTagAttachmentOperationsRequest](docs/VaultAccountsTagAttachmentOperationsRequest.md)
 - [VaultAccountsTagAttachmentOperationsResponse](docs/VaultAccountsTagAttachmentOperationsResponse.md)
 - [VaultActionStatus](docs/VaultActionStatus.md)
 - [VaultAsset](docs/VaultAsset.md)
 - [VaultWalletAddress](docs/VaultWalletAddress.md)
 - [VendorDto](docs/VendorDto.md)
 - [VerdictConfig](docs/VerdictConfig.md)
 - [VersionSummary](docs/VersionSummary.md)
 - [WalletAsset](docs/WalletAsset.md)
 - [WalletAssetAdditionalInfo](docs/WalletAssetAdditionalInfo.md)
 - [Webhook](docs/Webhook.md)
 - [WebhookCustomHeadersSet](docs/WebhookCustomHeadersSet.md)
 - [WebhookEvent](docs/WebhookEvent.md)
 - [WebhookMetric](docs/WebhookMetric.md)
 - [WebhookMtlsConfig](docs/WebhookMtlsConfig.md)
 - [WebhookMtlsCsrResponse](docs/WebhookMtlsCsrResponse.md)
 - [WebhookMtlsKeyAlgorithm](docs/WebhookMtlsKeyAlgorithm.md)
 - [WebhookOauthCredentials](docs/WebhookOauthCredentials.md)
 - [WebhookOauthSigningAlg](docs/WebhookOauthSigningAlg.md)
 - [WebhookPaginatedResponse](docs/WebhookPaginatedResponse.md)
 - [WithdrawRequest](docs/WithdrawRequest.md)
 - [WorkflowConfigStatus](docs/WorkflowConfigStatus.md)
 - [WorkflowConfigurationId](docs/WorkflowConfigurationId.md)
 - [WorkflowExecutionOperation](docs/WorkflowExecutionOperation.md)
 - [WorkflowStatusEnum](docs/WorkflowStatusEnum.md)
 - [Workspace](docs/Workspace.md)
 - [WriteAbiFunction](docs/WriteAbiFunction.md)
 - [WriteCallFunctionDto](docs/WriteCallFunctionDto.md)
 - [WriteCallFunctionDtoAbiFunction](docs/WriteCallFunctionDtoAbiFunction.md)
 - [WriteCallFunctionResponseDto](docs/WriteCallFunctionResponseDto.md)


## Author

developers@fireblocks.com

