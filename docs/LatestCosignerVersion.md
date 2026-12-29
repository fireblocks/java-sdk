

# LatestCosignerVersion

The newest version, with its installer. `null` when the cosigner is up to date (`upgradeAvailable` is `false`), but also when no newest version is known or the type of the cosigner is not known, so `null` on its own does not mean that the cosigner is up to date. It is still returned when `upgradeAvailable` is `null` because the version the cosigner runs is unknown or cannot be compared.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**name** | **String** | The newest version available for this type of cosigner |  |
|**installer** | [**CosignerVersionInstaller**](CosignerVersionInstaller.md) |  |  |



