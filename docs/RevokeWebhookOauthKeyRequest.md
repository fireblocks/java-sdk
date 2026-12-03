

# RevokeWebhookOauthKeyRequest

Which key to revoke. Omit `kid`, or send an empty body, to revoke the key Fireblocks is signing with.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**kid** | **String** | The &#x60;kid&#x60; of the key to revoke, as the JWKS at &#x60;jwksUri&#x60; lists it: the signing key, its successor, or a key rotated out and still published. Omit to revoke the signing key; &#x60;null&#x60; is refused rather than read as omitted. |  [optional] |



