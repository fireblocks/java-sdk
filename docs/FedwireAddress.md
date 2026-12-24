

# FedwireAddress

US domestic wire (Fedwire) beneficiary account. Unlike `USWireAddress` (international wire) it carries no SWIFT code and no bank address. 

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**accountHolder** | [**AccountHolderDetails**](AccountHolderDetails.md) |  |  |
|**bankName** | **String** | Name of the recipient&#39;s bank |  |
|**bankAccountNumber** | **String** | Recipient bank account number |  |
|**routingNumber** | **String** | ABA routing number identifying the recipient&#39;s bank (exactly 9 digits) |  |



