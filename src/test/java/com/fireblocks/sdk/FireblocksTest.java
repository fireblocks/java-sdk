import static org.mockito.Mockito.*;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fireblocks.sdk.AdditionalOptions;
import com.fireblocks.sdk.ApiAuthJwtSigner;
import com.fireblocks.sdk.ApiClient;
import com.fireblocks.sdk.Configuration;
import com.fireblocks.sdk.ConfigurationOptions;
import com.fireblocks.sdk.Fireblocks;
import com.fireblocks.sdk.FireblocksSigningException;
import com.fireblocks.sdk.InstanceTimeWrapper;
import com.fireblocks.sdk.api.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class FireblocksTest {

    private Fireblocks fireblocks;

    private void setupFireblocks(
            boolean isMockSecretKey,
            AdditionalOptions additionalOptions,
            ConfigurationOptions conf) {
        if (additionalOptions == null) {
            additionalOptions =
                    new AdditionalOptions().userAgent("testUserAgent").isAnonymousPlatform(true);
        }
        if (conf == null) {
            conf =
                    new ConfigurationOptions()
                            .basePath("https://api.fireblocks.io/v1")
                            .apiKey("testApiKey")
                            .secretKey("testSecretKey")
                            .additionalOptions(additionalOptions);
        }
        if (isMockSecretKey) {
            setupFireblocksWithMockedSecretKey(additionalOptions, conf);
        } else {
            setupFireblocksWithRealSecretKey(additionalOptions, conf);
        }
    }

    private void setupFireblocksWithRealSecretKey(
            AdditionalOptions additionalOptions, ConfigurationOptions conf) {
        String secretKey = null;
        try {
            secretKey =
                    new String(
                            Files.readAllBytes(
                                    Paths.get(
                                            "src/test/java/com/fireblocks/sdk/DummyTestKey.txt")));
        } catch (IOException e) {
            Assert.fail("Failed to read secret key file: " + e.getMessage());
        }
        conf.secretKey(secretKey);

        fireblocks = new Fireblocks(conf);
    }

    private void setupFireblocksWithMockedSecretKey(
            AdditionalOptions additionalOptions, ConfigurationOptions conf) {
        try (MockedStatic<Algorithm> mockedAlgorithm = Mockito.mockStatic(Algorithm.class);
                MockedStatic<KeyFactory> mockedKeyFactory = Mockito.mockStatic(KeyFactory.class);
                MockedStatic<Base64> mockedBase64 = Mockito.mockStatic(Base64.class)) {

            KeyFactory keyFactoryMock = Mockito.mock(KeyFactory.class);
            mockedKeyFactory.when(() -> KeyFactory.getInstance("RSA")).thenReturn(keyFactoryMock);

            Base64.Decoder decoderMock = Mockito.mock(Base64.Decoder.class);
            when(decoderMock.decode(anyString()))
                    .thenReturn(new byte[0]); // return a non-null byte array
            mockedBase64.when(() -> Base64.getDecoder()).thenReturn(decoderMock);

            fireblocks = new Fireblocks(conf);

            mockedAlgorithm.verify(() -> Algorithm.RSA256(any(), any()));
            mockedKeyFactory.verify(() -> KeyFactory.getInstance("RSA"));
        }
    }

    private void runAndVerifyAuthorizationValue(
            HttpRequest.Builder requestBuilder, String expectedAuthorizationValue) {
        setupFireblocks(false, null, null);
        ApiClient apiClient = fireblocks.getApiClient();
        Instant fixedInstant = Instant.parse("2024-03-21T13:16:22.684533Z");
        UUID fixedUUID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        try (MockedStatic<InstanceTimeWrapper> mockedTime =
                        Mockito.mockStatic(InstanceTimeWrapper.class);
                MockedStatic<UUID> mockedUUID = Mockito.mockStatic(UUID.class)) {
            mockedTime.when(() -> InstanceTimeWrapper.now()).thenReturn(fixedInstant);
            mockedUUID.when(() -> UUID.randomUUID()).thenReturn(fixedUUID);

            // Spy on the real HttpRequest.Builder
            HttpRequest.Builder spyRequestBuilder = Mockito.spy(requestBuilder);

            // Apply the interceptor over the builder
            Consumer<HttpRequest.Builder> interceptor = apiClient.getRequestInterceptor();
            interceptor.accept(spyRequestBuilder);

            // Build the http request
            HttpRequest request = spyRequestBuilder.build();

            // Retrieve the headers from the http request
            HttpHeaders headers = request.headers();
            Map<String, List<String>> headerMap = headers.map();

            // Verify the headers of the request
            Assert.assertEquals(expectedAuthorizationValue, headerMap.get("Authorization").get(0));
            Assert.assertEquals("application/json", headerMap.get("Content-Type").get(0));
            Assert.assertEquals(
                    "testUserAgent fireblocks/sdk/java/" + Configuration.VERSION,
                    headerMap.get("User-Agent").get(0));
            Assert.assertEquals("testApiKey", headerMap.get("X-API-Key").get(0));
        }
    }

    @Test
    public void testMissingApiKey() {
        AdditionalOptions additionalOptions =
                new AdditionalOptions().userAgent("testUserAgent").isAnonymousPlatform(true);
        ConfigurationOptions conf =
                new ConfigurationOptions()
                        .basePath("testBasePath")
                        .secretKey("testSecretKey")
                        .additionalOptions(additionalOptions);

        try {
            new Fireblocks(conf);
            Assert.fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            Assert.assertEquals(
                    "apiKey is required either in the configuration or as environment variable"
                            + " FIREBLOCKS_API_KEY",
                    e.getMessage());
        }
    }

    @Test
    public void testMissingSecretKey() {
        AdditionalOptions additionalOptions =
                new AdditionalOptions().userAgent("testUserAgent").isAnonymousPlatform(true);
        ConfigurationOptions conf =
                new ConfigurationOptions()
                        .basePath("testBasePath")
                        .apiKey("testApiKey")
                        .additionalOptions(additionalOptions);

        try {
            new Fireblocks(conf);
            Assert.fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            Assert.assertEquals(
                    "secretKey is required either in the configuration or as environment variable"
                            + " FIREBLOCKS_SECRET_KEY",
                    e.getMessage());
        }
    }

    @Test
    public void testMissingBasePath() {
        AdditionalOptions additionalOptions =
                new AdditionalOptions().userAgent("testUserAgent").isAnonymousPlatform(true);
        ConfigurationOptions conf =
                new ConfigurationOptions()
                        .apiKey("testApiKey")
                        .secretKey("testSecretKey")
                        .additionalOptions(additionalOptions);

        try {
            setupFireblocks(true, additionalOptions, conf);
            Assert.fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            Assert.assertEquals(
                    "basePath is required either in the configuration or as environment variable"
                            + " FIREBLOCKS_BASE_PATH",
                    e.getMessage());
        }
    }

    @Test
    public void testInvalidSecretKey() {
        AdditionalOptions additionalOptions =
                new AdditionalOptions().userAgent("testUserAgent").isAnonymousPlatform(true);
        ConfigurationOptions conf =
                new ConfigurationOptions()
                        .basePath("testBasePath")
                        .apiKey("testApiKey")
                        .secretKey("testSecretKey")
                        .additionalOptions(additionalOptions);

        try {
            new Fireblocks(conf);
            Assert.fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            Assert.assertEquals("Invalid secretKey", e.getMessage());
        }
    }

    @Test
    public void testGetApiClient() {
        setupFireblocks(true, null, null);
        ApiClient apiClient = fireblocks.getApiClient();
        Assert.assertNotNull(apiClient);
        Assert.assertNotNull(apiClient.getRequestInterceptor());
    }

    @Test
    public void testHeadersExistsInRequest() {
        setupFireblocks(true, null, null);
        ApiClient apiClient = fireblocks.getApiClient();

        // Mock the JWT Creation and Sign methods
        try (MockedStatic<JWT> mocked = Mockito.mockStatic(JWT.class)) {
            JWTCreator.Builder mockBuilder = Mockito.mock(JWTCreator.Builder.class);
            Mockito.when(mockBuilder.sign(Mockito.any())).thenReturn("mockJwt");
            Mockito.when(mockBuilder.withClaim(Mockito.anyString(), Mockito.anyString()))
                    .thenReturn(mockBuilder); // Mock the withClaim method to return the
            // JWTCreator.Builder mock
            Mockito.when(mockBuilder.withClaim(Mockito.anyString(), Mockito.anyLong()))
                    .thenReturn(mockBuilder); // Mock the withClaim method to return the
            // JWTCreator.Builder mock
            Mockito.when(JWT.create()).thenReturn(mockBuilder);

            // Create a real HttpRequest.Builder and then spy on it
            HttpRequest.Builder requestBuilder =
                    HttpRequest.newBuilder().uri(URI.create("http://localhost"));
            ;
            HttpRequest.Builder spyRequestBuilder = Mockito.spy(requestBuilder);

            // Apply the interceptor over the builder
            Consumer<HttpRequest.Builder> interceptor = apiClient.getRequestInterceptor();
            interceptor.accept(spyRequestBuilder);

            // Build the http request
            HttpRequest request = spyRequestBuilder.build();

            // Retrieve the headers from the http request
            HttpHeaders headers = request.headers();
            Map<String, List<String>> headerMap = headers.map();

            // Verify the headers of the request
            Assert.assertEquals("Bearer mockJwt", headerMap.get("Authorization").get(0));
            Assert.assertEquals("application/json", headerMap.get("Content-Type").get(0));
            Assert.assertEquals(
                    "testUserAgent fireblocks/sdk/java/" + Configuration.VERSION,
                    headerMap.get("User-Agent").get(0));
            Assert.assertEquals("testApiKey", headerMap.get("X-API-Key").get(0));
        }
    }

    @Test
    public void testAuthorizationValueWithoutBody() {
        HttpRequest.Builder requestBuilder =
                HttpRequest.newBuilder().uri(URI.create("http://localhost"));
        String expectedAuthorizationValue =
                "Bearer"
                    + " eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ0ZXN0QXBpS2V5IiwiYm9keUhhc2giOiJlM2IwYzQ0Mjk4ZmMxYzE0OWFmYmY0Yzg5OTZmYjkyNDI3YWU0MWU0NjQ5YjkzNGNhNDk1OTkxYjc4NTJiODU1IiwiZXhwIjoxNzExMDI3MDM3LCJ1cmkiOiIiLCJub25jZSI6IjEyM2U0NTY3LWU4OWItMTJkMy1hNDU2LTQyNjYxNDE3NDAwMCIsImlhdCI6MTcxMTAyNjk4Mn0.WGr-S5VVekZKFnx7ThzrdXeUm3YETzkP5oNa7QZUJcPN7Pm7j8ZQWGMlXL6bAQBuMUE7zBzMf_5iEUXOTa4iSseQaFR4ILzY5Rbi8Ps9EMGq--QaWFwWDoiE5qUcuU20gcALOY9L1cZtZPGFH-rcWrg1L99hFC3977pHu524IjBqXBELuxT1t3le4FcAS0mqcgi3XsLzOBCjSKNiWaqX1mRhTQgmvLCSJhcMMnGns-NERPvtQsMukRvYYErhx7RoTBv96Z1djsg2wrhKGqFmJyxWKVLA06k-XwAvXjJbIm1kl0S7KCXQdFpXzYLJH0OLXGMeQhhlz59d6WfivXd5Y7oKVGIke4AtImcUtzAht_bwG22IDY3UBNq1SEwe1-K_iW7Fh5UQy-4m62s5u38R-CDfV7q0oBAxLRB8sbH1zAm8bDU8kIyR8k7N9L_gWTF6hSVMnVP6QrScAhmVKgv1mFI2BySqBeKY6TdDIvBFHqSPL0F1fABz_tT7L3RZt_4GJnWfJXPr9ERlXbVTj2q1dEdgMscPFc6PfRRXzYSQRH10xbSOpvmi1ldx3wnjOeYJsDlLCG8kwSZExrIPXYNXme_2c6GYGoXpTwME2IfQhPtIPQcWBMMnP1z5UAUdx1SYLXafWYAiYKF7G8a91S07hEgmhT4nS2ZlBgGzb0dcsNE";
        runAndVerifyAuthorizationValue(requestBuilder, expectedAuthorizationValue);
    }

    @Test
    public void testAuthorizationValueWithEmptyBody() {
        HttpRequest.Builder requestBuilder =
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost"))
                        .POST(HttpRequest.BodyPublishers.noBody());
        String expectedAuthorizationValue =
                "Bearer"
                    + " eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ0ZXN0QXBpS2V5IiwiYm9keUhhc2giOiJlM2IwYzQ0Mjk4ZmMxYzE0OWFmYmY0Yzg5OTZmYjkyNDI3YWU0MWU0NjQ5YjkzNGNhNDk1OTkxYjc4NTJiODU1IiwiZXhwIjoxNzExMDI3MDM3LCJ1cmkiOiIiLCJub25jZSI6IjEyM2U0NTY3LWU4OWItMTJkMy1hNDU2LTQyNjYxNDE3NDAwMCIsImlhdCI6MTcxMTAyNjk4Mn0.WGr-S5VVekZKFnx7ThzrdXeUm3YETzkP5oNa7QZUJcPN7Pm7j8ZQWGMlXL6bAQBuMUE7zBzMf_5iEUXOTa4iSseQaFR4ILzY5Rbi8Ps9EMGq--QaWFwWDoiE5qUcuU20gcALOY9L1cZtZPGFH-rcWrg1L99hFC3977pHu524IjBqXBELuxT1t3le4FcAS0mqcgi3XsLzOBCjSKNiWaqX1mRhTQgmvLCSJhcMMnGns-NERPvtQsMukRvYYErhx7RoTBv96Z1djsg2wrhKGqFmJyxWKVLA06k-XwAvXjJbIm1kl0S7KCXQdFpXzYLJH0OLXGMeQhhlz59d6WfivXd5Y7oKVGIke4AtImcUtzAht_bwG22IDY3UBNq1SEwe1-K_iW7Fh5UQy-4m62s5u38R-CDfV7q0oBAxLRB8sbH1zAm8bDU8kIyR8k7N9L_gWTF6hSVMnVP6QrScAhmVKgv1mFI2BySqBeKY6TdDIvBFHqSPL0F1fABz_tT7L3RZt_4GJnWfJXPr9ERlXbVTj2q1dEdgMscPFc6PfRRXzYSQRH10xbSOpvmi1ldx3wnjOeYJsDlLCG8kwSZExrIPXYNXme_2c6GYGoXpTwME2IfQhPtIPQcWBMMnP1z5UAUdx1SYLXafWYAiYKF7G8a91S07hEgmhT4nS2ZlBgGzb0dcsNE";
        runAndVerifyAuthorizationValue(requestBuilder, expectedAuthorizationValue);
    }

    @Test
    public void testAuthorizationValueWithBody() {
        HttpRequest.Builder requestBuilder =
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost"))
                        .POST(HttpRequest.BodyPublishers.ofString("request body"));
        String expectedAuthorizationValue =
                "Bearer"
                    + " eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ0ZXN0QXBpS2V5IiwiYm9keUhhc2giOiI3ZjA3YzhiN2VhZGM3M2YyNzU1YzYwZWZiMWQ5ZDdhYzBmMDk0ZGQ3YzFkYmEzMDY5ZDNiZTAyMTRiZTEwZmI2IiwiZXhwIjoxNzExMDI3MDM3LCJ1cmkiOiIiLCJub25jZSI6IjEyM2U0NTY3LWU4OWItMTJkMy1hNDU2LTQyNjYxNDE3NDAwMCIsImlhdCI6MTcxMTAyNjk4Mn0.nW_ce87OPxWC4iqjrSjwaIXNLwrE8EAHYQE5fMM2V1iagmCEoalh0UdfNJOPZqv8-YHxBXOIPusY8l148rpjbfYN4a9Ru-PUWUmPybANyXEVkVutcE04d8SfAN_z2gpHRqfIJiz7NXtpIp5QUVuAh0Akrj4PeYG5Ctw74wh2XW8k5q12kD56mVUEmuDMDBAlckOpCHXpHqhFfDR92SoiqQjD62c1uQi1GExNfeu5WYPfjk8y5WXbhuL2MzYNarc4lt2O5gY-AgK63Z7ge0sPix1CilNwpNI6_hisvpdOjr3CqUANsS7Q_Sn0AoMnlA-1hicDk3gd1M3FEwU_SxNRzFAmyaDEnXGY-AvCKKvgwlDsEcootwVRlLNcNKVo0l_vpJMczDlY0-s4p4v4R-Rlqs-irDOuV1T_kGV3Gv-3d922mgktfpqIwITIIfP9_TsbXK_RhHsGWdE1wniFIpbQRFODpvIPLgn44iCwpN-vDBD_4YwLr4AvNXuPs4Vt_OAwaMJ6TDwg-lGYI_nT3KGBBJT0dRyMYGY9VWsKWDFILt7Wp38siHoVuSgCwKky8654PBcDtiYg2QwnasT2wTymu10TNbfzmopx9WkGjsq1jepORD9mt-tiaxRwZpZnZzSgIerdl3VW72AbD3pzF79jdJP6FrClJJA3ktkyeW_SPz0";
        runAndVerifyAuthorizationValue(requestBuilder, expectedAuthorizationValue);
    }

    @Test
    public void testAuthorizationValueWithBodyAndQueryParams() {
        HttpRequest.Builder requestBuilder =
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost?queryParam1=value1&queryParam2=value2"))
                        .POST(
                                HttpRequest.BodyPublishers.ofString(
                                        "{\"param1\":\"value1\", \"param2\":\"value2\"}"));
        String expectedAuthorizationValue =
                "Bearer"
                    + " eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ0ZXN0QXBpS2V5IiwiYm9keUhhc2giOiJjYjU3OWU5ODdmMDNhZjIyMDE5NWNhZDhjNGMxOTVmNWY5NTYzZjE0ZTZlMjgxYTljNTM2M2Q0ZGYzMzhkNzZjIiwiZXhwIjoxNzExMDI3MDM3LCJ1cmkiOiI_cXVlcnlQYXJhbTE9dmFsdWUxJnF1ZXJ5UGFyYW0yPXZhbHVlMiIsIm5vbmNlIjoiMTIzZTQ1NjctZTg5Yi0xMmQzLWE0NTYtNDI2NjE0MTc0MDAwIiwiaWF0IjoxNzExMDI2OTgyfQ.Os2X3BfG2I0FU3jSqKQPxToW1uuZB1bvroCGFIDXolxzZ0tqZ3xN_Vw2jJ26QofWhZKnTR0AzjsEPxjIp_BMJBzbvO24enBZzOvYHeOh-7iUrbZm1VDzLiE2ANzP7HXdFSkwadKIlx0yu9lP3DH8fewQMq7NYev4XHc2m95MTEKYz8NBAYvWq_52HcRgyx9ON1BFXVCKuFpZDuyFvkfgfhVz2sOlhHxMLBQQ_eVdjjn7OnNFNquTs2ydIhLDZ8j8pQd3fH2AuvN-0VqmwZNf-xMkfgciEQWApzeJnpouiA5We5N3rSzCki3QuThp3fkbN6hPbgQz4pKyRX34xxrAEbqOigQ4ii7B14qIwQgrh6mLNgC5jAkI9n7M0uR2uP5oSRQ53Nv0jdvvxZUirxOkTuPv9MuHe15ObOBqbQC6_cjZAnFh4AT3xWfqDqG4Cze8tdJD6tdpXJdorpsgXM72Y4mH71lwB0070s9kQT7RSHjuHSaoZg1bqkUZDmY5LMQtOS9g_4sCl3ZiqqhFz92Q6zHCjO9joi9K8JxVvfjcdZnKn28P6ubAWETnJg4Df8vqCqZYLPGohz2vv4I-IKuV7ISs3-hN8Pkc6IMRdc2guUZwsk1ztnd4M17f7FiyaIAHgZlbbAPniatu3DdMO9S3p5h4EYx1TyGQdoSmmzs0GWk";
        runAndVerifyAuthorizationValue(requestBuilder, expectedAuthorizationValue);
    }

    @Test
    public void testAuthorizationValueWithBodyAndQueryParamsWithSpecialChars() {
        HttpRequest.Builder requestBuilder =
                HttpRequest.newBuilder()
                        .uri(
                                URI.create(
                                        "http://localhost?queryParam%201=value%201&queryParam2=value2"))
                        .POST(
                                HttpRequest.BodyPublishers.ofString(
                                        "{\"param1\":\"value1\", \"param2\":\"value2\"}"));
        String expectedAuthorizationValue =
                "Bearer"
                    + " eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ0ZXN0QXBpS2V5IiwiYm9keUhhc2giOiJjYjU3OWU5ODdmMDNhZjIyMDE5NWNhZDhjNGMxOTVmNWY5NTYzZjE0ZTZlMjgxYTljNTM2M2Q0ZGYzMzhkNzZjIiwiZXhwIjoxNzExMDI3MDM3LCJ1cmkiOiI_cXVlcnlQYXJhbSUyMDE9dmFsdWUlMjAxJnF1ZXJ5UGFyYW0yPXZhbHVlMiIsIm5vbmNlIjoiMTIzZTQ1NjctZTg5Yi0xMmQzLWE0NTYtNDI2NjE0MTc0MDAwIiwiaWF0IjoxNzExMDI2OTgyfQ.XMcliLy9HxdkuAXsME-MPFniE7k7V-68iLOGZNcT6iL-xsO_T4Gu3CPvIYG192TwAuaYP-BBizuYOoJQYeuFZ3k9RNUJWGN7oAQF49eTW5FIHkJqsphm-C-XN346Sf1jo_QZQExrdKF4D0Rak7paYg4skewywPBrBO7DO-qN-RUeJbMWeZA5qD9jn8NbPdg-oQ4of3-NajzMzqg2pfavnpRhpeD9Se4WyLQHs81DMim3l3OimTxI_It5VuJXSc92afdH8H9Tf41EzGiPGKBlPstIzczYlQ_j4ixEPfpNgRGAJgjQCbcto7nilf8XMEtKXmbX2ZDPSlA2i4AAmCQKpeo2TkFhs6iTJvec1QwobXvcCPkDCpjhGI-c1n8W3Ji_Oe1uQZkjHT35vcxDWOJiu1nyiCwzDo2jeZGYhOR2ga-heyFkEUh99A5TWqgGdA8F7wPrqQuAvlbwYp5FTlCWBpjSo5NzwPaMfqc7MFTGt_6QZ8vuK_obZR7kUH3ixCQHVUcFKrq_Rw9MX9J6b8bjiDt1nKN-dgCdtnFYkFhQaWgrHDpAn2wXapNoaLh1NR7qeT3OtmvJ-Jv6WpnvC-iGndY-kZTBgw3l1l7kw4X-W99JhBIj489J9_NRuCWBH0XP95_zv1qD2nMD2JNEiEppT6P5CK1vFochozRWSdGG6A8";
        runAndVerifyAuthorizationValue(requestBuilder, expectedAuthorizationValue);
    }

    @Test
    public void testAuthorizationValueWithBodyAndPathParams() {
        HttpRequest.Builder requestBuilder =
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost/pathParam1/pathParam2"))
                        .POST(
                                HttpRequest.BodyPublishers.ofString(
                                        "{\"param1\":\"value1\", \"param2\":\"value2\"}"));
        String expectedAuthorizationValue =
                "Bearer"
                    + " eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ0ZXN0QXBpS2V5IiwiYm9keUhhc2giOiJjYjU3OWU5ODdmMDNhZjIyMDE5NWNhZDhjNGMxOTVmNWY5NTYzZjE0ZTZlMjgxYTljNTM2M2Q0ZGYzMzhkNzZjIiwiZXhwIjoxNzExMDI3MDM3LCJ1cmkiOiIvcGF0aFBhcmFtMS9wYXRoUGFyYW0yIiwibm9uY2UiOiIxMjNlNDU2Ny1lODliLTEyZDMtYTQ1Ni00MjY2MTQxNzQwMDAiLCJpYXQiOjE3MTEwMjY5ODJ9.n-86GiRxOeZbxY5vvq-zqbxiYUZs5cznNL9cCbO9VwHB8iHNSK-jxPWJLWYvgfd3DzukW33lhN0vn6-9WU_I9VnAOHibsEzXeXov-g62DeBRyPbbcii_oVOvdaqZ6VQeCouUKdioEZXNhI4tWe7F5Yoe9ZPhG9r2h9S7Dea81XrIIgKd-9AaRqurZ5btEga_CeYLZ9DSmtxh-f6M7Qs01nnQ3F-m7-iiUlDlbN6EJro6-TvyOe_xVKsBI6wJ8Rpk-TqH18GIcxFfaRNMxL8DPMRK3XTECDg4l-_91kGnw1ekxFclc83vX6UUb9o1GhEhmKWsF2KgPX7Q74Lgh8usIw3dRcDqDWkbO0E1a-tY9nm6g1i-R56sCVEBmKxcd-wZPwGUQqKU-RbYm4Nu4cuxy3iNyH06r4YOe8vr2jOYiHvWi65HzM1SV1ivuDsbLome9lRRL7DhpGRAD881K23a_na_qClDfmUCdwHmg6d8G3mhK7J_2CNjDAWDxBRxMSu_BliO13vgrEM3wdOkT5tOz8UWwNnLMafAa9svynaO4tFCA1Mad8DEfk-YnXS0YUHM2GXxpq4nUjPuoxmDfQfi0DBGmv0FJADXtgGS9NGn20FOJ1se8j2yrumJZIb1o95cdE9yoJ2VxYSX3DWz2fWFdCFWwVwRW5QG0cd65wryMi0";
        runAndVerifyAuthorizationValue(requestBuilder, expectedAuthorizationValue);
    }

    @Test
    public void testAuthorizationValueWithBodyAndPathParamsWithSpecialChars() {
        HttpRequest.Builder requestBuilder =
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost/pathParam%201/pathParam2"))
                        .POST(
                                HttpRequest.BodyPublishers.ofString(
                                        "{\"param1\":\"value1\", \"param2\":\"value2\"}"));
        String expectedAuthorizationValue =
                "Bearer"
                    + " eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ0ZXN0QXBpS2V5IiwiYm9keUhhc2giOiJjYjU3OWU5ODdmMDNhZjIyMDE5NWNhZDhjNGMxOTVmNWY5NTYzZjE0ZTZlMjgxYTljNTM2M2Q0ZGYzMzhkNzZjIiwiZXhwIjoxNzExMDI3MDM3LCJ1cmkiOiIvcGF0aFBhcmFtJTIwMS9wYXRoUGFyYW0yIiwibm9uY2UiOiIxMjNlNDU2Ny1lODliLTEyZDMtYTQ1Ni00MjY2MTQxNzQwMDAiLCJpYXQiOjE3MTEwMjY5ODJ9.Bf8MDXydWYjDOfdkW6sZ2AYPHfiADo-64MIiEKH5q1726DfWiCAjKaIPZofF6dqq-kPOFdhccL5N7eL-nl6bW9mdx3hoWEuWOIpHVhBT8pCt9laVer6wkG8RheAw8oX0HKJo2NYZlxF23KGmRFIuSd9MUUvdy9kaPSk-Ls1Jlgz8xBvL8N2IfFIREoG5azBVSDsCn0c_B0QrrwKfexRziy_O1pSQ0VJjKiUbGgba3NG-8y8XoIopIDVJ_3b_1N9LFLURAfFFcXrX46tWWzHB7n7RBSmCOqGLNhGa6Wce-Nc7e7eX1xKq6W7kEnK5L9lZ11f3a51NB0I9XAXQ77p_XitCHSaXiviLvPbamagX23TcCsxu7oMoCFebOKzpV3qPWyikF2M2qJTgDDAXyahlsNisW15Ykm4HTUcYpsK8goiqBQQ4IOjV8sQvESMkHg8pUdd_t1TgdIiIFl1M82BaSUL0jvsxRKW3RAuAKyeakjL5MY9Q56wVdUF_2A-ayz9XkjzFWLU-8DNAvdZQTbDdhgpXdvB9emBEDChN9eczWZ06SQw6PQUCBTmLIfnnPNCdsgL3c5StSNHlRr-CTEkKKmm4zfKDOjWVhrGDh5BxVKEU6pqN5kOFR0XnrQAV7ZwQ0snxMWRnvPmX2lmhGAc7RrXPK7I5q59K6hpjjgZnZF8";
        runAndVerifyAuthorizationValue(requestBuilder, expectedAuthorizationValue);
    }

    // ---- External signer ----

    private static RSAPrivateCrtKey loadDummyPrivateKey() throws Exception {
        String pem =
                new String(
                        Files.readAllBytes(
                                Paths.get("src/test/java/com/fireblocks/sdk/DummyTestKey.txt")));
        String base64 =
                pem.replaceAll("-----(BEGIN|END) PRIVATE KEY-----", "").replaceAll("\\s", "");
        RSAPrivateCrtKey key =
                (RSAPrivateCrtKey)
                        KeyFactory.getInstance("RSA")
                                .generatePrivate(
                                        new PKCS8EncodedKeySpec(
                                                Base64.getDecoder().decode(base64)));
        // The dummy test key is RSA-4096, so its signatures are 512 bytes.
        Assert.assertEquals(4096, key.getModulus().bitLength());
        return key;
    }

    private static RSAPublicKey publicKeyOf(RSAPrivateCrtKey key) throws Exception {
        return (RSAPublicKey)
                KeyFactory.getInstance("RSA")
                        .generatePublic(
                                new RSAPublicKeySpec(key.getModulus(), key.getPublicExponent()));
    }

    private static byte[] rsaSign(RSAPrivateCrtKey key, byte[] message) throws Exception {
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(key);
        signature.update(message);
        return signature.sign();
    }

    private static ConfigurationOptions signerConf(ApiAuthJwtSigner signer) {
        return new ConfigurationOptions()
                .basePath("https://api.fireblocks.io/v1")
                .apiKey("testApiKey")
                .apiAuthJwtSigner(signer);
    }

    private static String bearerToken(Fireblocks client, HttpRequest.Builder requestBuilder) {
        client.getApiClient().getRequestInterceptor().accept(requestBuilder);
        String header = requestBuilder.build().headers().firstValue("Authorization").get();
        Assert.assertTrue(header.startsWith("Bearer "));
        return header.substring("Bearer ".length());
    }

    private static String sha256Hex(String body) throws Exception {
        byte[] digest =
                MessageDigest.getInstance("SHA-256").digest(body.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : digest) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    @Test
    public void testApiAuthJwtSignerTokenVerifiesWithPublicKey() throws Exception {
        RSAPrivateCrtKey key = loadDummyPrivateKey();
        List<byte[]> signedInputs = new java.util.ArrayList<>();
        Fireblocks client =
                new Fireblocks(
                        signerConf(
                                message -> {
                                    signedInputs.add(message);
                                    return rsaSign(key, message);
                                }));

        String token =
                bearerToken(
                        client,
                        HttpRequest.newBuilder().uri(URI.create("http://localhost/path?a=1")));

        DecodedJWT decoded =
                JWT.require(Algorithm.RSA256(publicKeyOf(key), null)).build().verify(token);
        Assert.assertEquals("RS256", decoded.getAlgorithm());
        Assert.assertEquals("/path?a=1", decoded.getClaim("uri").asString());
        Assert.assertEquals("testApiKey", decoded.getClaim("sub").asString());
        Assert.assertEquals(sha256Hex(""), decoded.getClaim("bodyHash").asString());
        Assert.assertEquals(
                55L, decoded.getClaim("exp").asLong() - decoded.getClaim("iat").asLong());
        Assert.assertEquals(1, signedInputs.size());
        String signingInput = token.substring(0, token.lastIndexOf('.'));
        Assert.assertEquals(signingInput, new String(signedInputs.get(0), StandardCharsets.UTF_8));
        Assert.assertFalse(token.contains("="));
    }

    @Test
    public void testApiAuthJwtSignerTokenHashesPostBody() throws Exception {
        RSAPrivateCrtKey key = loadDummyPrivateKey();
        Fireblocks client = new Fireblocks(signerConf(message -> rsaSign(key, message)));
        String body = "{\"key\":\"value\"}";

        String token =
                bearerToken(
                        client,
                        HttpRequest.newBuilder()
                                .uri(URI.create("http://localhost/path"))
                                .POST(HttpRequest.BodyPublishers.ofString(body)));

        DecodedJWT decoded =
                JWT.require(Algorithm.RSA256(publicKeyOf(key), null)).build().verify(token);
        Assert.assertEquals(sha256Hex(body), decoded.getClaim("bodyHash").asString());
    }

    @Test
    public void testBodyHashUsesUtf8BytesOfNonAsciiBody() throws Exception {
        RSAPrivateCrtKey key = loadDummyPrivateKey();
        Fireblocks client = new Fireblocks(signerConf(message -> rsaSign(key, message)));
        // The SDK sends JSON as UTF-8 bytes and the API hashes the bytes it receives, so the
        // hash must not depend on the JVM default charset.
        String body = "{\"name\":\"Tr\u00e9sorerie \u20ac \u65e5\u672c\"}";

        String token =
                bearerToken(
                        client,
                        HttpRequest.newBuilder()
                                .uri(URI.create("http://localhost/path"))
                                .POST(
                                        HttpRequest.BodyPublishers.ofByteArray(
                                                body.getBytes(StandardCharsets.UTF_8))));

        DecodedJWT decoded =
                JWT.require(Algorithm.RSA256(publicKeyOf(key), null)).build().verify(token);
        Assert.assertEquals(sha256Hex(body), decoded.getClaim("bodyHash").asString());
    }

    @Test
    public void testPemTokenExpiresAfter55Seconds() throws Exception {
        setupFireblocks(false, null, null);
        String token =
                bearerToken(
                        fireblocks,
                        HttpRequest.newBuilder().uri(URI.create("http://localhost/path")));
        DecodedJWT decoded = JWT.decode(token);
        Assert.assertEquals(
                55L, decoded.getClaim("exp").asLong() - decoded.getClaim("iat").asLong());
    }

    @Test
    public void testApiAuthJwtSignerIsNotCalledByConstructor() {
        AtomicInteger calls = new AtomicInteger();
        new Fireblocks(
                signerConf(
                        message -> {
                            calls.incrementAndGet();
                            return new byte[512];
                        }));
        Assert.assertEquals(0, calls.get());
    }

    @Test
    public void testBothSecretKeyAndApiAuthJwtSignerThrows() {
        ConfigurationOptions conf = signerConf(message -> new byte[512]).secretKey("testSecretKey");
        try {
            new Fireblocks(conf);
            Assert.fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            Assert.assertEquals("Use secretKey or apiAuthJwtSigner, not both", e.getMessage());
        }
    }

    @Test
    public void testApiAuthJwtSignerFailurePropagatesAndRequestIsNotSent() {
        IllegalStateException original = new IllegalStateException("kms down");
        Fireblocks client =
                new Fireblocks(
                        signerConf(
                                message -> {
                                    throw original;
                                }));
        HttpRequest.Builder builder =
                HttpRequest.newBuilder().uri(URI.create("http://localhost/path"));

        try {
            client.getApiClient().getRequestInterceptor().accept(builder);
            Assert.fail("Expected FireblocksSigningException was not thrown");
        } catch (FireblocksSigningException e) {
            Assert.assertSame(original, e.getCause());
        }
        // The interceptor threw before the Authorization header was set.
        Assert.assertFalse(builder.build().headers().firstValue("Authorization").isPresent());
    }

    @Test
    public void testApiAuthJwtSignerWrongSignatureLengthIsRejected() {
        for (byte[] badSignature : new byte[][] {null, new byte[0], new byte[256], new byte[513]}) {
            Fireblocks client = new Fireblocks(signerConf(message -> badSignature));
            try {
                client.getApiClient()
                        .getRequestInterceptor()
                        .accept(HttpRequest.newBuilder().uri(URI.create("http://localhost/path")));
                Assert.fail("Expected FireblocksSigningException was not thrown");
            } catch (FireblocksSigningException e) {
                String got = badSignature == null ? "null" : badSignature.length + " bytes";
                Assert.assertEquals(
                        "apiAuthJwtSigner must return a raw RSA-4096 signature (512 bytes), got "
                                + got,
                        e.getMessage());
            }
        }
    }

    @Test
    public void testApiAuthJwtSignerRunsOffTheCallersThread() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        AtomicReference<Thread> signerThread = new AtomicReference<>();
        IllegalStateException original = new IllegalStateException("kms down");
        Fireblocks client =
                new Fireblocks(
                        signerConf(
                                message -> {
                                    signerThread.set(Thread.currentThread());
                                    // Signing on the caller's thread would hold the call here, and
                                    // the future would be done.
                                    release.await(5, TimeUnit.SECONDS);
                                    throw original;
                                }));

        CompletableFuture<?> response = client.blockchainsAssets().getSupportedAssets();

        Assert.assertFalse(response.isDone());
        release.countDown();
        try {
            response.get(5, TimeUnit.SECONDS);
            Assert.fail("Expected FireblocksSigningException was not thrown");
        } catch (ExecutionException e) {
            Assert.assertTrue(e.getCause() instanceof FireblocksSigningException);
            Assert.assertSame(original, e.getCause().getCause());
        }
        Assert.assertNotSame(Thread.currentThread(), signerThread.get());
        Assert.assertTrue(signerThread.get().isDaemon());
    }

    @Test
    public void testGetApiUserApi() {
        setupFireblocks(true, null, null);
        ApiUserApi apiUser = fireblocks.apiUser();
        Assert.assertNotNull(apiUser);
        Assert.assertSame(apiUser, fireblocks.apiUser());
    }

    @Test
    public void testGetApprovalsApi() {
        setupFireblocks(true, null, null);
        ApprovalsApi approvals = fireblocks.approvals();
        Assert.assertNotNull(approvals);
        Assert.assertSame(approvals, fireblocks.approvals());
    }

    @Test
    public void testGetAuditLogsApi() {
        setupFireblocks(true, null, null);
        AuditLogsApi auditLogs = fireblocks.auditLogs();
        Assert.assertNotNull(auditLogs);
        Assert.assertSame(auditLogs, fireblocks.auditLogs());
    }

    @Test
    public void testGetBlockchainLinkApi() {
        setupFireblocks(true, null, null);
        BlockchainLinkApi blockchainLink = fireblocks.blockchainLink();
        Assert.assertNotNull(blockchainLink);
        Assert.assertSame(blockchainLink, fireblocks.blockchainLink());
    }

    @Test
    public void testGetBlockchainsAssetsApi() {
        setupFireblocks(true, null, null);
        BlockchainsAssetsApi blockchainsAssets = fireblocks.blockchainsAssets();
        Assert.assertNotNull(blockchainsAssets);
        Assert.assertSame(blockchainsAssets, fireblocks.blockchainsAssets());
    }

    @Test
    public void testGetCantonApi() {
        setupFireblocks(true, null, null);
        CantonApi canton = fireblocks.canton();
        Assert.assertNotNull(canton);
        Assert.assertSame(canton, fireblocks.canton());
    }

    @Test
    public void testGetComplianceApi() {
        setupFireblocks(true, null, null);
        ComplianceApi compliance = fireblocks.compliance();
        Assert.assertNotNull(compliance);
        Assert.assertSame(compliance, fireblocks.compliance());
    }

    @Test
    public void testGetComplianceOrchestratorApi() {
        setupFireblocks(true, null, null);
        ComplianceOrchestratorApi complianceOrchestrator = fireblocks.complianceOrchestrator();
        Assert.assertNotNull(complianceOrchestrator);
        Assert.assertSame(complianceOrchestrator, fireblocks.complianceOrchestrator());
    }

    @Test
    public void testGetComplianceScreeningConfigurationApi() {
        setupFireblocks(true, null, null);
        ComplianceScreeningConfigurationApi complianceScreeningConfiguration =
                fireblocks.complianceScreeningConfiguration();
        Assert.assertNotNull(complianceScreeningConfiguration);
        Assert.assertSame(
                complianceScreeningConfiguration, fireblocks.complianceScreeningConfiguration());
    }

    @Test
    public void testGetConnectedAccountsApi() {
        setupFireblocks(true, null, null);
        ConnectedAccountsApi connectedAccounts = fireblocks.connectedAccounts();
        Assert.assertNotNull(connectedAccounts);
        Assert.assertSame(connectedAccounts, fireblocks.connectedAccounts());
    }

    @Test
    public void testGetConsoleUserApi() {
        setupFireblocks(true, null, null);
        ConsoleUserApi consoleUser = fireblocks.consoleUser();
        Assert.assertNotNull(consoleUser);
        Assert.assertSame(consoleUser, fireblocks.consoleUser());
    }

    @Test
    public void testGetContactsApi() {
        setupFireblocks(true, null, null);
        ContactsApi contacts = fireblocks.contacts();
        Assert.assertNotNull(contacts);
        Assert.assertSame(contacts, fireblocks.contacts());
    }

    @Test
    public void testGetContractInteractionsApi() {
        setupFireblocks(true, null, null);
        ContractInteractionsApi contractInteractions = fireblocks.contractInteractions();
        Assert.assertNotNull(contractInteractions);
        Assert.assertSame(contractInteractions, fireblocks.contractInteractions());
    }

    @Test
    public void testGetContractTemplatesApi() {
        setupFireblocks(true, null, null);
        ContractTemplatesApi contractTemplates = fireblocks.contractTemplates();
        Assert.assertNotNull(contractTemplates);
        Assert.assertSame(contractTemplates, fireblocks.contractTemplates());
    }

    @Test
    public void testGetContractsApi() {
        setupFireblocks(true, null, null);
        ContractsApi contracts = fireblocks.contracts();
        Assert.assertNotNull(contracts);
        Assert.assertSame(contracts, fireblocks.contracts());
    }

    @Test
    public void testGetCosignersApi() {
        setupFireblocks(true, null, null);
        CosignersApi cosigners = fireblocks.cosigners();
        Assert.assertNotNull(cosigners);
        Assert.assertSame(cosigners, fireblocks.cosigners());
    }

    @Test
    public void testGetDeployedContractsApi() {
        setupFireblocks(true, null, null);
        DeployedContractsApi deployedContracts = fireblocks.deployedContracts();
        Assert.assertNotNull(deployedContracts);
        Assert.assertSame(deployedContracts, fireblocks.deployedContracts());
    }

    @Test
    public void testGetEarnApi() {
        setupFireblocks(true, null, null);
        EarnApi earn = fireblocks.earn();
        Assert.assertNotNull(earn);
        Assert.assertSame(earn, fireblocks.earn());
    }

    @Test
    public void testGetEmbeddedWalletsApi() {
        setupFireblocks(true, null, null);
        EmbeddedWalletsApi embeddedWallets = fireblocks.embeddedWallets();
        Assert.assertNotNull(embeddedWallets);
        Assert.assertSame(embeddedWallets, fireblocks.embeddedWallets());
    }

    @Test
    public void testGetExchangeAccountsApi() {
        setupFireblocks(true, null, null);
        ExchangeAccountsApi exchangeAccounts = fireblocks.exchangeAccounts();
        Assert.assertNotNull(exchangeAccounts);
        Assert.assertSame(exchangeAccounts, fireblocks.exchangeAccounts());
    }

    @Test
    public void testGetExternalWalletsApi() {
        setupFireblocks(true, null, null);
        ExternalWalletsApi externalWallets = fireblocks.externalWallets();
        Assert.assertNotNull(externalWallets);
        Assert.assertSame(externalWallets, fireblocks.externalWallets());
    }

    @Test
    public void testGetFiatAccountsApi() {
        setupFireblocks(true, null, null);
        FiatAccountsApi fiatAccounts = fireblocks.fiatAccounts();
        Assert.assertNotNull(fiatAccounts);
        Assert.assertSame(fiatAccounts, fireblocks.fiatAccounts());
    }

    @Test
    public void testGetGasStationsApi() {
        setupFireblocks(true, null, null);
        GasStationsApi gasStations = fireblocks.gasStations();
        Assert.assertNotNull(gasStations);
        Assert.assertSame(gasStations, fireblocks.gasStations());
    }

    @Test
    public void testGetGenieApi() {
        setupFireblocks(true, null, null);
        GenieApi genie = fireblocks.genie();
        Assert.assertNotNull(genie);
        Assert.assertSame(genie, fireblocks.genie());
    }

    @Test
    public void testGetInternalWalletsApi() {
        setupFireblocks(true, null, null);
        InternalWalletsApi internalWallets = fireblocks.internalWallets();
        Assert.assertNotNull(internalWallets);
        Assert.assertSame(internalWallets, fireblocks.internalWallets());
    }

    @Test
    public void testGetInvestApi() {
        setupFireblocks(true, null, null);
        InvestApi invest = fireblocks.invest();
        Assert.assertNotNull(invest);
        Assert.assertSame(invest, fireblocks.invest());
    }

    @Test
    public void testGetKeyLinkApi() {
        setupFireblocks(true, null, null);
        KeyLinkApi keyLink = fireblocks.keyLink();
        Assert.assertNotNull(keyLink);
        Assert.assertSame(keyLink, fireblocks.keyLink());
    }

    @Test
    public void testGetKeysApi() {
        setupFireblocks(true, null, null);
        KeysApi keys = fireblocks.keys();
        Assert.assertNotNull(keys);
        Assert.assertSame(keys, fireblocks.keys());
    }

    @Test
    public void testGetNetworkConnectionsApi() {
        setupFireblocks(true, null, null);
        NetworkConnectionsApi networkConnections = fireblocks.networkConnections();
        Assert.assertNotNull(networkConnections);
        Assert.assertSame(networkConnections, fireblocks.networkConnections());
    }

    @Test
    public void testGetNftsApi() {
        setupFireblocks(true, null, null);
        NftsApi nfts = fireblocks.nfts();
        Assert.assertNotNull(nfts);
        Assert.assertSame(nfts, fireblocks.nfts());
    }

    @Test
    public void testGetOffExchangesApi() {
        setupFireblocks(true, null, null);
        OffExchangesApi offExchanges = fireblocks.offExchanges();
        Assert.assertNotNull(offExchanges);
        Assert.assertSame(offExchanges, fireblocks.offExchanges());
    }

    @Test
    public void testGetOnchainDataApi() {
        setupFireblocks(true, null, null);
        OnchainDataApi onchainData = fireblocks.onchainData();
        Assert.assertNotNull(onchainData);
        Assert.assertSame(onchainData, fireblocks.onchainData());
    }

    @Test
    public void testGetOtaApi() {
        setupFireblocks(true, null, null);
        OtaApi ota = fireblocks.ota();
        Assert.assertNotNull(ota);
        Assert.assertSame(ota, fireblocks.ota());
    }

    @Test
    public void testGetPaymentsPayoutApi() {
        setupFireblocks(true, null, null);
        PaymentsPayoutApi paymentsPayout = fireblocks.paymentsPayout();
        Assert.assertNotNull(paymentsPayout);
        Assert.assertSame(paymentsPayout, fireblocks.paymentsPayout());
    }

    @Test
    public void testGetPolicyEditorV2Api() {
        setupFireblocks(true, null, null);
        PolicyEditorV2Api policyEditorV2 = fireblocks.policyEditorV2();
        Assert.assertNotNull(policyEditorV2);
        Assert.assertSame(policyEditorV2, fireblocks.policyEditorV2());
    }

    @Test
    public void testGetReportsApi() {
        setupFireblocks(true, null, null);
        ReportsApi reports = fireblocks.reports();
        Assert.assertNotNull(reports);
        Assert.assertSame(reports, fireblocks.reports());
    }

    @Test
    public void testGetResetDeviceApi() {
        setupFireblocks(true, null, null);
        ResetDeviceApi resetDevice = fireblocks.resetDevice();
        Assert.assertNotNull(resetDevice);
        Assert.assertSame(resetDevice, fireblocks.resetDevice());
    }

    @Test
    public void testGetSecurityPostureManagementApi() {
        setupFireblocks(true, null, null);
        SecurityPostureManagementApi securityPostureManagement =
                fireblocks.securityPostureManagement();
        Assert.assertNotNull(securityPostureManagement);
        Assert.assertSame(securityPostureManagement, fireblocks.securityPostureManagement());
    }

    @Test
    public void testGetSmartTransferApi() {
        setupFireblocks(true, null, null);
        SmartTransferApi smartTransfer = fireblocks.smartTransfer();
        Assert.assertNotNull(smartTransfer);
        Assert.assertSame(smartTransfer, fireblocks.smartTransfer());
    }

    @Test
    public void testGetStakingApi() {
        setupFireblocks(true, null, null);
        StakingApi staking = fireblocks.staking();
        Assert.assertNotNull(staking);
        Assert.assertSame(staking, fireblocks.staking());
    }

    @Test
    public void testGetTagsApi() {
        setupFireblocks(true, null, null);
        TagsApi tags = fireblocks.tags();
        Assert.assertNotNull(tags);
        Assert.assertSame(tags, fireblocks.tags());
    }

    @Test
    public void testGetTempoApi() {
        setupFireblocks(true, null, null);
        TempoApi tempo = fireblocks.tempo();
        Assert.assertNotNull(tempo);
        Assert.assertSame(tempo, fireblocks.tempo());
    }

    @Test
    public void testGetTokenizationApi() {
        setupFireblocks(true, null, null);
        TokenizationApi tokenization = fireblocks.tokenization();
        Assert.assertNotNull(tokenization);
        Assert.assertSame(tokenization, fireblocks.tokenization());
    }

    @Test
    public void testGetTrLinkApi() {
        setupFireblocks(true, null, null);
        TrLinkApi trLink = fireblocks.trLink();
        Assert.assertNotNull(trLink);
        Assert.assertSame(trLink, fireblocks.trLink());
    }

    @Test
    public void testGetTradingApi() {
        setupFireblocks(true, null, null);
        TradingApi trading = fireblocks.trading();
        Assert.assertNotNull(trading);
        Assert.assertSame(trading, fireblocks.trading());
    }

    @Test
    public void testGetTransactionsApi() {
        setupFireblocks(true, null, null);
        TransactionsApi transactions = fireblocks.transactions();
        Assert.assertNotNull(transactions);
        Assert.assertSame(transactions, fireblocks.transactions());
    }

    @Test
    public void testGetTransferOrchestratorApi() {
        setupFireblocks(true, null, null);
        TransferOrchestratorApi transferOrchestrator = fireblocks.transferOrchestrator();
        Assert.assertNotNull(transferOrchestrator);
        Assert.assertSame(transferOrchestrator, fireblocks.transferOrchestrator());
    }

    @Test
    public void testGetTravelRuleApi() {
        setupFireblocks(true, null, null);
        TravelRuleApi travelRule = fireblocks.travelRule();
        Assert.assertNotNull(travelRule);
        Assert.assertSame(travelRule, fireblocks.travelRule());
    }

    @Test
    public void testGetUserGroupsApi() {
        setupFireblocks(true, null, null);
        UserGroupsApi userGroups = fireblocks.userGroups();
        Assert.assertNotNull(userGroups);
        Assert.assertSame(userGroups, fireblocks.userGroups());
    }

    @Test
    public void testGetUsersApi() {
        setupFireblocks(true, null, null);
        UsersApi users = fireblocks.users();
        Assert.assertNotNull(users);
        Assert.assertSame(users, fireblocks.users());
    }

    @Test
    public void testGetUtxoManagementApi() {
        setupFireblocks(true, null, null);
        UtxoManagementApi utxoManagement = fireblocks.utxoManagement();
        Assert.assertNotNull(utxoManagement);
        Assert.assertSame(utxoManagement, fireblocks.utxoManagement());
    }

    @Test
    public void testGetVaultsApi() {
        setupFireblocks(true, null, null);
        VaultsApi vaults = fireblocks.vaults();
        Assert.assertNotNull(vaults);
        Assert.assertSame(vaults, fireblocks.vaults());
    }

    @Test
    public void testGetWeb3ConnectionsApi() {
        setupFireblocks(true, null, null);
        Web3ConnectionsApi web3Connections = fireblocks.web3Connections();
        Assert.assertNotNull(web3Connections);
        Assert.assertSame(web3Connections, fireblocks.web3Connections());
    }

    @Test
    public void testGetWebhooksApi() {
        setupFireblocks(true, null, null);
        WebhooksApi webhooks = fireblocks.webhooks();
        Assert.assertNotNull(webhooks);
        Assert.assertSame(webhooks, fireblocks.webhooks());
    }

    @Test
    public void testGetWebhooksV2Api() {
        setupFireblocks(true, null, null);
        WebhooksV2Api webhooksV2 = fireblocks.webhooksV2();
        Assert.assertNotNull(webhooksV2);
        Assert.assertSame(webhooksV2, fireblocks.webhooksV2());
    }

    @Test
    public void testGetWhitelistIpAddressesApi() {
        setupFireblocks(true, null, null);
        WhitelistIpAddressesApi whitelistIpAddresses = fireblocks.whitelistIpAddresses();
        Assert.assertNotNull(whitelistIpAddresses);
        Assert.assertSame(whitelistIpAddresses, fireblocks.whitelistIpAddresses());
    }

    @Test
    public void testGetWorkspaceApi() {
        setupFireblocks(true, null, null);
        WorkspaceApi workspace = fireblocks.workspace();
        Assert.assertNotNull(workspace);
        Assert.assertSame(workspace, fireblocks.workspace());
    }

    @Test
    public void testGetWorkspaceStatusApi() {
        setupFireblocks(true, null, null);
        WorkspaceStatusApi workspaceStatus = fireblocks.workspaceStatus();
        Assert.assertNotNull(workspaceStatus);
        Assert.assertSame(workspaceStatus, fireblocks.workspaceStatus());
    }
}
