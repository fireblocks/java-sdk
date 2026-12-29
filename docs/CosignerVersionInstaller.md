

# CosignerVersionInstaller

Installer of this version, or `null` if there is none (`SANDBOX` and `PLAIN` cosigners, no installer published, or it could not be retrieved).

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**url** | **URI** | Signed download link of the installer of this version. It is a secret, so do not share or log it. |  |
|**urlExpiresAt** | **OffsetDateTime** | When the download link stops working (ISO 8601, UTC). This is about the link only, not about how long the version is supported. |  |



