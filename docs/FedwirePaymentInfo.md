

# FedwirePaymentInfo

Fedwire payment information for US domestic wire transfers (USD). Unlike US_WIRE, no SWIFT code or bank address is used.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**rail** | [**RailEnum**](#RailEnum) | The payment rail type for Fedwire transfers |  |
|**addressingSystem** | [**AddressingSystemEnum**](#AddressingSystemEnum) | The addressing system used for Fedwire transfers |  |
|**accountHolderGivenName** | **String** | The given name (first name) of the account holder |  |
|**accountHolderSurname** | **String** | The surname (last name) of the account holder (optional) |  [optional] |
|**accountNumber** | **String** | The bank account number |  |
|**routingNumber** | **String** | The U.S. ABA routing number (exactly 9 digits) |  |
|**bankName** | **String** | The name of the bank |  |



## Enum: RailEnum

| Name | Value |
|---- | -----|
| FEDWIRE | &quot;FEDWIRE&quot; |



## Enum: AddressingSystemEnum

| Name | Value |
|---- | -----|
| FEDWIRE | &quot;FEDWIRE&quot; |



