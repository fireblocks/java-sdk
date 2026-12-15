
import com.fireblocks.sdk.AdditionalOptions;
import com.fireblocks.sdk.ApiAuthJwtSigner;
import com.fireblocks.sdk.ConfigurationOptions;
import org.junit.Assert;
import org.junit.Test;

public class ConfigurationOptionsTest {

    @Test
    public void testApiKey() {
        ConfigurationOptions options = new ConfigurationOptions();
        options.apiKey("testApiKey");
        Assert.assertEquals("testApiKey", options.getApiKey());
    }

    @Test
    public void testSecretKey() {
        ConfigurationOptions options = new ConfigurationOptions();
        options.secretKey("testSecretKey");
        Assert.assertEquals("testSecretKey", options.getSecretKey());
    }

    @Test
    public void testApiAuthJwtSigner() throws Exception {
        ConfigurationOptions options = new ConfigurationOptions();
        ApiAuthJwtSigner signer = message -> new byte[] {1, 2, 3};
        Assert.assertNull(options.getApiAuthJwtSigner());
        Assert.assertSame(options, options.apiAuthJwtSigner(signer));
        Assert.assertSame(signer, options.getApiAuthJwtSigner());
        Assert.assertArrayEquals(
                new byte[] {1, 2, 3}, options.getApiAuthJwtSigner().sign(new byte[0]));
    }

    @Test
    public void testBasePath() {
        ConfigurationOptions options = new ConfigurationOptions();
        options.basePath("testBasePath");
        Assert.assertEquals("testBasePath", options.getBasePath());
    }

    @Test
    public void testAdditionalOptions() {
        ConfigurationOptions options = new ConfigurationOptions();
        AdditionalOptions additionalOptions = new AdditionalOptions();
        options.additionalOptions(additionalOptions);
        Assert.assertEquals(additionalOptions, options.getAdditionalOptions());
    }
}
