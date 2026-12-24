import static org.junit.Assert.*;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fireblocks.sdk.ApiClient;
import com.fireblocks.sdk.model.Account;
import com.fireblocks.sdk.model.Destination;
import com.fireblocks.sdk.model.DisbursementAmountInstruction;
import com.fireblocks.sdk.model.DisbursementInstruction;
import com.fireblocks.sdk.model.DisbursementPercentageInstruction;
import com.fireblocks.sdk.model.OneTimeAddressAccount;
import com.fireblocks.sdk.model.TransferOperationConfigParams;
import org.junit.Test;

public class OneOfDeserializationTest {

    private final ObjectMapper mapper = new ApiClient().getObjectMapper();

    @Test
    public void oneOfPicksTheVariantWhoseRequiredPropertiesArePresent() throws Exception {
        Destination account =
                mapper.readValue(
                        "{\"accountId\":\"1\",\"accountType\":\"VAULT_ACCOUNT\"}",
                        Destination.class);
        assertTrue(account.getActualInstance() instanceof Account);

        Destination oneTime = mapper.readValue("{\"oneTimeAddress\":\"0xabc\"}", Destination.class);
        assertTrue(oneTime.getActualInstance() instanceof OneTimeAddressAccount);
    }

    @Test
    public void nestedOneOfPicksTheRightVariant() throws Exception {
        String payee = "\"payeeAccount\":{\"accountId\":\"1\",\"accountType\":\"VAULT_ACCOUNT\"}";
        DisbursementInstruction amount =
                mapper.readValue(
                        "{" + payee + ",\"assetId\":\"BTC\",\"amount\":\"1\"}",
                        DisbursementInstruction.class);
        assertTrue(amount.getActualInstance() instanceof DisbursementAmountInstruction);

        DisbursementInstruction percentage =
                mapper.readValue(
                        "{" + payee + ",\"assetId\":\"BTC\",\"percentage\":\"50\"}",
                        DisbursementInstruction.class);
        assertTrue(percentage.getActualInstance() instanceof DisbursementPercentageInstruction);
    }

    @Test
    public void oneOfWithNoMatchingVariantFails() {
        assertThrows(
                JsonMappingException.class,
                () -> mapper.readValue("{\"accountId\":\"1\"}", Destination.class));
    }

    @Test
    public void modelOutsideOneOfAcceptsMissingRequiredProperty() throws Exception {
        Account account = mapper.readValue("{\"accountId\":\"1\"}", Account.class);
        assertEquals("1", account.getAccountId());
        assertNull(account.getAccountType());

        TransferOperationConfigParams params =
                mapper.readValue(
                        "{\"source\":{\"accountId\":\"1\"}}", TransferOperationConfigParams.class);
        assertEquals("1", params.getSource().getAccountId());
        assertNull(params.getSource().getAccountType());
        assertNull(params.getDestination());
    }

    @Test
    public void requiredOneOfPropertyPresentAsNullIsRejected() {
        assertThrows(
                JsonMappingException.class,
                () ->
                        mapper.readValue(
                                "{\"destination\":null}", TransferOperationConfigParams.class));
    }

    @Test
    public void requiredPropertyPresentAsNullIsAccepted() throws Exception {
        Account account =
                mapper.readValue("{\"accountId\":\"1\",\"accountType\":null}", Account.class);
        assertNull(account.getAccountType());

        Destination destination =
                mapper.readValue("{\"accountId\":\"1\",\"accountType\":null}", Destination.class);
        assertTrue(destination.getActualInstance() instanceof Account);
    }

    @Test
    public void requiredArgsConstructorIsKept() {
        Account account = new Account("1", null);
        assertEquals("1", account.getAccountId());
    }
}
