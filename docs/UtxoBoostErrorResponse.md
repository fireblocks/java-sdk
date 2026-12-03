

# UtxoBoostErrorResponse

A refused boost (boostStatus says why, with the figures needed to retry) or a malformed request (a message, with no boostStatus).

## oneOf schemas
* [UtxoBoostErrorResponseOneOf](UtxoBoostErrorResponseOneOf.md)
* [UtxoBoostTransactionResponse](UtxoBoostTransactionResponse.md)

## Example
```java
// Import classes:
import com.fireblocks.sdk.model.UtxoBoostErrorResponse;
import com.fireblocks.sdk.model.UtxoBoostErrorResponseOneOf;
import com.fireblocks.sdk.model.UtxoBoostTransactionResponse;

public class Example {
    public static void main(String[] args) {
        UtxoBoostErrorResponse exampleUtxoBoostErrorResponse = new UtxoBoostErrorResponse();

        // create a new UtxoBoostErrorResponseOneOf
        UtxoBoostErrorResponseOneOf exampleUtxoBoostErrorResponseOneOf = new UtxoBoostErrorResponseOneOf();
        // set UtxoBoostErrorResponse to UtxoBoostErrorResponseOneOf
        exampleUtxoBoostErrorResponse.setActualInstance(exampleUtxoBoostErrorResponseOneOf);
        // to get back the UtxoBoostErrorResponseOneOf set earlier
        UtxoBoostErrorResponseOneOf testUtxoBoostErrorResponseOneOf = (UtxoBoostErrorResponseOneOf) exampleUtxoBoostErrorResponse.getActualInstance();

        // create a new UtxoBoostTransactionResponse
        UtxoBoostTransactionResponse exampleUtxoBoostTransactionResponse = new UtxoBoostTransactionResponse();
        // set UtxoBoostErrorResponse to UtxoBoostTransactionResponse
        exampleUtxoBoostErrorResponse.setActualInstance(exampleUtxoBoostTransactionResponse);
        // to get back the UtxoBoostTransactionResponse set earlier
        UtxoBoostTransactionResponse testUtxoBoostTransactionResponse = (UtxoBoostTransactionResponse) exampleUtxoBoostErrorResponse.getActualInstance();
    }
}
```


